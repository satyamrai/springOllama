package com.example.springOllama.controller;

import org.springframework.ai.chat.client.ChatClient;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ask")
public class AskController {
    private final ChatClient chatClient;
    public AskController(ChatClient chatClient){
        this.chatClient = chatClient;
    }

    @GetMapping
    public String ask(@RequestParam String question){
        return chatClient.prompt()
                .system("You are a concise, Ai assistance")
                .user(question)
                .call()
                .content();
    }
}
