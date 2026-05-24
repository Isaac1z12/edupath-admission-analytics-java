package com.edupath.analytics.analysis;

import com.edupath.analytics.config.RunConfig;
import com.edupath.analytics.data.AdmissionRecord;
import com.edupath.analytics.data.CsvAdmissionReader;
import com.edupath.analytics.data.FeatureEngineer;
import com.edupath.analytics.data.FeatureTable;
import com.edupath.analytics.io.CsvReportWriter;
import com.edupath.analytics.io.MarkdownReportWriter;
import com.edupath.analytics.math.Statistics;
import com.edupath.analytics.metrics.ClassificationMetrics;
import com.edupath.analytics.metrics.RegressionMetrics;
import com.edupath.analytics.ml.KMeans;
import com.edupath.analytics.ml.KMeansResult;
import com.edupath.analytics.ml.LinearRegression;
import com.edupath.analytics.ml.LogisticRegression;
import com.edupath.analytics.ml.StandardScaler;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class AnalyticsPipeline {
    public AnalysisResult run(RunConfig config) throws IOException {
        List<AdmissionRecord> records = new CsvAdmissionReader().read(config.inputPath());
        if (records.size() < 20) {
            throw new IllegalArgumentException("At least 20 rows are recommended for this analysis.");
        }

        FeatureTable table = new FeatureEngineer().build(records);
        TrainTestSplit split = TrainTestSplit.stratified(table.admitted(), 0.20, config.seed());
        double[][] trainFeatures = split.matrix(table.features(), true);
        double[][] testFeatures = split.matrix(table.features(), false);
        double[] trainAdmitted = split.vector(table.admitted(), true);
        double[] testAdmitted = split.vector(table.admitted(), false);
        double[] trainScholarship = split.vector(table.scholarshipKUsd(), true);
        double[] testScholarship = split.vector(table.scholarshipKUsd(), false);

        StandardScaler scaler = StandardScaler.fit(trainFeatures);
        double[][] scaledTrainFeatures = scaler.transform(trainFeatures);
        double[][] scaledTestFeatures = scaler.transform(testFeatures);
        double[][] scaledFeatures = scaler.transform(table.features());

        LogisticRegression classifier = new LogisticRegression(table.featureNames().size());
        classifier.fit(scaledTrainFeatures, trainAdmitted, 8_000, 0.06, 0.015);
        double[] admissionProbabilities = classifier.predictProbabilities(scaledFeatures);
        ClassificationMetrics classificationMetrics = ClassificationMetrics.from(
                testAdmitted,
                classifier.predictProbabilities(scaledTestFeatures),
                config.admissionThreshold()
        );

        LinearRegression scholarshipModel = new LinearRegression(table.featureNames().size());
        scholarshipModel.fit(scaledTrainFeatures, trainScholarship, 9_000, 0.025, 0.02);
        double[] scholarshipPredictions = scholarshipModel.predict(scaledFeatures);
        RegressionMetrics regressionMetrics = RegressionMetrics.from(testScholarship, scholarshipModel.predict(scaledTestFeatures));

        KMeansResult kMeansResult = new KMeans().fit(scaledFeatures, config.clusters(), 200, config.seed());
        List<PredictionRow> predictions = buildPredictions(records, admissionProbabilities, scholarshipPredictions, kMeansResult.labels());
        AnalysisResult result = new AnalysisResult(
                records.size(),
                split.trainIndices().length,
                split.testIndices().length,
                Statistics.mean(table.admitted()),
                Statistics.mean(table.scholarshipKUsd()),
                summarizeFeatures(table),
                classificationMetrics,
                regressionMetrics,
                predictions,
                buildClusterProfiles(records, kMeansResult.labels()),
                admissionRateByMajor(records),
                averageScholarshipByMajor(records),
                admissionRateByRegion(records),
                table.featureNames(),
                classifier.weights(),
                scholarshipModel.weights()
        );

        Files.createDirectories(config.outputDir());
        new CsvReportWriter().write(config.outputDir(), result);
        new MarkdownReportWriter().write(config.outputDir().resolve("admission_analytics_report.md"), result, config, kMeansResult.inertia());
        return result;
    }

    private List<FeatureSummary> summarizeFeatures(FeatureTable table) {
        List<FeatureSummary> summaries = new ArrayList<>();
        for (int i = 0; i < table.featureNames().size(); i++) {
            double[] values = Statistics.column(table.features(), i);
            summaries.add(new FeatureSummary(
                    table.featureNames().get(i),
                    Statistics.mean(values),
                    Statistics.standardDeviation(values),
                    Statistics.min(values),
                    Statistics.percentile(values, 0.25),
                    Statistics.percentile(values, 0.50),
                    Statistics.percentile(values, 0.75),
                    Statistics.max(values),
                    Statistics.correlation(values, table.admitted()),
                    Statistics.correlation(values, table.scholarshipKUsd())
            ));
        }

        return summaries.stream()
                .sorted(Comparator.comparingDouble(summary -> -Math.abs(summary.admissionCorrelation())))
                .toList();
    }

    private List<PredictionRow> buildPredictions(
            List<AdmissionRecord> records,
            double[] admissionProbabilities,
            double[] scholarshipPredictions,
            int[] labels
    ) {
        List<PredictionRow> predictions = new ArrayList<>();
        for (int i = 0; i < records.size(); i++) {
            predictions.add(new PredictionRow(
                    records.get(i),
                    admissionProbabilities[i],
                    Math.max(0.0, scholarshipPredictions[i]),
                    labels[i]
            ));
        }
        return predictions.stream()
                .sorted(Comparator.comparingDouble(PredictionRow::admissionProbability).reversed())
                .toList();
    }

    private List<ClusterProfile> buildClusterProfiles(List<AdmissionRecord> records, int[] labels) {
        Map<Integer, List<AdmissionRecord>> grouped = new TreeMap<>();
        for (int i = 0; i < records.size(); i++) {
            grouped.computeIfAbsent(labels[i], ignored -> new ArrayList<>()).add(records.get(i));
        }

        List<ClusterProfile> profiles = new ArrayList<>();
        for (Map.Entry<Integer, List<AdmissionRecord>> entry : grouped.entrySet()) {
            List<AdmissionRecord> clusterRecords = entry.getValue();
            profiles.add(new ClusterProfile(
                    entry.getKey(),
                    clusterRecords.size(),
                    clusterRecords.stream().mapToDouble(record -> record.admitted() ? 1.0 : 0.0).average().orElse(0.0),
                    clusterRecords.stream().mapToDouble(AdmissionRecord::scholarshipKUsd).average().orElse(0.0),
                    clusterRecords.stream().mapToDouble(AdmissionRecord::gpa).average().orElse(0.0),
                    clusterRecords.stream().mapToDouble(AdmissionRecord::researchMonths).average().orElse(0.0),
                    clusterRecords.stream().mapToDouble(AdmissionRecord::projectScore).average().orElse(0.0),
                    clusterRecords.stream().mapToDouble(AdmissionRecord::targetRank).average().orElse(0.0),
                    majorDistribution(clusterRecords)
            ));
        }
        return profiles;
    }

    private Map<String, Integer> majorDistribution(List<AdmissionRecord> records) {
        return records.stream()
                .collect(Collectors.groupingBy(AdmissionRecord::majorTrack, TreeMap::new, Collectors.summingInt(record -> 1)));
    }

    private Map<String, Double> admissionRateByMajor(List<AdmissionRecord> records) {
        return groupedAverage(records, AdmissionRecord::majorTrack, record -> record.admitted() ? 1.0 : 0.0);
    }

    private Map<String, Double> averageScholarshipByMajor(List<AdmissionRecord> records) {
        return groupedAverage(records, AdmissionRecord::majorTrack, AdmissionRecord::scholarshipKUsd);
    }

    private Map<String, Double> admissionRateByRegion(List<AdmissionRecord> records) {
        return groupedAverage(records, AdmissionRecord::region, record -> record.admitted() ? 1.0 : 0.0);
    }

    private Map<String, Double> groupedAverage(
            List<AdmissionRecord> records,
            GroupKeyExtractor keyExtractor,
            MetricExtractor metricExtractor
    ) {
        Map<String, List<Double>> values = new TreeMap<>();
        for (AdmissionRecord record : records) {
            values.computeIfAbsent(keyExtractor.key(record), ignored -> new ArrayList<>()).add(metricExtractor.value(record));
        }

        Map<String, Double> averages = new LinkedHashMap<>();
        for (Map.Entry<String, List<Double>> entry : values.entrySet()) {
            double average = entry.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            averages.put(entry.getKey(), average);
        }
        return averages;
    }

    @FunctionalInterface
    private interface GroupKeyExtractor {
        String key(AdmissionRecord record);
    }

    @FunctionalInterface
    private interface MetricExtractor {
        double value(AdmissionRecord record);
    }
}
