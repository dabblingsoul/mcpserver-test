package com.example.rag;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * The Orchestrator (The Brain)
 *
 * This is the most important piece. It performs the RAG algorithm:
 *
 * Step 1 — Embed the question
 *          float[] embedding = ollama.embed(query);
 * Step 2 — Retrieve similar docs
 *          repo.search(embedding, topK);
 * Step 3 — Build context
 *          context = rows.stream().map(...).join();
 * Step 4 — Construct augmented prompt
 *         "Answer based on context:\n" + context + "\nQuestion:" + query;
 * Step 5 — Generate answer
 *          ollama.generate(prompt);
 *
 *                ┌──────────────────┐
 *                │   PostgreSQL     │
 *                │   + pgvector     │
 *                │ (Semantic Memory)│
 *                └────────┬─────────┘
 *                         │
 *                         │ retrieve similar
 *                         │
 * User → Spring → RagService → OllamaClient
 *                         │
 *                         │ generate answer
 *                         ▼
 *                    Ollama LLM
 *
 * 🏗 How To Reuse This Setup in Future, Whenever you want RAG:
 *
 * Step 1 — Choose Embedding Model
 *   * Must match vector dimension.
 * * Example:
 *   * nomic-embed-text → 768
 *   * others → 1536, etc.
 *
 * Step 2 — Create Vector Table
 *      embedding vector(DIMENSION)
 *
 * Step 3 — Ingest Documents
 *      For each document:
 *          chunk text
 *          embed chunk
 *          store chunk + embedding
 *
 * Step 4 — Query Flow
 *  Embed query
 *  Retrieve top K
 *  Build prompt, Generate answer, That’s it.
 *
 * 🧩 What Each Component Is In One Sentence
 *
 * Docker → isolated database container
 * PostgreSQL → structured storage
 * pgvector → semantic similarity engine
 *
 * Ollama → local LLM runtime
 * Embedding model → meaning encoder
 * Generation model → reasoning engine
 * Spring Boot → API server
 * RagService → orchestration layer
 *
 * 🏆 The Deep Mental Model
 * RAG is simply:
 * Geometry (vectors) + Language Model (reasoning)
 * Vectors give relevance.
 * LLM gives synthesis.
 *
 * Without vectors → hallucination.
 * Without LLM → no explanation.
 * Together → grounded intelligence.
 *
 * If you want next, I can:
 *
 * Show you how to properly ingest documents (so sources aren’t empty)
 * Show you production RAG architecture
 * Add indexing (IVFFlat) for scaling
 * Add chunking strategy
 * Add re-ranking layer
 * Or explain how to turn this into HA production deployment
 *
 */
@Service
public class RagService {
    private final OllamaClient ollama;
    private final DocumentRepository repo;

    public RagService(OllamaClient ollama, DocumentRepository repo) {
        this.ollama = ollama;
        this.repo = repo;
    }

    private static RagQueryResponse.Source apply(DocumentResult r) {
        RagQueryResponse.Source s = new RagQueryResponse.Source();
        s.setTitle(r.title());
        s.setChunk(r.content());
        s.setUrl(r.url());
        s.setScore(((Number) r.score()).doubleValue());
        return s;
    }

    public RagQueryResponse query(String query, int topK) {
        float[] embedding = ollama.embed(query);
        List<DocumentResult> rows = repo.search(embedding, topK);

        String context = rows.stream()
                .map(DocumentResult::content)
                .collect(Collectors.joining("\n\n"));

        String prompt = "Answer based on context:\n"
                + context
                + "\nQuestion:" + query;

        String answer = ollama.generate(prompt);
        RagQueryResponse resp = new RagQueryResponse();
        resp.setAnswer(answer);

        resp.setSources(rows.stream().map(RagService::apply).toList());
        return resp;
    }
}
