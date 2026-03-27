package com.retailer.rewards.util;

import java.math.BigDecimal;

/**
 * Utility class for calculating reward points.
 * Rules: 2 points per dollar over $100, 1 point per dollar between $50-$100, 0 below $50.
 */
public class RewardsCalculator {

    private static final BigDecimal LOWER_THRESHOLD = new BigDecimal("50");
    private static final BigDecimal UPPER_THRESHOLD = new BigDecimal("100");
    private static final long LOWER_TIER_POINTS = 1L;
    private static final long UPPER_TIER_POINTS = 2L;

    private RewardsCalculator() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /** Calculates reward points for a given transaction amount. */
    public static long calculatePoints(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("amount cannot be null");
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("amount cannot be negative");
        }

        if (amount.compareTo(UPPER_THRESHOLD) > 0) {
            long overHundred = amount.subtract(UPPER_THRESHOLD).longValue() * UPPER_TIER_POINTS;
            long fiftyToHundred = UPPER_THRESHOLD.subtract(LOWER_THRESHOLD).longValue() * LOWER_TIER_POINTS;
            return overHundred + fiftyToHundred;
        } else if (amount.compareTo(LOWER_THRESHOLD) >= 0) {
            return amount.subtract(LOWER_THRESHOLD).longValue() * LOWER_TIER_POINTS;
        }
        return 0L;
    }
}
