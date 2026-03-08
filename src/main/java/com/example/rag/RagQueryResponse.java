package com.example.rag;

import lombok.Data;

import java.util.List;

@Data
public class RagQueryResponse {
    private String answer;
    private List<Source> sources;

    @Data
    public static class Source {
        private String title;
        private String url;
        private String chunk;
        private Double score;
    }
}
