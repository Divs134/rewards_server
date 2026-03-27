package com.retailer.rewards.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/** DTO containing rewards summary for all customers. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AllCustomersRewardsDTO {
    private List<MonthlyRewardsDTO> customers;
    private Long grandTotalRewardPoints;
}
