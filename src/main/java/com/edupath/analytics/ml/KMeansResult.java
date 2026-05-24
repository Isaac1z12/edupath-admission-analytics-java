package com.edupath.analytics.ml;

public record KMeansResult(int[] labels, double[][] centroids, double inertia) {
}
