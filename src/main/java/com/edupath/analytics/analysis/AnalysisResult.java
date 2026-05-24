package com.edupath.analytics.analysis;

import com.edupath.analytics.metrics.ClassificationMetrics;
import com.edupath.analytics.metrics.RegressionMetrics;

import java.util.List;
import java.util.Map;

public record AnalysisResult(
        int rowCount,
        int trainingRows,
        int testRows,
        double admissionRate,
        double averageScholarship,
        List<FeatureSummary> featureSummaries,
        ClassificationMetrics classificationMetrics,
        RegressionMetrics regressionMetrics,
        List<PredictionRow> predictions,
        List<ClusterProfile> clusters,
        Map<String, Double> admissionRateByMajor,
        Map<String, Double> averageScholarshipByMajor,
        Map<String, Double> admissionRateByRegion,
        List<String> featureNames,
        double[] classifierWeights,
        double[] scholarshipWeights
) {
}
