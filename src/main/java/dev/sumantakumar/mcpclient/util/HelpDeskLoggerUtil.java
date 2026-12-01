package dev.sumantakumar.mcpclient.util;

import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpLogging;
import org.springframework.stereotype.Component;

@Component
public class HelpDeskLoggerUtil {
    private final static Logger LOGGER = LoggerFactory.getLogger(HelpDeskLoggerUtil.class);

    @McpLogging(clients = "remote-server")
    public void onServerLog(McpSchema.LoggingLevel loggingLevel, String source, String message) {
        LOGGER.info("Received log - level:{} from :{} message:{}", loggingLevel, source, message);

    }
}
