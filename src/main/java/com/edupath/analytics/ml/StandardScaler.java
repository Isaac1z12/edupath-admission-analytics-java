package com.edupath.analytics.ml;

import com.edupath.analytics.math.Statistics;

public final class StandardScaler {
    private final double[] means;
    private final double[] standardDeviations;

    private StandardScaler(double[] means, double[] standardDeviations) {
        this.means = means;
        this.standardDeviations = standardDeviations;
    }

    public static StandardScaler fit(double[][] values) {
        int columns = values[0].length;
        double[] means = new double[columns];
        double[] standardDeviations = new double[columns];

        for (int column = 0; column < columns; column++) {
            double[] columnValues = Statistics.column(values, column);
            means[column] = Statistics.mean(columnValues);
            double sd = Statistics.standardDeviation(columnValues);
            standardDeviations[column] = sd == 0.0 ? 1.0 : sd;
        }

        return new StandardScaler(means, standardDeviations);
    }

    public double[][] transform(double[][] values) {
        double[][] transformed = new double[values.length][values[0].length];
        for (int row = 0; row < values.length; row++) {
            transformed[row] = transform(values[row]);
        }
        return transformed;
    }

    public double[] transform(double[] values) {
        double[] transformed = new double[values.length];
        for (int i = 0; i < values.length; i++) {
            transformed[i] = (values[i] - means[i]) / standardDeviations[i];
        }
        return transformed;
    }
}
