package com.edupath.analytics.ml;

public final class LogisticRegression {
    private final double[] weights;
    private double bias;

    public LogisticRegression(int featureCount) {
        this.weights = new double[featureCount];
    }

    public void fit(double[][] x, double[] y, int epochs, double learningRate, double l2) {
        int rows = x.length;

        for (int epoch = 0; epoch < epochs; epoch++) {
            double[] gradient = new double[weights.length];
            double biasGradient = 0.0;

            for (int row = 0; row < rows; row++) {
                double prediction = predictProbability(x[row]);
                double error = prediction - y[row];
                biasGradient += error;
                for (int col = 0; col < weights.length; col++) {
                    gradient[col] += error * x[row][col];
                }
            }

            for (int col = 0; col < weights.length; col++) {
                double regularization = l2 * weights[col];
                weights[col] -= learningRate * ((gradient[col] / rows) + regularization);
            }
            bias -= learningRate * (biasGradient / rows);
        }
    }

    public double predictProbability(double[] features) {
        double score = bias;
        for (int i = 0; i < weights.length; i++) {
            score += weights[i] * features[i];
        }
        return sigmoid(score);
    }

    public double[] predictProbabilities(double[][] features) {
        double[] probabilities = new double[features.length];
        for (int i = 0; i < features.length; i++) {
            probabilities[i] = predictProbability(features[i]);
        }
        return probabilities;
    }

    public double[] weights() {
        return weights.clone();
    }

    private static double sigmoid(double value) {
        if (value >= 0.0) {
            double z = Math.exp(-value);
            return 1.0 / (1.0 + z);
        }
        double z = Math.exp(value);
        return z / (1.0 + z);
    }
}
