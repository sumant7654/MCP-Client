package dev.sumantakumar.mcpclient.util;

import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.mcp.annotation.McpSampling;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class HelpDeskSamplingProvider {
    private static final Logger LOGGER = LoggerFactory.getLogger(HelpDeskSamplingProvider.class);

    private ChatModel chatModel;
    @Autowired
    public HelpDeskSamplingProvider(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @McpSampling(clients = "remote-server")
    public McpSchema.CreateMessageResult handleSampling(McpSchema.CreateMessageRequest createMessageRequest) {
        LOGGER.info("Received MCP sampling request from server. System prompt {}", createMessageRequest.systemPrompt());

        List<Message> messages = new ArrayList<>();
        if(createMessageRequest.systemPrompt() != null && !createMessageRequest.systemPrompt().isEmpty()) {
            messages.add(new SystemMessage(createMessageRequest.systemPrompt()));
            String message = createMessageRequest.messages()
                    .stream()
                    .filter(m -> m.content() instanceof McpSchema.TextContent && m.role().name().equalsIgnoreCase(McpSchema.Role.USER.name()))
                    .map(m -> ((McpSchema.TextContent) m.content()).text())
                    .collect(Collectors.joining("\n"));
            messages.add(new UserMessage(message));

        }
        ChatResponse response = chatModel.call(new Prompt(messages));
        if(response.getResult() == null) {
            throw new IllegalStateException("LLM returned no result for the MCP sampling request");
        }
        String generatedText = Objects.requireNonNullElse(response.getResult().getOutput().getText(), "");
        String model = response.getMetadata().getModel();
        LOGGER.info("Received MCP sampling response from model {}. Generated text is {}", model, generatedText);
        return McpSchema.CreateMessageResult.builder(McpSchema.Role.ASSISTANT, generatedText, model)
                .build();
    }
}
