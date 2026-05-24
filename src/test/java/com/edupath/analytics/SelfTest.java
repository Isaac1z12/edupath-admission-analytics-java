package com.edupath.analytics;

import com.edupath.analytics.data.AdmissionRecord;
import com.edupath.analytics.data.CsvAdmissionReader;
import com.edupath.analytics.math.Statistics;
import com.edupath.analytics.metrics.ClassificationMetrics;
import com.edupath.analytics.ml.LogisticRegression;

import java.nio.file.Path;
import java.util.List;

public final class SelfTest {
    private SelfTest() {
    }

    public static void main(String[] args) throws Exception {
        testStatistics();
        testClassificationMetrics();
        testCsvReader();
        testLogisticRegressionLearnsSimpleBoundary();
        System.out.println("All self-tests passed.");
    }

    private static void testStatistics() {
        double[] values = {1, 2, 3, 4, 5};
        assertClose(3.0, Statistics.mean(values), 1e-9, "mean");
        assertClose(3.0, Statistics.percentile(values, 0.5), 1e-9, "median");
        assertClose(1.0, Statistics.correlation(values, values), 1e-9, "correlation");
    }

    private static void testClassificationMetrics() {
        double[] actual = {1, 1, 0, 0};
        double[] probabilities = {0.9, 0.8, 0.2, 0.1};
        ClassificationMetrics metrics = ClassificationMetrics.from(actual, probabilities, 0.5);
        assertClose(1.0, metrics.accuracy(), 1e-9, "accuracy");
        assertClose(1.0, metrics.auc(), 1e-9, "auc");
    }

    private static void testCsvReader() throws Exception {
        List<AdmissionRecord> records = new CsvAdmissionReader().read(Path.of("data", "raw", "admission_profiles.csv"));
        if (records.size() != 60) {
            throw new AssertionError("Expected 60 records, got " + records.size());
        }
        if (!records.get(0).studentId().equals("S001")) {
            throw new AssertionError("Unexpected first student id.");
        }
    }

    private static void testLogisticRegressionLearnsSimpleBoundary() {
        double[][] x = {
                {-2.0}, {-1.0}, {-0.5}, {0.5}, {1.0}, {2.0}
        };
        double[] y = {0, 0, 0, 1, 1, 1};
        LogisticRegression model = new LogisticRegression(1);
        model.fit(x, y, 4_000, 0.1, 0.0);
        if (model.predictProbability(new double[]{-1.5}) >= 0.5) {
            throw new AssertionError("Negative sample should score below threshold.");
        }
        if (model.predictProbability(new double[]{1.5}) <= 0.5) {
            throw new AssertionError("Positive sample should score above threshold.");
        }
    }

    private static void assertClose(double expected, double actual, double tolerance, String label) {
        if (Math.abs(expected - actual) > tolerance) {
            throw new AssertionError(label + ": expected " + expected + ", got " + actual);
        }
    }
}
