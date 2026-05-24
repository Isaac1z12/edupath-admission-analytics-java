package com.edupath.analytics;

import com.edupath.analytics.analysis.AnalyticsPipeline;
import com.edupath.analytics.config.RunConfig;

public final class Application {
    private Application() {
    }

    public static void main(String[] args) throws Exception {
        RunConfig config = RunConfig.fromArgs(args);
        new AnalyticsPipeline().run(config);

        System.out.println("Analysis complete.");
        System.out.println("Report: " + config.outputDir().resolve("admission_analytics_report.md"));
        System.out.println("Predictions: " + config.outputDir().resolve("predictions.csv"));
        System.out.println("Clusters: " + config.outputDir().resolve("cluster_summary.csv"));
    }
}
