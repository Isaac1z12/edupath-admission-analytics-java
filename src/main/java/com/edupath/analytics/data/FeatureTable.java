package com.edupath.analytics.data;

import java.util.List;

public record FeatureTable(
        List<String> featureNames,
        double[][] features,
        double[] admitted,
        double[] scholarshipKUsd
) {
}
