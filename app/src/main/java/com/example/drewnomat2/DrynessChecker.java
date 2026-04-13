package com.example.drewnomat2;

import java.util.List;

public class DrynessChecker {

    public static boolean isDry(List<MeasurementEntity> list) {
        if (list == null || list.size() < 2) return false;

        MeasurementEntity m1 = list.get(list.size() - 1);
        MeasurementEntity m2 = list.get(list.size() - 2);

        long diffDays = (m1.date - m2.date) / (1000 * 60 * 60 * 24);
        if (diffDays < 14) return false;

        int diff = Math.abs(m1.weight - m2.weight);

        return diff <= 20;
    }
}
