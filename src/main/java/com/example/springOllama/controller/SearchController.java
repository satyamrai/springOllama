package com.example.springOllama.controller;

import com.example.springOllama.service.SimpleRetriever;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/search")
public class SearchController {
    private final SimpleRetriever retriever;
    private final ChatClient chatClient;
    public SearchController(SimpleRetriever retriever, ChatClient chatClient) {
        this.chatClient = chatClient;
        this.retriever = retriever;
    }

    @GetMapping
    public String search(@RequestParam String query,@RequestParam(defaultValue = "3") int k) {
        var top = retriever.topK(query,k);
        StringBuilder context = new StringBuilder();
        for(var s: top) {
            context.append("-").append(retriever.getText(s.id()))
                    .append("(score: ").append(String.format("%.3f",s.score())).append(")\n");
        }
        String userPrompt = """
                Use ONLY the context below to answer.If it is insufficient, say so.
                
                Context:
                %s
                
                Question: %s
                """.formatted(context,query);
        return chatClient.prompt()
                .system("You are concise and cite which context bullet(s) you used.")
                .user(userPrompt)
                .call()
                .content();
    }
    @PostMapping(value="/add", consumes = MediaType.TEXT_PLAIN_VALUE)
    public String add(@RequestBody String text,
                      @RequestParam(required = false) String id) {
        if(text == null || text.isBlank()) return "Provide non-empty text";
        return retriever.add(id,text);
    }
    @GetMapping("/nearest")
    public String nearest(@RequestParam String query){
        return retriever.nearestText(query);
    }

}
