package com.edupath.analytics.data;

import java.util.List;

public final class FeatureEngineer {
    private static final List<String> FEATURE_NAMES = List.of(
            "gpa",
            "gre_quant",
            "gre_verbal",
            "toefl",
            "research_months",
            "internship_months",
            "publication_count",
            "project_score",
            "recommendation_score",
            "statement_score",
            "target_rank"
    );

    public FeatureTable build(List<AdmissionRecord> records) {
        double[][] features = new double[records.size()][FEATURE_NAMES.size()];
        double[] admitted = new double[records.size()];
        double[] scholarship = new double[records.size()];

        for (int i = 0; i < records.size(); i++) {
            AdmissionRecord record = records.get(i);
            features[i] = toFeatures(record);
            admitted[i] = record.admitted() ? 1.0 : 0.0;
            scholarship[i] = record.scholarshipKUsd();
        }

        return new FeatureTable(FEATURE_NAMES, features, admitted, scholarship);
    }

    public static double[] toFeatures(AdmissionRecord record) {
        return new double[]{
                record.gpa(),
                record.greQuant(),
                record.greVerbal(),
                record.toefl(),
                record.researchMonths(),
                record.internshipMonths(),
                record.publicationCount(),
                record.projectScore(),
                record.recommendationScore(),
                record.statementScore(),
                record.targetRank()
        };
    }
}
