package com.edupath.analytics.metrics;

import com.edupath.analytics.math.Statistics;

public record ClassificationMetrics(
        double accuracy,
        double precision,
        double recall,
        double f1,
        double auc,
        double logLoss,
        int truePositive,
        int falsePositive,
        int trueNegative,
        int falseNegative
) {
    public static ClassificationMetrics from(double[] actual, double[] probabilities, double threshold) {
        int tp = 0;
        int fp = 0;
        int tn = 0;
        int fn = 0;
        double logLoss = 0.0;

        for (int i = 0; i < actual.length; i++) {
            boolean predicted = probabilities[i] >= threshold;
            boolean observed = actual[i] >= 0.5;
            if (predicted && observed) {
                tp++;
            } else if (predicted) {
                fp++;
            } else if (observed) {
                fn++;
            } else {
                tn++;
            }

            double p = Statistics.clamp(probabilities[i], 1e-12, 1.0 - 1e-12);
            logLoss += -(actual[i] * Math.log(p) + (1.0 - actual[i]) * Math.log(1.0 - p));
        }

        double accuracy = (double) (tp + tn) / actual.length;
        double precision = tp + fp == 0 ? 0.0 : (double) tp / (tp + fp);
        double recall = tp + fn == 0 ? 0.0 : (double) tp / (tp + fn);
        double f1 = precision + recall == 0.0 ? 0.0 : 2.0 * precision * recall / (precision + recall);
        return new ClassificationMetrics(
                accuracy,
                precision,
                recall,
                f1,
                auc(actual, probabilities),
                logLoss / actual.length,
                tp,
                fp,
                tn,
                fn
        );
    }

    private static double auc(double[] actual, double[] probabilities) {
        int positives = 0;
        int negatives = 0;
        double score = 0.0;

        for (int i = 0; i < actual.length; i++) {
            if (actual[i] >= 0.5) {
                positives++;
            } else {
                negatives++;
            }
        }
        if (positives == 0 || negatives == 0) {
            return Double.NaN;
        }

        for (int i = 0; i < actual.length; i++) {
            if (actual[i] < 0.5) {
                continue;
            }
            for (int j = 0; j < actual.length; j++) {
                if (actual[j] >= 0.5) {
                    continue;
                }
                if (probabilities[i] > probabilities[j]) {
                    score += 1.0;
                } else if (probabilities[i] == probabilities[j]) {
                    score += 0.5;
                }
            }
        }

        return score / (positives * negatives);
    }
}
