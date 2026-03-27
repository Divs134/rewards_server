package com.retailer.rewards.repository;

import com.retailer.rewards.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

/** JPA repository for Transaction entity operations. */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /** Find transactions for a customer within a date range. */
    @Query("SELECT t FROM Transaction t WHERE t.customerId = :customerId "
            + "AND t.transactionDate BETWEEN :startDate AND :endDate")
    List<Transaction> findTransactionsByCustomerAndDateRange(
            @Param("customerId") Long customerId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /** Get all distinct customer IDs. */
    @Query("SELECT DISTINCT t.customerId FROM Transaction t ORDER BY t.customerId")
    List<Long> findDistinctCustomerIds();

    /** Get the customer name for a given customer ID (from first matching transaction). */
    @Query("SELECT t.customerName FROM Transaction t WHERE t.customerId = :customerId ORDER BY t.transactionId")
    List<String> findCustomerNamesByCustomerId(@Param("customerId") Long customerId);
}
