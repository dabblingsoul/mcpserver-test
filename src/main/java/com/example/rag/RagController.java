package com.example.rag;

import org.springframework.web.bind.annotation.*;

@RestController
public class RagController {
    private final RagService service;

    public RagController(RagService service) {
        this.service = service;
    }

    @PostMapping("/query")
    public RagQueryResponse query(@RequestBody RagQueryRequest req) {
        return service.query(
                req.getQuery(),
                req.getTop_k() == null ? 3 : req.getTop_k()
        );
    }
}