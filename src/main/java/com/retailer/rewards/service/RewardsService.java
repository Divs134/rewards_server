package com.retailer.rewards.service;

import com.retailer.rewards.dto.AllCustomersRewardsDTO;
import com.retailer.rewards.dto.MonthlyRewardsDTO;

/** Service interface for reward points calculation operations. */
public interface RewardsService {

    /** Calculate rewards for all customers for the last three months from current date. */
    AllCustomersRewardsDTO getThreeMonthRewards();

    /** Calculate rewards for a specific customer for the last three months from current date. */
    MonthlyRewardsDTO getCustomerThreeMonthRewards(Long customerId);
}
