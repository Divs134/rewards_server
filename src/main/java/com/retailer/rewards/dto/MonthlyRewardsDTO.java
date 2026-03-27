package com.retailer.rewards.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/** DTO for a customer's reward points with monthly breakdown and total. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyRewardsDTO {
    private Long customerId;
    private String customerName;
    private List<MonthlyPoints> monthlyRewards;
    private Long totalRewardPoints;

    /** Simple breakdown entry: year, month, and reward points (no customer info duplication). */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlyPoints {
        private Integer year;
        private Integer month;
        private Long rewardPoints;
    }
}
