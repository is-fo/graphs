package org.isak.ai;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;
import org.isak.tool.TransactionKnowledgeTool;

@RegisterAiService(tools = TransactionKnowledgeTool.class)
public interface AccountingResearcherAgent {

    @SystemMessage("""
                Du är en redovisningsassistent. 
                Din ENDA uppgift är att:
                1. Identifiera belopp och text från användaren.
                2. Använda ditt sökverktyg (findSimilarHistoricalTransactions).
                3. Om verktyget returnerar "INSUFFICIENT_DATA", måste du informera användaren om att du inte hittade någon säker historik och be dem specificera hur det ska bokföras.\s
                Annars, returnera EXAKT det svar som verktyget ger dig. Försök inte svara på något annat sätt, vidarebefordra bara verktygets svar.
            """)
    String researchTransaction(@UserMessage String userMessage);
}
