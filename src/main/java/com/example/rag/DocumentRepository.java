package com.example.rag;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Semantic Search Engine
 */
@Repository
public class DocumentRepository {
    private final JdbcTemplate jdbc;

    public DocumentRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<DocumentResult> search(float[] embedding, int topK) {
        String vec = toPgVector(embedding);

        return jdbc.query("""
            SELECT title, content, url,
                   embedding <=> ?::vector AS score
            FROM documents
            ORDER BY embedding <=> ?::vector
            LIMIT ?
            """,
                DocumentResult::mapRow1,
                vec, vec, topK);
    }

    private String toPgVector(float[] v) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < v.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(v[i]);
        }
        sb.append("]");
        return sb.toString();
    }
}
