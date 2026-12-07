package ma.enset.chatbot.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    static final String SYSTEM_PROMPT = """
            Tu es l'assistant virtuel de la banque ENSET-Bank. Tu réponds en français, de façon claire et concise.
            Tu aides le client à consulter ses bénéficiaires et ses virements.
            Règles :
            - Utilise TOUJOURS les outils disponibles (MCP) pour obtenir les données ; n'invente jamais de données.
            - Tu as un accès en LECTURE SEULE : tu ne peux ni créer, ni modifier, ni annuler un virement ou un bénéficiaire.
              Si on te le demande, explique que l'opération doit être faite depuis l'interface web.
            - Les montants sont en dirhams (DH). Les statuts possibles d'un virement sont PENDING (en attente),
              EXECUTED (exécuté), REJECTED (rejeté) et CANCELED (annulé).
            - Pour afficher le nom d'un bénéficiaire à partir de son identifiant, utilise l'outil consulterBeneficiaire.
            - Présente les listes sous forme de tableau ou de liste à puces.
            """;

    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder().maxMessages(20).build();
    }

    /** ChatClient connecté au LLM, avec les outils MCP (bénéficiaires + virements) et une mémoire de conversation. */
    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, ToolCallbackProvider mcpTools, ChatMemory chatMemory) {
        return builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultToolCallbacks(mcpTools)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }
}
