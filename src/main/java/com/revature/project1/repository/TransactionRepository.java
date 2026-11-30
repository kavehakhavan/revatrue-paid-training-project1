
package com.revature.project1.repository;

import com.revature.project1.repository.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    // Derived Query Methods

    List<Transaction> findByTransactionType(String transactionType);

    // JPQL Queries

    @Query("""
        SELECT t FROM Transaction t
        JOIN FETCH t.account
        JOIN FETCH t.user
        WHERE t.transactionId = :transactionId
    """)
    Optional<Transaction> findByIdWithDetails(
            @Param("transactionId") Long transactionId);

    @Query("""
        SELECT t FROM Transaction t
        JOIN FETCH t.account
        JOIN FETCH t.user
        ORDER BY t.transactionTimestamp DESC
    """)
    List<Transaction> findAllWithDetails();

    @Query("""
        SELECT t FROM Transaction t
        JOIN FETCH t.account
        JOIN FETCH t.user
        WHERE t.account.accountNumber = :accountNumber
        ORDER BY t.transactionTimestamp DESC
    """)
    List<Transaction> findByAccountNumberWithDetails(
            @Param("accountNumber") String accountNumber);

    @Query("""
        SELECT t FROM Transaction t
        JOIN FETCH t.account
        JOIN FETCH t.user
        WHERE t.user.userId = :userId
        ORDER BY t.transactionTimestamp DESC
    """)
    List<Transaction> findByUserIdWithDetails(
            @Param("userId") Long userId);

}
