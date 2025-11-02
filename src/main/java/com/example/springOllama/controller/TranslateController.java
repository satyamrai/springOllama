package com.example.springOllama.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/translate")
public class TranslateController {
    private final ChatClient chatClient;
    public TranslateController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }
    @GetMapping
    public String translate(@RequestParam String word, @RequestParam String language) {
        var template = new PromptTemplate("Translate '{word}' into '{language}' and answer with only translation");
        var prompt = template.render(Map.of("word",word,"language",language));
        return chatClient.prompt().user(prompt).call().content();
    }
}
