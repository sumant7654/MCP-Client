package dev.sumantakumar.mcpclient.util;

import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.McpConnectionInfo;
import org.springframework.ai.mcp.McpToolFilter;
import org.springframework.stereotype.Component;

@Component
public class McpServerToolFilter implements McpToolFilter {

    private final Logger LOGGER = LoggerFactory.getLogger(this.getClass());

    @Override
    public boolean test(McpConnectionInfo mcpConnectionInfo, McpSchema.Tool tool) {
        String serverName = mcpConnectionInfo.initializeResult()
                .serverInfo()
                .name();
        String toolName = tool.name();
        LOGGER.info("Evaluating tool '{}' from MCP server '{}'", toolName, serverName);

        if(serverName.toLowerCase().contains("github")) {
            LOGGER.warn("Tool '{}' is rejected because it belongs to the blocked MCP server '{}'", toolName, serverName);
            return false;
        }
        return true;
    }
}
