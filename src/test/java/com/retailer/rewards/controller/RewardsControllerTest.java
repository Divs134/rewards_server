package com.retailer.rewards.controller;

import com.retailer.rewards.dto.AllCustomersRewardsDTO;
import com.retailer.rewards.dto.MonthlyRewardsDTO;
import com.retailer.rewards.dto.MonthlyRewardsDTO.MonthlyPoints;
import com.retailer.rewards.exception.InvalidParameterException;
import com.retailer.rewards.service.RewardsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/** Unit tests for RewardsController. */
@ExtendWith(MockitoExtension.class)
@DisplayName("RewardsController Unit Tests")
class RewardsControllerTest {

    @Mock
    private RewardsService rewardsService;

    @InjectMocks
    private RewardsController rewardsController;

    @Test
    @DisplayName("getAllRewards returns OK with all customer rewards")
    void shouldReturnAllRewards() {
        MonthlyRewardsDTO customer = new MonthlyRewardsDTO(1L, "Alice",
                List.of(new MonthlyPoints(2026, 1, 0L), new MonthlyPoints(2026, 2, 0L),
                        new MonthlyPoints(2026, 3, 90L)), 90L);
        AllCustomersRewardsDTO dto = new AllCustomersRewardsDTO(List.of(customer), 90L);
        when(rewardsService.getThreeMonthRewards()).thenReturn(dto);

        ResponseEntity<AllCustomersRewardsDTO> response = rewardsController.getAllRewards();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCustomers()).hasSize(1);
        assertThat(response.getBody().getGrandTotalRewardPoints()).isEqualTo(90L);
    }

    @Test
    @DisplayName("getCustomerRewards returns OK with specific customer rewards")
    void shouldReturnCustomerRewards() {
        MonthlyRewardsDTO dto = new MonthlyRewardsDTO(1L, "Alice",
                List.of(new MonthlyPoints(2026, 1, 0L), new MonthlyPoints(2026, 2, 25L),
                        new MonthlyPoints(2026, 3, 90L)), 115L);
        when(rewardsService.getCustomerThreeMonthRewards(1L)).thenReturn(dto);

        ResponseEntity<MonthlyRewardsDTO> response = rewardsController.getCustomerRewards(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCustomerId()).isEqualTo(1L);
        assertThat(response.getBody().getTotalRewardPoints()).isEqualTo(115L);
    }

    @Test
    @DisplayName("getCustomerRewards propagates exception for invalid customer")
    void shouldPropagateExceptionForInvalidCustomer() {
        when(rewardsService.getCustomerThreeMonthRewards(999L))
                .thenThrow(new InvalidParameterException("Customer not found: 999"));

        assertThatThrownBy(() -> rewardsController.getCustomerRewards(999L))
                .isInstanceOf(InvalidParameterException.class)
                .hasMessageContaining("Customer not found");
    }
}
