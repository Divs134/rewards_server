package com.retailer.rewards;

import com.retailer.rewards.dto.AllCustomersRewardsDTO;
import com.retailer.rewards.dto.MonthlyRewardsDTO;
import com.retailer.rewards.exception.InvalidParameterException;
import com.retailer.rewards.model.Transaction;
import com.retailer.rewards.repository.TransactionRepository;
import com.retailer.rewards.service.RewardsService;
import com.retailer.rewards.service.RewardsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Integration tests for RewardsService with real H2 database. */
@DataJpaTest
@Import(RewardsServiceImpl.class)
@DisplayName("Rewards Integration Tests")
class RewardsIntegrationTest {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private RewardsService rewardsService;

    @BeforeEach
    void setUp() {
        transactionRepository.deleteAll();

        YearMonth now = YearMonth.now();
        YearMonth oneMonthAgo = now.minusMonths(1);
        YearMonth twoMonthsAgo = now.minusMonths(2);

        // Alice (customer 1): 3 transactions across the last 3 months
        transactionRepository.save(new Transaction(1L, "Alice", new BigDecimal("120"),
                twoMonthsAgo.atDay(5).atTime(10, 0)));
        transactionRepository.save(new Transaction(1L, "Alice", new BigDecimal("75"),
                oneMonthAgo.atDay(15).atTime(14, 0)));
        transactionRepository.save(new Transaction(1L, "Alice", new BigDecimal("200"),
                now.atDay(10).atTime(16, 0)));

        // Bob (customer 2): 2 transactions in the oldest month
        transactionRepository.save(new Transaction(2L, "Bob", new BigDecimal("300"),
                twoMonthsAgo.atDay(3).atTime(9, 0)));
        transactionRepository.save(new Transaction(2L, "Bob", new BigDecimal("45"),
                twoMonthsAgo.atDay(18).atTime(13, 0)));

        // Carol (customer 3): 1 transaction below threshold
        transactionRepository.save(new Transaction(3L, "Carol", new BigDecimal("30"),
                now.atDay(10).atTime(11, 0)));
    }

    @Test
    @DisplayName("getThreeMonthRewards returns 3 customers with correct totals")
    void shouldReturnThreeMonthRewards() {
        AllCustomersRewardsDTO result = rewardsService.getThreeMonthRewards();

        assertThat(result.getCustomers()).hasSize(3);

        // Alice: month-2($120=90) + month-1($75=25) + current($200=250) = 365
        MonthlyRewardsDTO alice = result.getCustomers().stream()
                .filter(c -> c.getCustomerId().equals(1L)).findFirst().orElseThrow();
        assertThat(alice.getCustomerName()).isEqualTo("Alice");
        assertThat(alice.getMonthlyRewards()).hasSize(3);
        assertThat(alice.getTotalRewardPoints()).isEqualTo(365L);

        // Bob: month-2($300=450, $45=0) = 450
        MonthlyRewardsDTO bob = result.getCustomers().stream()
                .filter(c -> c.getCustomerId().equals(2L)).findFirst().orElseThrow();
        assertThat(bob.getTotalRewardPoints()).isEqualTo(450L);

        // Carol: current($30=0) = 0
        MonthlyRewardsDTO carol = result.getCustomers().stream()
                .filter(c -> c.getCustomerId().equals(3L)).findFirst().orElseThrow();
        assertThat(carol.getTotalRewardPoints()).isEqualTo(0L);

        // Grand total: 365 + 450 + 0 = 815
        assertThat(result.getGrandTotalRewardPoints()).isEqualTo(815L);
    }

    @Test
    @DisplayName("getCustomerThreeMonthRewards returns specific customer rewards")
    void shouldReturnCustomerThreeMonthRewards() {
        MonthlyRewardsDTO result = rewardsService.getCustomerThreeMonthRewards(1L);

        assertThat(result.getCustomerId()).isEqualTo(1L);
        assertThat(result.getCustomerName()).isEqualTo("Alice");
        assertThat(result.getMonthlyRewards()).hasSize(3);
        assertThat(result.getTotalRewardPoints()).isEqualTo(365L);
    }

    @Test
    @DisplayName("Non-existent customer throws InvalidParameterException")
    void shouldThrowForNonExistentCustomer() {
        assertThatThrownBy(() -> rewardsService.getCustomerThreeMonthRewards(999L))
                .isInstanceOf(InvalidParameterException.class)
                .hasMessageContaining("Customer not found");
    }

    @Test
    @DisplayName("Empty database returns empty list with 0 grand total")
    void shouldHandleEmptyDatabase() {
        transactionRepository.deleteAll();

        AllCustomersRewardsDTO result = rewardsService.getThreeMonthRewards();

        assertThat(result.getCustomers()).isEmpty();
        assertThat(result.getGrandTotalRewardPoints()).isEqualTo(0L);
    }
}
