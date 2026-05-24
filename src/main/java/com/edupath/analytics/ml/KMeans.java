package com.edupath.analytics.ml;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public final class KMeans {
    public KMeansResult fit(double[][] data, int k, int maxIterations, long seed) {
        if (k > data.length) {
            throw new IllegalArgumentException("Cluster count cannot exceed row count.");
        }

        Random random = new Random(seed);
        double[][] centroids = initializeCentroids(data, k, random);
        int[] labels = new int[data.length];
        Arrays.fill(labels, -1);

        for (int iteration = 0; iteration < maxIterations; iteration++) {
            boolean changed = assignLabels(data, centroids, labels);
            double shift = updateCentroids(data, centroids, labels, random);
            if (!changed || shift < 1e-6) {
                break;
            }
        }

        return new KMeansResult(labels, centroids, inertia(data, centroids, labels));
    }

    private double[][] initializeCentroids(double[][] data, int k, Random random) {
        double[][] centroids = new double[k][data[0].length];
        Set<Integer> selected = new HashSet<>();

        for (int cluster = 0; cluster < k; cluster++) {
            int index;
            do {
                index = random.nextInt(data.length);
            } while (!selected.add(index));
            centroids[cluster] = data[index].clone();
        }

        return centroids;
    }

    private boolean assignLabels(double[][] data, double[][] centroids, int[] labels) {
        boolean changed = false;
        for (int row = 0; row < data.length; row++) {
            int bestCluster = nearestCentroid(data[row], centroids);
            if (labels[row] != bestCluster) {
                labels[row] = bestCluster;
                changed = true;
            }
        }
        return changed;
    }

    private double updateCentroids(double[][] data, double[][] centroids, int[] labels, Random random) {
        int k = centroids.length;
        int columns = centroids[0].length;
        double[][] updated = new double[k][columns];
        int[] counts = new int[k];

        for (int row = 0; row < data.length; row++) {
            int cluster = labels[row];
            counts[cluster]++;
            for (int col = 0; col < columns; col++) {
                updated[cluster][col] += data[row][col];
            }
        }

        for (int cluster = 0; cluster < k; cluster++) {
            if (counts[cluster] == 0) {
                updated[cluster] = data[random.nextInt(data.length)].clone();
            } else {
                for (int col = 0; col < columns; col++) {
                    updated[cluster][col] /= counts[cluster];
                }
            }
        }

        double shift = 0.0;
        for (int cluster = 0; cluster < k; cluster++) {
            shift += squaredDistance(centroids[cluster], updated[cluster]);
            centroids[cluster] = updated[cluster];
        }
        return shift;
    }

    private int nearestCentroid(double[] row, double[][] centroids) {
        int bestCluster = 0;
        double bestDistance = Double.POSITIVE_INFINITY;
        for (int cluster = 0; cluster < centroids.length; cluster++) {
            double distance = squaredDistance(row, centroids[cluster]);
            if (distance < bestDistance) {
                bestDistance = distance;
                bestCluster = cluster;
            }
        }
        return bestCluster;
    }

    private double inertia(double[][] data, double[][] centroids, int[] labels) {
        double total = 0.0;
        for (int row = 0; row < data.length; row++) {
            total += squaredDistance(data[row], centroids[labels[row]]);
        }
        return total;
    }

    private static double squaredDistance(double[] left, double[] right) {
        double total = 0.0;
        for (int i = 0; i < left.length; i++) {
            double delta = left[i] - right[i];
            total += delta * delta;
        }
        return total;
    }
}
