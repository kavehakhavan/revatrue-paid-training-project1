
package com.revature.project1.repository;

import com.revature.project1.repository.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Derived Query Methods

    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    List<User> findByRole(String role);

    // JPQL Queries

    @Query("""
        SELECT DISTINCT u FROM User u
        LEFT JOIN FETCH u.accountOwners ao
        LEFT JOIN FETCH ao.account
        WHERE u.userId = :userId
    """)
    Optional<User> findByIdWithAccounts(
            @Param("userId") Long userId);

    @Query("""
        SELECT DISTINCT u FROM User u
        LEFT JOIN FETCH u.transactions
        WHERE u.userId = :userId
    """)
    Optional<User> findByIdWithTransactions(
            @Param("userId") Long userId);

}
