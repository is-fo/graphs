package org.isak.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.model.embedding.EmbeddingModel;
import io.quarkus.logging.Log;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.isak.ai.AccountAiService;
import org.isak.entity.AccountCache;
import org.isak.dto.BasAccountDto;
import org.isak.repository.Neo4jAccountRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class ImportOrchestratorService {

    @Inject
    AccountAiService aiService;

    @Inject
    EmbeddingModel embeddingModel;

    @Inject
    Neo4jAccountRepository neo4jRepository;

    @Inject
    ObjectMapper objectMapper;

    private Map<String, String> staticRules = new HashMap<>();

    @PostConstruct
    void initRules() {
        Path rulesPath = Paths.get("kontoplan/rules/rules.json");
        if (Files.exists(rulesPath)) {
            try {
                String json = Files.readString(rulesPath);
                staticRules = objectMapper.readValue(json, new TypeReference<>() {
                });
                Log.infof("Laddade %d statiska regler från %s", staticRules.size(), rulesPath.toAbsolutePath());
            } catch (IOException e) {
                Log.error("Kunde inte parsa rules.json", e);
            }
        } else {
            Log.warnf("Hittade ingen regelfil på %s. Startar utan statiska regler.", rulesPath.toAbsolutePath());
        }
    }

    private String findRuleForCode(String accountCode) {
        if (accountCode == null) return null;
        for (int i = accountCode.length(); i > 0; i--) {
            String prefix = accountCode.substring(0, i);
            if (staticRules.containsKey(prefix)) {
                return staticRules.get(prefix);
            }
        }
        return null;
    }

    @ActivateRequestContext
    public void processBasPlan(List<BasAccountDto> rootNodes, int year) {
        Log.infof("Startar import av BAS-kontoplan för år: %d", year);
        for (BasAccountDto node : rootNodes) {
            processNodeRecursive(node, null, year);
        }
        Log.infof("Import slutförd för år: %d", year);
    }

    public void processNodeRecursive(BasAccountDto node, String parentCode, int year) {
        String nodeId = year + "_" + node.code();
        String parentId = parentCode != null ? year + "_" + parentCode : null;

        Log.debugf("Processar konto: %s (%d) - %s", node.code(), year, node.name());

        AccountCache cached = fetchFromCache(nodeId);

        String finalSummary;
        List<Float> vector;

        if (cached != null) {
            finalSummary = cached.summary;
            vector = cached.embedding;
        } else {
            Log.infof("Ingen cache för %s. Anropar AI...", node.code());
            String aiSummary = aiService.generateAccountDescription(node.code(), node.name());

            String staticRule = findRuleForCode(node.code());
            if (staticRule != null) {
                finalSummary = aiSummary + "\n\nSkatteverkets/BAS tvingande regel:\n" + staticRule;
            } else {
                finalSummary = aiSummary;
            }

            String textToEmbed = String.format("År %d, Konto %s: %s. %s", year, node.code(), node.name(), finalSummary);
            vector = embeddingModel.embed(textToEmbed).content().vectorAsList();

            saveToCache(nodeId, node.code(), year, node.name(), finalSummary, vector);
        }

        neo4jRepository.saveAccount(nodeId, node.code(), node.name(), finalSummary, node.metadata(), vector, parentId, year);

        if (node.children() != null) {
            node.children().forEach(child -> processNodeRecursive(child, node.code(), year));
        }
    }

    @Transactional
    protected AccountCache fetchFromCache(String id) {
        return AccountCache.findValidById(id);
    }

    @Transactional
    protected void saveToCache(String id, String code, int year, String name, String summary, List<Float> embedding) {
        AccountCache cacheEntry = AccountCache.findById(id);
        if (cacheEntry == null) {
            cacheEntry = new AccountCache();
            cacheEntry.id = id;
            cacheEntry.code = code;
            cacheEntry.year = year;
        }
        cacheEntry.name = name;
        cacheEntry.summary = summary;
        cacheEntry.embedding = embedding;
        cacheEntry.isValid = true;
        cacheEntry.persist();
    }
}