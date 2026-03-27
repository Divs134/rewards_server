package com.retailer.rewards.controller;

import com.retailer.rewards.dto.AllCustomersRewardsDTO;
import com.retailer.rewards.dto.MonthlyRewardsDTO;
import com.retailer.rewards.service.RewardsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST controller for reward points calculation endpoints. */
@RestController
@RequestMapping("/api/rewards")
@RequiredArgsConstructor
public class RewardsController {

    private final RewardsService rewardsService;

    /** Get three-month rewards for all customers based on current system date. */
    @GetMapping("/all-rewards")
    public ResponseEntity<AllCustomersRewardsDTO> getAllRewards() {
        return ResponseEntity.ok(rewardsService.getThreeMonthRewards());
    }

    /** Get three-month rewards for a specific customer based on current system date. */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<MonthlyRewardsDTO> getCustomerRewards(@PathVariable Long customerId) {
        return ResponseEntity.ok(rewardsService.getCustomerThreeMonthRewards(customerId));
    }
}
