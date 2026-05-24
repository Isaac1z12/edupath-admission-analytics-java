package com.edupath.analytics.analysis;

import java.util.Map;

public record ClusterProfile(
        int cluster,
        int size,
        double admissionRate,
        double averageScholarship,
        double averageGpa,
        double averageResearchMonths,
        double averageProjectScore,
        double averageTargetRank,
        Map<String, Integer> majorDistribution
) {
}
