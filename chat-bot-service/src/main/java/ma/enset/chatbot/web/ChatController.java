package ma.enset.chatbot.web;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatClient chatClient;
    private final ToolCallbackProvider mcpTools;

    public record ChatRequest(String message, String conversationId) {}
    public record ChatResponse(String conversationId, String reponse) {}

    /** POST /api/chat  {"message":"Liste mes virements en attente","conversationId":"omayma"} */
    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {
        String conversationId = (request.conversationId() == null || request.conversationId().isBlank())
                ? "default" : request.conversationId();
        String reponse = chatClient.prompt()
                .user(request.message())
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
        return new ChatResponse(conversationId, reponse);
    }

    /** GET /api/chat?question=... (pratique pour tester depuis le navigateur) */
    @GetMapping
    public ChatResponse ask(@RequestParam(name = "question") String question) {
        return chat(new ChatRequest(question, "default"));
    }

    /** GET /api/chat/tools : outils découverts sur les serveurs MCP des services métier. */
    @GetMapping("/tools")
    public List<Map<String, String>> tools() {
        ToolCallback[] callbacks = mcpTools.getToolCallbacks();
        return Arrays.stream(callbacks).map(t -> {
            Map<String, String> m = new LinkedHashMap<>();
            m.put("nom", t.getToolDefinition().name());
            m.put("description", t.getToolDefinition().description());
            return m;
        }).toList();
    }
}
