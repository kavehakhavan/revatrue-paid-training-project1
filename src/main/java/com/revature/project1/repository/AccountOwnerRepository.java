
package com.revature.project1.repository;

import com.revature.project1.repository.entity.AccountOwner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

public interface AccountOwnerRepository extends JpaRepository<AccountOwner, Long> {
    @Query(
            value = "SELECT * from account_owners WHERE user_id = :id",
            nativeQuery = true
            )
    List<AccountOwner> findByUserid(@Param("id") Long id);

    @Query(
            value = "SELECT * from account_owners WHERE account_id = :accountId AND user_id = :userId",
            nativeQuery = true
    )
    Optional<AccountOwner> findByAccountidAndUserid(@Param("accountId") Long accountId, @Param("userId") Long userId);
}
