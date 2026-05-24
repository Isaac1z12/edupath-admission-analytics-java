package com.edupath.analytics.metrics;

import com.edupath.analytics.math.Statistics;

public record RegressionMetrics(double mae, double rmse, double r2) {
    public static RegressionMetrics from(double[] actual, double[] predicted) {
        double absoluteError = 0.0;
        double squaredError = 0.0;
        double mean = Statistics.mean(actual);
        double totalVariance = 0.0;

        for (int i = 0; i < actual.length; i++) {
            double error = predicted[i] - actual[i];
            absoluteError += Math.abs(error);
            squaredError += error * error;
            double delta = actual[i] - mean;
            totalVariance += delta * delta;
        }

        double mae = absoluteError / actual.length;
        double rmse = Math.sqrt(squaredError / actual.length);
        double r2 = totalVariance == 0.0 ? 0.0 : 1.0 - (squaredError / totalVariance);
        return new RegressionMetrics(mae, rmse, r2);
    }
}
