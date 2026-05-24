package com.edupath.analytics.io;

import com.edupath.analytics.analysis.AnalysisResult;
import com.edupath.analytics.analysis.ClusterProfile;
import com.edupath.analytics.analysis.FeatureSummary;
import com.edupath.analytics.config.RunConfig;
import com.edupath.analytics.metrics.ClassificationMetrics;
import com.edupath.analytics.metrics.RegressionMetrics;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Locale;
import java.util.Map;
import java.util.stream.IntStream;

public final class MarkdownReportWriter {
    public void write(Path path, AnalysisResult result, RunConfig config, double inertia) throws IOException {
        StringBuilder builder = new StringBuilder();
        builder.append("# EduPath Admission Analytics Report\n\n");
        builder.append("Generated on ").append(LocalDate.now()).append(".\n\n");
        builder.append("## Executive Summary\n\n");
        builder.append("- Records analyzed: ").append(result.rowCount()).append('\n');
        builder.append("- Training rows: ").append(result.trainingRows()).append('\n');
        builder.append("- Holdout test rows: ").append(result.testRows()).append('\n');
        builder.append("- Observed admission rate: ").append(percent(result.admissionRate())).append('\n');
        builder.append("- Average scholarship: $").append(number(result.averageScholarship())).append("K\n");
        builder.append("- Admission decision threshold: ").append(percent(config.admissionThreshold())).append('\n');
        builder.append("- K-Means clusters: ").append(config.clusters()).append(" with inertia ").append(number(inertia)).append("\n\n");

        ClassificationMetrics cm = result.classificationMetrics();
        RegressionMetrics rm = result.regressionMetrics();
        builder.append("## Model Quality\n\n");
        builder.append("Metrics below are calculated on the stratified holdout test set.\n\n");
        builder.append("| Task | Metric | Value |\n");
        builder.append("| --- | --- | ---: |\n");
        builder.append("| Admission classification | Accuracy | ").append(percent(cm.accuracy())).append(" |\n");
        builder.append("| Admission classification | Precision | ").append(percent(cm.precision())).append(" |\n");
        builder.append("| Admission classification | Recall | ").append(percent(cm.recall())).append(" |\n");
        builder.append("| Admission classification | F1 | ").append(number(cm.f1())).append(" |\n");
        builder.append("| Admission classification | ROC AUC | ").append(number(cm.auc())).append(" |\n");
        builder.append("| Admission classification | Log loss | ").append(number(cm.logLoss())).append(" |\n");
        builder.append("| Scholarship regression | MAE | $").append(number(rm.mae())).append("K |\n");
        builder.append("| Scholarship regression | RMSE | $").append(number(rm.rmse())).append("K |\n");
        builder.append("| Scholarship regression | R2 | ").append(number(rm.r2())).append(" |\n\n");

        builder.append("Confusion matrix: TP=").append(cm.truePositive())
                .append(", FP=").append(cm.falsePositive())
                .append(", TN=").append(cm.trueNegative())
                .append(", FN=").append(cm.falseNegative())
                .append(".\n\n");

        builder.append("## Highest Signal Features\n\n");
        builder.append("| Feature | Mean | Std | Median | Admission Corr. | Scholarship Corr. |\n");
        builder.append("| --- | ---: | ---: | ---: | ---: | ---: |\n");
        result.featureSummaries().stream().limit(8).forEach(summary ->
                builder.append("| ").append(summary.name())
                        .append(" | ").append(number(summary.mean()))
                        .append(" | ").append(number(summary.standardDeviation()))
                        .append(" | ").append(number(summary.median()))
                        .append(" | ").append(number(summary.admissionCorrelation()))
                        .append(" | ").append(number(summary.scholarshipCorrelation()))
                        .append(" |\n")
        );
        builder.append('\n');

        builder.append("## Major-Level Outcomes\n\n");
        builder.append("| Major Track | Admission Rate | Avg Scholarship |\n");
        builder.append("| --- | ---: | ---: |\n");
        for (Map.Entry<String, Double> entry : result.admissionRateByMajor().entrySet()) {
            builder.append("| ").append(entry.getKey())
                    .append(" | ").append(percent(entry.getValue()))
                    .append(" | $").append(number(result.averageScholarshipByMajor().get(entry.getKey()))).append("K |\n");
        }
        builder.append('\n');

        builder.append("## Region-Level Admission Rate\n\n");
        builder.append("| Region | Admission Rate |\n");
        builder.append("| --- | ---: |\n");
        for (Map.Entry<String, Double> entry : result.admissionRateByRegion().entrySet()) {
            builder.append("| ").append(entry.getKey()).append(" | ").append(percent(entry.getValue())).append(" |\n");
        }
        builder.append('\n');

        builder.append("## Cluster Personas\n\n");
        builder.append("| Cluster | Size | Admission Rate | Avg Scholarship | Avg GPA | Avg Research | Avg Project | Avg Target Rank | Major Mix |\n");
        builder.append("| ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | --- |\n");
        for (ClusterProfile profile : result.clusters()) {
            builder.append("| ").append(profile.cluster())
                    .append(" | ").append(profile.size())
                    .append(" | ").append(percent(profile.admissionRate()))
                    .append(" | $").append(number(profile.averageScholarship())).append("K")
                    .append(" | ").append(number(profile.averageGpa()))
                    .append(" | ").append(number(profile.averageResearchMonths()))
                    .append(" | ").append(number(profile.averageProjectScore()))
                    .append(" | ").append(number(profile.averageTargetRank()))
                    .append(" | ").append(profile.majorDistribution())
                    .append(" |\n");
        }
        builder.append('\n');

        builder.append("## Interpretable Model Weights\n\n");
        builder.append("Weights are learned on standardized features, so larger absolute values indicate stronger model influence.\n\n");
        builder.append("| Feature | Admission Weight | Scholarship Weight |\n");
        builder.append("| --- | ---: | ---: |\n");
        IntStream.range(0, result.featureNames().size())
                .boxed()
                .sorted(Comparator.comparingDouble(i -> -Math.abs(result.classifierWeights()[i])))
                .forEach(index -> builder.append("| ")
                        .append(result.featureNames().get(index))
                        .append(" | ").append(number(result.classifierWeights()[index]))
                        .append(" | ").append(number(result.scholarshipWeights()[index]))
                        .append(" |\n"));
        builder.append('\n');

        builder.append("## Portfolio Talking Points\n\n");
        builder.append("- Built a reproducible Java analytics pipeline covering CSV ingestion, feature engineering, supervised learning, clustering, metrics, and report generation.\n");
        builder.append("- Implemented logistic regression, linear regression, standardization, K-Means, AUC, and regression metrics without external machine-learning dependencies.\n");
        builder.append("- Framed the analysis around graduate admission strategy, a concrete domain that connects data science with international education planning.\n");

        Files.writeString(path, builder.toString(), StandardCharsets.UTF_8);
    }

    private String percent(double value) {
        return String.format(Locale.US, "%.1f%%", value * 100.0);
    }

    private String number(double value) {
        return String.format(Locale.US, "%.4f", value);
    }
}
