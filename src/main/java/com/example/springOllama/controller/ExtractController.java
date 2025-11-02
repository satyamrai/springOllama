package com.example.springOllama.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/extract")
public class ExtractController {
    public record Person(String name,Integer age,String city, String temperature){};
    private final ChatClient chatClient;
    public ExtractController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }
    @GetMapping
    public Person extract(@RequestParam String sentence) {
        String instruction = """
                Extract a JSON object with fields: name: (string), age(integer),city(string),temperature(string).
                TEXT: %s
                """.formatted(sentence);
        return chatClient.prompt()
                .system("Return only valid JSON for the requested scheme.")
                .user(instruction)
                .call()
                .entity(Person.class);
    }
}
