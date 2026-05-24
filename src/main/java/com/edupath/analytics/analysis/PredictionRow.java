package com.edupath.analytics.analysis;

import com.edupath.analytics.data.AdmissionRecord;

public record PredictionRow(
        AdmissionRecord record,
        double admissionProbability,
        double scholarshipPrediction,
        int cluster
) {
}
