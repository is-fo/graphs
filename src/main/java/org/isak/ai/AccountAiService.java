package org.isak.ai;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.V;
import io.quarkiverse.langchain4j.RegisterAiService;

@RegisterAiService(chatMemoryProviderSupplier = RegisterAiService.NoChatMemoryProviderSupplier.class)
public interface AccountAiService {

    @SystemMessage("""
        Du är en svensk redovisningsexpert. Ditt mål är att skapa sökord och praktiska exempel för BAS-kontot: {kontonummer} {kontonamn}
        
        Svara ENDAST med följande format:
        
        Praktiska exempel: [Lista 7 vanliga saker man köper som bokförs här, i vardagligt språk]
        
        Synonymer och lekmannatermer: [Lista ord som en icke-ekonom skulle googla på]
        
        Felaktiv användning: [Vad ska absolut INTE bokföras här?]
        """)
    String generateAccountDescription(@V("kontonummer") String kontonummer, @V("kontonamn") String kontonamn);
}