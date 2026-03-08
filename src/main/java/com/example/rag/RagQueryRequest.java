package com.example.rag;

import lombok.Data;

import java.util.Map;

@Data
public class RagQueryRequest {
    private String query;
    private Integer top_k = 5;
    private Map<String, Object> filters;
    private String mode = "answer";

    public String getQuery() { return query; }
    public Integer getTop_k() { return top_k == null ? 3 : top_k; }
}