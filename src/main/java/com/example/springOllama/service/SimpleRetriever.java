package com.example.springOllama.service;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SimpleRetriever {
    private final EmbeddingModel embeddingModel;

    private final Map<String,String> texts = new ConcurrentHashMap<>();
    private final Map<String, float[]> vectors = new ConcurrentHashMap<>();

    public SimpleRetriever(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
        // Add context
        add("cow-1", "Cows are domesticated animals that belong to the species Bos taurus.");
        add("cow-2", "Cows are herbivores and primarily eat grass, hay, and silage.");
        add("cow-3", "A cow has four stomach compartments: rumen, reticulum, omasum, and abomasum.");
        add("cow-4", "Cows are ruminants, meaning they regurgitate and re-chew their food to aid digestion.");
        add("cow-5", "The average dairy cow produces about 25 to 30 liters of milk per day.");
        add("cow-6", "Cows have a strong social structure and form close bonds with other cows.");
        add("cow-7", "India has the largest cattle population in the world.");
        add("cow-8", "Cows can live for about 15 to 20 years under good care.");
        add("cow-9", "The gestation period of a cow is around nine months, similar to humans.");
        add("cow-10", "Cows are considered sacred animals in Hinduism and are protected in many parts of India.");
    }
    public String add(String id, String text) {
        String safeId = (id==null || id.isBlank()) ? UUID.randomUUID().toString() : id;
        texts.put(safeId,text);
        vectors.put(safeId,embeddingModel.embed(text));
        return safeId;
    }
    public record Scored(String id, double score){};
    public List<Scored> topK(String query, int k) {
        float[] q = embeddingModel.embed(query);
        return texts.keySet().stream()
                .map(id -> new Scored(id,cosine(q, vectors.get(id))))
                .sorted(Comparator.comparingDouble(Scored::score).reversed())
                .limit(Math.max(k,1))
                .toList();
    }
    public String nearestText(String query) {
        return topK(query,1).stream()
                .findFirst()
                .map(s->texts.get(s.id()))
                .orElse("No Match");
    }
    public String getText(String id) {
        return texts.get(id);
    }
    private static double cosine(float[] a, float[] b) {
        if(a== null || b== null || a.length == 0 || b.length == 0 || a.length!=b.length) return -1.0;
        double dot = 0,na =0, nb = 0;
        for(int i = 0; i< a.length; i++){
            float x = a[i],y = b[i];
            dot +=x*y; na +=x*x; nb +=y*y;
        }
        double denom = Math.sqrt(na)* Math.sqrt(nb);
        return (denom == 0) ? -1.0 : (dot/denom);
    }
}
