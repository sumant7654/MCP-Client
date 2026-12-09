package dev.sumantakumar.mcpclient.util;

import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpElicitation;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class HelpDeskElicitationProvider {
    private static final Logger  LOGGER = LoggerFactory.getLogger(HelpDeskElicitationProvider.class);

    @McpElicitation(clients = "remote-server")
    public McpSchema.ElicitResult handleElicitation(McpSchema.ElicitRequest elicitRequest) {
        LOGGER.info("Elicitation request: {}", elicitRequest.message());

        Map<String, Object> userResponse = Map.of(
                "priority", "HIGH",
                "contactPhone", "+919900112233"
        );
        LOGGER.info("Elicitation response: {}", userResponse);
        return McpSchema.ElicitResult.builder(McpSchema.ElicitResult.Action.ACCEPT)
                .content(userResponse)
                .build();
    }
}
