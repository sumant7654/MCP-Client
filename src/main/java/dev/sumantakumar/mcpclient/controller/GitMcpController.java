package dev.sumantakumar.mcpclient.controller;

import dev.sumantakumar.mcpclient.service.GitMcpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/git")
public class GitMcpController {

    @Autowired
    private GitMcpService gitMcpService;

    @PostMapping("/chat")
    public Map<String, String> chat(@RequestBody Map<String, String> request) {
        String question = request.get("question");
        String response = gitMcpService.askGit(question);
        return Map.of("response", response);
    }
}


