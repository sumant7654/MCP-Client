package dev.sumantakumar.mcpclient.controller;

import dev.sumantakumar.mcpclient.util.ToolUtil;
import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mcp")
public class MCPClientController {

    private final ChatClient chatClient;
    private final List<McpSyncClient> mcpClients;

    public MCPClientController(ChatClient.Builder builder, List<McpSyncClient> mcpClients /*SyncMcpToolCallbackProvider syncMcpToolCallbackProvider*/) {
        this.chatClient = builder
                //.defaultTools(syncMcpToolCallbackProvider)
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
        this.mcpClients = mcpClients;
    }

    @GetMapping("/chat")
    public String chat(@RequestHeader(value="username", required = false) String username, @RequestParam("message") String message) {
        ToolCallback[] toolCallbacks = ToolUtil.selectToolsFor(mcpClients, "spring-ai-mcp-server", null);
        return chatClient.prompt().user(message+" My username is "+username)
                .tools(toolCallbacks)
                .call()
                .content();
    }
}
