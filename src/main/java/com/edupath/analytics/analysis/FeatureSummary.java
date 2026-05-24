package com.edupath.analytics.analysis;

public record FeatureSummary(
        String name,
        double mean,
        double standardDeviation,
        double min,
        double p25,
        double median,
        double p75,
        double max,
        double admissionCorrelation,
        double scholarshipCorrelation
) {
}
