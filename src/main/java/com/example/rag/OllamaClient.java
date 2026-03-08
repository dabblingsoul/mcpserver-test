package com.example.rag;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * AI Connector Layer
 */
@Component
public class OllamaClient {
    private final RestTemplate rest = new RestTemplate();

    public float[] embed(String text) {
        Map<String, Object> req = Map.of(
                "model", "nomic-embed-text",
                "prompt", text
        );

        Map res = rest.postForObject(
                "http://localhost:11434/api/embeddings",
                req,
                Map.class
        );

        List<Double> vec = (List<Double>) res.get("embedding");
        float[] out = new float[vec.size()];
        for (int i = 0; i < vec.size(); i++)
            out[i] = vec.get(i).floatValue();

        return out;
    }

    public String generate(String prompt) {
        Map<String, Object> req = Map.of(
                //"model", "phi3:mini",
                "model", "gemma3:1b",
                "prompt", prompt,
                "stream", false,
                "options", Map.of(
                        "num_ctx", 2048,
                        "temperature", 0.2
                )
        );

        Map res = rest.postForObject(
                "http://localhost:11434/api/generate",
                req,
                Map.class
        );
        return (String) res.get("response");
    }
}