package com.retailer.rewards.service;

import com.retailer.rewards.dto.AllCustomersRewardsDTO;
import com.retailer.rewards.dto.MonthlyRewardsDTO;
import com.retailer.rewards.exception.InvalidParameterException;
import com.retailer.rewards.model.Transaction;
import com.retailer.rewards.repository.TransactionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/** Unit tests for RewardsServiceImpl with mocked repository. */
@ExtendWith(MockitoExtension.class)
@DisplayName("RewardsService Unit Tests")
class RewardsServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private RewardsServiceImpl rewardsService;

    @Test
    @DisplayName("getThreeMonthRewards returns 3 monthly entries for each customer")
    void shouldReturnThreeMonthRewardsForAllCustomers() {
        Transaction aliceTxn = new Transaction(1L, "Alice", new BigDecimal("120"),
                LocalDateTime.now().withDayOfMonth(5));
        Transaction bobTxn = new Transaction(2L, "Bob", new BigDecimal("200"),
                LocalDateTime.now().withDayOfMonth(10));

        when(transactionRepository.findDistinctCustomerIds()).thenReturn(List.of(1L, 2L));
        when(transactionRepository.findCustomerNamesByCustomerId(1L)).thenReturn(List.of("Alice"));
        when(transactionRepository.findCustomerNamesByCustomerId(2L)).thenReturn(List.of("Bob"));
        when(transactionRepository.findTransactionsByCustomerAndDateRange(eq(1L), any(), any()))
                .thenReturn(new ArrayList<>());
        when(transactionRepository.findTransactionsByCustomerAndDateRange(eq(2L), any(), any()))
                .thenReturn(new ArrayList<>());

        YearMonth now = YearMonth.now();
        LocalDateTime currentMonthStart = now.atDay(1).atStartOfDay();
        when(transactionRepository.findTransactionsByCustomerAndDateRange(
                eq(1L), eq(currentMonthStart), any())).thenReturn(List.of(aliceTxn));
        when(transactionRepository.findTransactionsByCustomerAndDateRange(
                eq(2L), eq(currentMonthStart), any())).thenReturn(List.of(bobTxn));

        AllCustomersRewardsDTO result = rewardsService.getThreeMonthRewards();

        assertThat(result.getCustomers()).hasSize(2);
        for (MonthlyRewardsDTO c : result.getCustomers()) {
            assertThat(c.getMonthlyRewards()).hasSize(3);
        }
        assertThat(result.getCustomers().get(0).getTotalRewardPoints()).isEqualTo(90L);
        assertThat(result.getCustomers().get(1).getTotalRewardPoints()).isEqualTo(250L);
        assertThat(result.getGrandTotalRewardPoints()).isEqualTo(340L);
    }

    @Test
    @DisplayName("getThreeMonthRewards returns empty list when no customers exist")
    void shouldReturnEmptyWhenNoCustomers() {
        when(transactionRepository.findDistinctCustomerIds()).thenReturn(new ArrayList<>());

        AllCustomersRewardsDTO result = rewardsService.getThreeMonthRewards();

        assertThat(result.getCustomers()).isEmpty();
        assertThat(result.getGrandTotalRewardPoints()).isEqualTo(0L);
    }

    @Test
    @DisplayName("getCustomerThreeMonthRewards returns rewards for a specific customer")
    void shouldReturnCustomerThreeMonthRewards() {
        when(transactionRepository.findCustomerNamesByCustomerId(1L)).thenReturn(List.of("Alice"));
        when(transactionRepository.findTransactionsByCustomerAndDateRange(eq(1L), any(), any()))
                .thenReturn(new ArrayList<>());

        MonthlyRewardsDTO result = rewardsService.getCustomerThreeMonthRewards(1L);

        assertThat(result.getCustomerId()).isEqualTo(1L);
        assertThat(result.getCustomerName()).isEqualTo("Alice");
        assertThat(result.getMonthlyRewards()).hasSize(3);
    }

    @Test
    @DisplayName("Non-existent customer throws InvalidParameterException")
    void shouldThrowForNonExistentCustomer() {
        when(transactionRepository.findCustomerNamesByCustomerId(999L)).thenReturn(new ArrayList<>());

        assertThatThrownBy(() -> rewardsService.getCustomerThreeMonthRewards(999L))
                .isInstanceOf(InvalidParameterException.class)
                .hasMessageContaining("Customer not found");
    }
}
