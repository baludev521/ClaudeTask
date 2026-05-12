package com.claude.ClaudeTask;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/claude")
public class ClaudeController {

    private final ClaudeService claudeService;

    public ClaudeController(ClaudeService claudeService) {
        this.claudeService = claudeService;
    }

    @PostMapping("/prompt")
    public String sendPrompt(@RequestBody ClaudeRequest request) {
        return claudeService.invokeClaude(request.getPromptText(), request.getQueryText());
    }
}
