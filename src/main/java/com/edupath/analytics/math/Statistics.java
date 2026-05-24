package com.edupath.analytics.math;

import java.util.Arrays;

public final class Statistics {
    private Statistics() {
    }

    public static double mean(double[] values) {
        if (values.length == 0) {
            return Double.NaN;
        }
        double sum = 0.0;
        for (double value : values) {
            sum += value;
        }
        return sum / values.length;
    }

    public static double standardDeviation(double[] values) {
        if (values.length <= 1) {
            return 0.0;
        }
        double mean = mean(values);
        double sumSquared = 0.0;
        for (double value : values) {
            double delta = value - mean;
            sumSquared += delta * delta;
        }
        return Math.sqrt(sumSquared / (values.length - 1));
    }

    public static double min(double[] values) {
        double result = Double.POSITIVE_INFINITY;
        for (double value : values) {
            result = Math.min(result, value);
        }
        return result;
    }

    public static double max(double[] values) {
        double result = Double.NEGATIVE_INFINITY;
        for (double value : values) {
            result = Math.max(result, value);
        }
        return result;
    }

    public static double percentile(double[] values, double percentile) {
        if (values.length == 0) {
            return Double.NaN;
        }
        double[] copy = Arrays.copyOf(values, values.length);
        Arrays.sort(copy);
        double index = percentile * (copy.length - 1);
        int lower = (int) Math.floor(index);
        int upper = (int) Math.ceil(index);
        if (lower == upper) {
            return copy[lower];
        }
        double weight = index - lower;
        return copy[lower] * (1.0 - weight) + copy[upper] * weight;
    }

    public static double correlation(double[] left, double[] right) {
        if (left.length != right.length) {
            throw new IllegalArgumentException("Arrays must have the same length.");
        }
        if (left.length <= 1) {
            return Double.NaN;
        }

        double leftMean = mean(left);
        double rightMean = mean(right);
        double numerator = 0.0;
        double leftSum = 0.0;
        double rightSum = 0.0;

        for (int i = 0; i < left.length; i++) {
            double leftDelta = left[i] - leftMean;
            double rightDelta = right[i] - rightMean;
            numerator += leftDelta * rightDelta;
            leftSum += leftDelta * leftDelta;
            rightSum += rightDelta * rightDelta;
        }

        double denominator = Math.sqrt(leftSum * rightSum);
        return denominator == 0.0 ? 0.0 : numerator / denominator;
    }

    public static double[] column(double[][] matrix, int columnIndex) {
        double[] column = new double[matrix.length];
        for (int i = 0; i < matrix.length; i++) {
            column[i] = matrix[i][columnIndex];
        }
        return column;
    }

    public static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
