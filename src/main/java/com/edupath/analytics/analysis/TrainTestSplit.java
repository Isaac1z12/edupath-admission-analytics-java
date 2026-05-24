package com.edupath.analytics.analysis;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public record TrainTestSplit(int[] trainIndices, int[] testIndices) {
    public static TrainTestSplit stratified(double[] labels, double testRatio, long seed) {
        List<Integer> positives = new ArrayList<>();
        List<Integer> negatives = new ArrayList<>();

        for (int i = 0; i < labels.length; i++) {
            if (labels[i] >= 0.5) {
                positives.add(i);
            } else {
                negatives.add(i);
            }
        }

        Random random = new Random(seed);
        Collections.shuffle(positives, random);
        Collections.shuffle(negatives, random);

        List<Integer> test = new ArrayList<>();
        List<Integer> train = new ArrayList<>();
        splitClass(positives, testRatio, train, test);
        splitClass(negatives, testRatio, train, test);

        Collections.shuffle(train, random);
        Collections.shuffle(test, random);
        return new TrainTestSplit(toArray(train), toArray(test));
    }

    public double[][] matrix(double[][] source, boolean train) {
        int[] indices = train ? trainIndices : testIndices;
        double[][] selected = new double[indices.length][source[0].length];
        for (int i = 0; i < indices.length; i++) {
            selected[i] = source[indices[i]].clone();
        }
        return selected;
    }

    public double[] vector(double[] source, boolean train) {
        int[] indices = train ? trainIndices : testIndices;
        double[] selected = new double[indices.length];
        for (int i = 0; i < indices.length; i++) {
            selected[i] = source[indices[i]];
        }
        return selected;
    }

    private static void splitClass(List<Integer> source, double testRatio, List<Integer> train, List<Integer> test) {
        int testSize = Math.max(1, (int) Math.round(source.size() * testRatio));
        for (int i = 0; i < source.size(); i++) {
            if (i < testSize) {
                test.add(source.get(i));
            } else {
                train.add(source.get(i));
            }
        }
    }

    private static int[] toArray(List<Integer> values) {
        int[] array = new int[values.size()];
        for (int i = 0; i < values.size(); i++) {
            array[i] = values.get(i);
        }
        return array;
    }
}
