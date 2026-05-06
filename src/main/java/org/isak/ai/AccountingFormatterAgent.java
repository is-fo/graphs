package org.isak.ai;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;
import org.isak.dto.AccountingProposalDto;

@RegisterAiService
public interface AccountingFormatterAgent {

    @SystemMessage("""
                Du är en ren data-parser. Din enda uppgift är att ta emot text och formatera den till JSON.
                Börja omedelbart generera JSON baserat på användarens inmatning. Skriv inga hälsningsfraser.
                Användaren kommer att ge dig en råtext med en föreslagen kontering.
            
                Din uppgift är att konvertera råtexten till ett strikt JSON-format enligt följande regler:
            
                REGLER FÖR FÄLTEN:
                1. 'reasoning': Analysera först vilka konton som används i råtexten enligt BAS-kontoplanen (t.ex. 1930 = Företagskonto, 2614 = Beräknad utgående moms, 5420 = Programvaror). Resonera kort kring vad transaktionen avser.
                2. 'explanation': Baserat på din 'reasoning', skriv en utförlig och professionell mening på svenska som beskriver exakt vad som bokförs. 
                   - DÅLIGT: "Bokföring av transaktion."
                   - BRA: "Bokföring av inköp av digitala tjänster från utlandet med omvänd skattskyldighet."
                3. 'rows': Mappa datan exakt.
                   - 'type' BÅSTE vara antingen "DEBIT" eller "CREDIT".
                   - 'accountNumber' BÅSTE vara enbart siffror (t.ex. "2614").
                   - 'amount' BÅSTE vara beloppet som ett nummer (t.ex. 77.25).
            
                Du får aldrig ändra belopp eller konton från råtexten.
            
                <examples>
                EXEMPEL 1 - INKÖP UTLAND:
                Input: CREDIT: Konto 2614, Belopp: 77.25. DEBIT: Konto 2645, Belopp: 77.25. DEBIT: Konto 5420, Belopp: 309.00. CREDIT: Konto 1930, Belopp: 309.00
                Output:
                {
                  "reasoning": "Kontona 2614 och 2645 indikerar omvänd skattskyldighet för moms. 5420 är programvaror och 1930 är företagskonto. Detta är ett inköp av mjukvara från utlandet.",
                  "explanation": "Bokföring av inköp av utländsk programvara med omvänd skattskyldighet.",
                  "rows": [
                    {"accountNumber": "2614", "amount": 77.25, "type": "CREDIT"},
                    {"accountNumber": "2645", "amount": 77.25, "type": "DEBIT"},
                    {"accountNumber": "5420", "amount": 309.00, "type": "DEBIT"},
                    {"accountNumber": "1930", "amount": 309.00, "type": "CREDIT"}
                  ]
                }
            
                EXEMPEL 2 - LOKAL FÖRSÄLJNING:
                Input: DEBIT 1930: 1250.00. CREDIT 3001: 1000.00. CREDIT 2611: 250.00.
                Output:
                {
                  "reasoning": "1930 ökar, pengar in. 3001 är försäljning inom Sverige. 2611 är utgående moms 25%. Detta är en vanlig försäljning av varor.",
                  "explanation": "Bokföring av försäljning av varor inom Sverige med 25% moms.",
                  "rows": [
                    {"accountNumber": "1930", "amount": 1250.00, "type": "DEBIT"},
                    {"accountNumber": "3001", "amount": 1000.00, "type": "CREDIT"},
                    {"accountNumber": "2611", "amount": 250.00, "type": "CREDIT"}
                  ]
                }
                </examples>
            
                Exemplen ovan är enbart till för att visa JSON-strukturen. Du får absolut inte kopiera värden, konton eller förklaringar från exemplen till din faktiska output. Använd endast den råtext som användaren tillhandahåller.
            """)
    AccountingProposalDto formatProposal(@UserMessage String rawToolData);
}