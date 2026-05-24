package com.edupath.analytics.io;

import com.edupath.analytics.analysis.AnalysisResult;
import com.edupath.analytics.analysis.ClusterProfile;
import com.edupath.analytics.analysis.FeatureSummary;
import com.edupath.analytics.analysis.PredictionRow;
import com.edupath.analytics.data.AdmissionRecord;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;

public final class CsvReportWriter {
    public void write(Path outputDir, AnalysisResult result) throws IOException {
        Files.createDirectories(outputDir);
        writeFeatureSummary(outputDir.resolve("feature_summary.csv"), result);
        writePredictions(outputDir.resolve("predictions.csv"), result);
        writeClusterSummary(outputDir.resolve("cluster_summary.csv"), result);
    }

    private void writeFeatureSummary(Path path, AnalysisResult result) throws IOException {
        StringBuilder builder = new StringBuilder();
        builder.append("feature,mean,std,min,p25,median,p75,max,admission_correlation,scholarship_correlation\n");
        for (FeatureSummary summary : result.featureSummaries()) {
            builder.append(csv(summary.name())).append(',')
                    .append(number(summary.mean())).append(',')
                    .append(number(summary.standardDeviation())).append(',')
                    .append(number(summary.min())).append(',')
                    .append(number(summary.p25())).append(',')
                    .append(number(summary.median())).append(',')
                    .append(number(summary.p75())).append(',')
                    .append(number(summary.max())).append(',')
                    .append(number(summary.admissionCorrelation())).append(',')
                    .append(number(summary.scholarshipCorrelation())).append('\n');
        }
        Files.writeString(path, builder.toString(), StandardCharsets.UTF_8);
    }

    private void writePredictions(Path path, AnalysisResult result) throws IOException {
        StringBuilder builder = new StringBuilder();
        builder.append("student_id,region,major_track,gpa,target_rank,actual_admitted,predicted_admission_probability,actual_scholarship_k_usd,predicted_scholarship_k_usd,cluster\n");
        for (PredictionRow row : result.predictions()) {
            AdmissionRecord record = row.record();
            builder.append(csv(record.studentId())).append(',')
                    .append(csv(record.region())).append(',')
                    .append(csv(record.majorTrack())).append(',')
                    .append(number(record.gpa())).append(',')
                    .append(record.targetRank()).append(',')
                    .append(record.admitted() ? 1 : 0).append(',')
                    .append(number(row.admissionProbability())).append(',')
                    .append(number(record.scholarshipKUsd())).append(',')
                    .append(number(row.scholarshipPrediction())).append(',')
                    .append(row.cluster()).append('\n');
        }
        Files.writeString(path, builder.toString(), StandardCharsets.UTF_8);
    }

    private void writeClusterSummary(Path path, AnalysisResult result) throws IOException {
        StringBuilder builder = new StringBuilder();
        builder.append("cluster,size,admission_rate,average_scholarship_k_usd,average_gpa,average_research_months,average_project_score,average_target_rank,major_distribution\n");
        for (ClusterProfile profile : result.clusters()) {
            builder.append(profile.cluster()).append(',')
                    .append(profile.size()).append(',')
                    .append(number(profile.admissionRate())).append(',')
                    .append(number(profile.averageScholarship())).append(',')
                    .append(number(profile.averageGpa())).append(',')
                    .append(number(profile.averageResearchMonths())).append(',')
                    .append(number(profile.averageProjectScore())).append(',')
                    .append(number(profile.averageTargetRank())).append(',')
                    .append(csv(formatDistribution(profile.majorDistribution()))).append('\n');
        }
        Files.writeString(path, builder.toString(), StandardCharsets.UTF_8);
    }

    private String formatDistribution(Map<String, Integer> distribution) {
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<String, Integer> entry : distribution.entrySet()) {
            if (builder.length() > 0) {
                builder.append("; ");
            }
            builder.append(entry.getKey()).append('=').append(entry.getValue());
        }
        return builder.toString();
    }

    private String csv(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return '"' + value.replace("\"", "\"\"") + '"';
        }
        return value;
    }

    private String number(double value) {
        return String.format(Locale.US, "%.4f", value);
    }
}
