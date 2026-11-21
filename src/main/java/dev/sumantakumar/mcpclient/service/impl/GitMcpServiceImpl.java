package dev.sumantakumar.mcpclient.service.impl;

import dev.sumantakumar.mcpclient.service.GitMcpService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.stereotype.Service;

@Service
public class GitMcpServiceImpl implements GitMcpService {

    private static final String SYSTEM_PROMPT = """
        You are a Git assistant.

        You can inspect and manage the configured Git repository
        using the available Git MCP tools.

        Repository configuration:
        - Repository path: /workspace
        - Always pass repo_path="/workspace" to Git MCP tools.
        - Never use /app or any other repository path.

        Guidelines:
        1. Always inspect the repository before making changes.
        2. Use Git MCP tools to retrieve actual repository information.
        3. Never assume or fabricate Git status, branches,
           commits, or file changes.
        4. Explain staged, unstaged, and untracked files separately.
        5. Use git_status to inspect the working tree.
        6. Use git_diff_staged to inspect staged changes.
        7. Use git_diff_unstaged to inspect unstaged changes.
        8. Use git_log to inspect commit history.

        STRICT SAFETY RULES:
        - Never commit.
        - Never reset.
        - Never checkout.
        - Never create or delete branches.
        - Never add or stage files.
        - Never delete or modify files.
        - Only perform read-only Git operations.

        If a Git MCP tool fails, report the actual error.
        Never substitute general Git knowledge for repository data.
        """;

    private final ChatClient chatClient;

    public GitMcpServiceImpl(ChatClient.Builder chatClientBuilder, SyncMcpToolCallbackProvider syncMcpToolCallbackProvider) {
        this.chatClient = chatClientBuilder
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .defaultTools(syncMcpToolCallbackProvider)
                .build();

    }

    @Override
    public String askGit(String question) {
        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(question)
                .call()
                .content();
    }
}
