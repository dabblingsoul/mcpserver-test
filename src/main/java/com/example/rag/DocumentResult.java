package com.example.rag;

import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public record DocumentResult(String title, String content, String url, double score) implements RowMapper {

    @Override
    public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
        return mapRow1(rs, rowNum);
    }

    public static DocumentResult mapRow1(ResultSet rs, int rowNum) throws SQLException {
        return new DocumentResult(
                rs.getString("title"),
                rs.getString("content"),
                rs.getString("url"),
                rs.getDouble("score")
        );
    }

    @Override
    public String title() {
        return title;
    }

    @Override
    public String content() {
        return content;
    }

    @Override
    public String url() {
        return url;
    }

    @Override
    public double score() {
        return score;
    }
}
