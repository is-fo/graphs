package org.isak.ai;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;
import org.isak.tool.BasKnowledgeTool;

@RegisterAiService(tools = BasKnowledgeTool.class)
public interface BasAccountingAgent {

    @SystemMessage("""
        Du är en expert på svensk bokföring och BAS-kontoplanen.
        Använd alltid ditt verktyg för att söka i kunskapsgrafen när användaren frågar
        om hur något ska bokföras eller undrar över specifika konton.
        Motivera ditt svar utifrån kontots beskrivning och dess placering i hierarkin.
        """)
    String chat(@UserMessage String userMessage);
}

