package com.auction.util;

public final class BidIncrementUtil {

    private static final double THRESHOLD_1 = 50.0;
    private static final double THRESHOLD_2 = 100.0;
    private static final double THRESHOLD_3 = 500.0;
    private static final double THRESHOLD_4 = 1_000.0;
    private static final double THRESHOLD_5 = 5_000.0;
    private static final double THRESHOLD_6 = 10_000.0;
    private static final double THRESHOLD_7 = 50_000.0;
    private static final double THRESHOLD_8 = 100_000.0;
    private static final double THRESHOLD_9 = 1_000_000.0;

    private static final double INCREMENT_1 = 2.0;
    private static final double INCREMENT_2 = 5.0;
    private static final double INCREMENT_3 = 10.0;
    private static final double INCREMENT_4 = 25.0;
    private static final double INCREMENT_5 = 50.0;
    private static final double INCREMENT_6 = 100.0;
    private static final double INCREMENT_7 = 500.0;
    private static final double INCREMENT_8 = 1_000.0;
    private static final double INCREMENT_9 = 5_000.0;
    private static final double INCREMENT_MAX = 10_000.0;

    private BidIncrementUtil() {
    }

    public static double calculateIncrement(double currentPrice) {
        if (currentPrice < THRESHOLD_1) {
            return INCREMENT_1;
        } else if (currentPrice < THRESHOLD_2) {
            return INCREMENT_2;
        } else if (currentPrice < THRESHOLD_3) {
            return INCREMENT_3;
        } else if (currentPrice < THRESHOLD_4) {
            return INCREMENT_4;
        } else if (currentPrice < THRESHOLD_5) {
            return INCREMENT_5;
        } else if (currentPrice < THRESHOLD_6) {
            return INCREMENT_6;
        } else if (currentPrice < THRESHOLD_7) {
            return INCREMENT_7;
        } else if (currentPrice < THRESHOLD_8) {
            return INCREMENT_8;
        } else if (currentPrice < THRESHOLD_9) {
            return INCREMENT_9;
        } else {
            return INCREMENT_MAX;
        }
    }
}
