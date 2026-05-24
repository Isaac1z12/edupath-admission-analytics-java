package com.edupath.analytics.config;

import java.nio.file.Path;
import java.util.Locale;

public record RunConfig(Path inputPath, Path outputDir, double admissionThreshold, int clusters, long seed) {
    private static final Path DEFAULT_INPUT = Path.of("data", "raw", "admission_profiles.csv");
    private static final Path DEFAULT_OUTPUT = Path.of("out");
    private static final double DEFAULT_THRESHOLD = 0.60;
    private static final int DEFAULT_CLUSTERS = 4;
    private static final long DEFAULT_SEED = 42L;

    public RunConfig {
        if (admissionThreshold <= 0.0 || admissionThreshold >= 1.0) {
            throw new IllegalArgumentException("Admission threshold must be between 0 and 1.");
        }
        if (clusters < 2 || clusters > 12) {
            throw new IllegalArgumentException("Cluster count must be between 2 and 12.");
        }
    }

    public static RunConfig fromArgs(String[] args) {
        Path input = DEFAULT_INPUT;
        Path output = DEFAULT_OUTPUT;
        double threshold = DEFAULT_THRESHOLD;
        int clusters = DEFAULT_CLUSTERS;
        long seed = DEFAULT_SEED;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i].toLowerCase(Locale.ROOT);
            switch (arg) {
                case "--input" -> input = Path.of(nextValue(args, ++i, "--input"));
                case "--output" -> output = Path.of(nextValue(args, ++i, "--output"));
                case "--threshold" -> threshold = Double.parseDouble(nextValue(args, ++i, "--threshold"));
                case "--clusters" -> clusters = Integer.parseInt(nextValue(args, ++i, "--clusters"));
                case "--seed" -> seed = Long.parseLong(nextValue(args, ++i, "--seed"));
                case "--help", "-h" -> {
                    printHelp();
                    System.exit(0);
                }
                default -> throw new IllegalArgumentException("Unknown argument: " + args[i]);
            }
        }

        return new RunConfig(input, output, threshold, clusters, seed);
    }

    private static String nextValue(String[] args, int index, String flag) {
        if (index >= args.length) {
            throw new IllegalArgumentException("Missing value for " + flag);
        }
        return args[index];
    }

    private static void printHelp() {
        System.out.println("""
                EduPath Admission Analytics

                Usage:
                  java -cp build/classes com.edupath.analytics.Application [options]

                Options:
                  --input <path>       CSV file to analyze. Default: data/raw/admission_profiles.csv
                  --output <path>      Output directory. Default: out
                  --threshold <value>  Admission probability threshold. Default: 0.60
                  --clusters <k>       K-Means cluster count. Default: 4
                  --seed <number>      Random seed. Default: 42
                  --help               Show this message
                """);
    }
}
