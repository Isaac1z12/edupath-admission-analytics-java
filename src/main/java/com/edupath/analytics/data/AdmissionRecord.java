package com.edupath.analytics.data;

import java.util.Map;

public record AdmissionRecord(
        String studentId,
        String region,
        String majorTrack,
        double gpa,
        int greQuant,
        int greVerbal,
        int toefl,
        int researchMonths,
        int internshipMonths,
        int publicationCount,
        double projectScore,
        double recommendationScore,
        double statementScore,
        int targetRank,
        double scholarshipKUsd,
        boolean admitted
) {
    public static AdmissionRecord fromRow(Map<String, String> row) {
        return new AdmissionRecord(
                value(row, "student_id"),
                value(row, "region"),
                value(row, "major_track"),
                Double.parseDouble(value(row, "gpa")),
                Integer.parseInt(value(row, "gre_quant")),
                Integer.parseInt(value(row, "gre_verbal")),
                Integer.parseInt(value(row, "toefl")),
                Integer.parseInt(value(row, "research_months")),
                Integer.parseInt(value(row, "internship_months")),
                Integer.parseInt(value(row, "publication_count")),
                Double.parseDouble(value(row, "project_score")),
                Double.parseDouble(value(row, "recommendation_score")),
                Double.parseDouble(value(row, "statement_score")),
                Integer.parseInt(value(row, "target_rank")),
                Double.parseDouble(value(row, "scholarship_k_usd")),
                "1".equals(value(row, "admitted")) || Boolean.parseBoolean(value(row, "admitted"))
        );
    }

    private static String value(Map<String, String> row, String column) {
        String value = row.get(column);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing required column value: " + column);
        }
        return value.trim();
    }
}
