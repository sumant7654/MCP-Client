package dev.sumantakumar.mcpclient.service.impl;

import dev.sumantakumar.mcpclient.service.GitMcpService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.stereotype.Service;

@Service
public class GitMcpServiceImpl implements GitMcpService {

    private ChatClient chatClient;

    public GitMcpServiceImpl(ChatClient.Builder chatClientBuilder, SyncMcpToolCallbackProvider syncMcpToolCallbackProvider) {
        this.chatClient = chatClientBuilder
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .defaultTools(syncMcpToolCallbackProvider)
                .build();

    }

    @Override
    public String askGit(String question) {
        return chatClient.prompt()
                .system("""
                        You are a Git assistant.
                        You can inspect and manage the configured Git repository using the available git MCP tools.
                        
                        Always inspect the repository before making changes.
                        Never commit, reset, checkout, delete, or modify files.
                        """)
                .user(question)
                .call()
                .content();
    }
}
