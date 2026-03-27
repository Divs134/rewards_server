package com.retailer.rewards.service;

import com.retailer.rewards.dto.AllCustomersRewardsDTO;
import com.retailer.rewards.dto.MonthlyRewardsDTO;
import com.retailer.rewards.dto.MonthlyRewardsDTO.MonthlyPoints;
import com.retailer.rewards.exception.InvalidParameterException;
import com.retailer.rewards.model.Transaction;
import com.retailer.rewards.repository.TransactionRepository;
import com.retailer.rewards.util.RewardsCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Implementation of RewardsService with reward calculation business logic. */
@Service
@RequiredArgsConstructor
public class RewardsServiceImpl implements RewardsService {

    private final TransactionRepository transactionRepository;

    @Override
    public AllCustomersRewardsDTO getThreeMonthRewards() {
        YearMonth endMonth = YearMonth.now();
        YearMonth startMonth = endMonth.minusMonths(2);

        List<MonthlyRewardsDTO> customers = transactionRepository.findDistinctCustomerIds().stream()
                .map(id -> buildRewardsForRange(id, getCustomerName(id), startMonth, endMonth))
                .collect(Collectors.toList());

        long grandTotal = customers.stream()
                .mapToLong(MonthlyRewardsDTO::getTotalRewardPoints)
                .sum();

        return new AllCustomersRewardsDTO(customers, grandTotal);
    }

    @Override
    public MonthlyRewardsDTO getCustomerThreeMonthRewards(Long customerId) {
        String customerName = getCustomerName(customerId);
        if (customerName == null) {
            throw new InvalidParameterException("Customer not found: " + customerId);
        }
        YearMonth endMonth = YearMonth.now();
        YearMonth startMonth = endMonth.minusMonths(2);
        return buildRewardsForRange(customerId, customerName, startMonth, endMonth);
    }

    /** Gets the customer name from the first transaction, or null if no transactions exist. */
    private String getCustomerName(Long customerId) {
        List<String> names = transactionRepository.findCustomerNamesByCustomerId(customerId);
        return names.isEmpty() ? null : names.get(0);
    }

    /** Builds a MonthlyRewardsDTO for a customer over a range of months. */
    private MonthlyRewardsDTO buildRewardsForRange(Long customerId, String customerName,
                                                    YearMonth startMonth, YearMonth endMonth) {
        List<MonthlyPoints> monthlyRewards = new ArrayList<>();
        YearMonth current = startMonth;
        while (!current.isAfter(endMonth)) {
            monthlyRewards.add(calculateMonthlyPoints(
                    customerId, current.getYear(), current.getMonthValue()));
            current = current.plusMonths(1);
        }
        long total = monthlyRewards.stream().mapToLong(MonthlyPoints::getRewardPoints).sum();
        return new MonthlyRewardsDTO(customerId, customerName, monthlyRewards, total);
    }

    /** Calculate reward points for a customer in a specific month. */
    private MonthlyPoints calculateMonthlyPoints(Long customerId, Integer year, Integer month) {
        LocalDateTime start = LocalDateTime.of(year, month, 1, 0, 0, 0);
        LocalDateTime end = start.plusMonths(1).minusSeconds(1);
        List<Transaction> transactions = transactionRepository
                .findTransactionsByCustomerAndDateRange(customerId, start, end);

        long points = transactions.stream()
                .mapToLong(t -> RewardsCalculator.calculatePoints(t.getAmount()))
                .sum();

        return new MonthlyPoints(year, month, points);
    }
}
