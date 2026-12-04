package com.revature.project1;

import com.revature.project1.controller.dto.AccountOwnerResponseDTO;
import com.revature.project1.repository.AccountOwnerRepository;
import com.revature.project1.repository.AccountRepository;
import com.revature.project1.repository.UserRepository;
import com.revature.project1.repository.entity.AccountOwner;
import com.revature.project1.repository.entity.Account;
import com.revature.project1.repository.entity.User;
import com.revature.project1.service.AccountOwnerService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountOwnerServiceTest {

    @Mock
    private AccountOwnerRepository accOwnerRepo;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AccountOwnerService accountOwnerService;

    // ==============================
    // CREATE ACCOUNT OWNER TESTS
    // ==============================

    @Test
    @DisplayName("Successfully create an account owner")
    void createAccountOwner_Success() {

        // Arrange
        Account account = createAccount(1L);
        User user = createUser(1L);

        when(accountRepository.getReferenceById(1L))
                .thenReturn(account);

        when(userRepository.getReferenceById(1L))
                .thenReturn(user);

        when(accOwnerRepo.save(any(AccountOwner.class)))
                .thenAnswer(invocation -> {
                    AccountOwner entity = invocation.getArgument(0);
                    entity.setOwnerRecordId(1L);
                    return entity;
                });

        // Act
        AccountOwnerResponseDTO response =
                accountOwnerService.createAccountOwner(1L, 1L);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getOwnerRecordId());
        assertEquals(1L, response.getAccountId());
        assertEquals(1L, response.getUserId());

        verify(accountRepository).getReferenceById(1L);
        verify(userRepository).getReferenceById(1L);
        verify(accOwnerRepo).save(any(AccountOwner.class));
    }

    @Test
    @DisplayName("Successfully add a second owner to an existing account")
    void createAccountOwner_JointAccountSuccess() {

        // Arrange
        Account account = createAccount(6L);
        User secondOwner = createUser(2L);

        when(accountRepository.getReferenceById(6L))
                .thenReturn(account);

        when(userRepository.getReferenceById(2L))
                .thenReturn(secondOwner);

        when(accOwnerRepo.save(any(AccountOwner.class)))
                .thenAnswer(invocation -> {
                    AccountOwner entity = invocation.getArgument(0);
                    entity.setOwnerRecordId(10L);
                    return entity;
                });

        // Act
        AccountOwnerResponseDTO response =
                accountOwnerService.createAccountOwner(6L, 2L);

        // Assert
        assertNotNull(response);
        assertEquals(10L, response.getOwnerRecordId());
        assertEquals(6L, response.getAccountId());
        assertEquals(2L, response.getUserId());

        verify(accountRepository).getReferenceById(6L);
        verify(userRepository).getReferenceById(2L);
        verify(accOwnerRepo).save(any(AccountOwner.class));

        // Verify that no new bank account was created
        verify(accountRepository, never()).save(any(Account.class));
    }

    // ==============================
    // VIEW CUSTOMER ACCOUNTS
    // ==============================

    @Test
    @DisplayName("Successfully retrieve accounts belonging to a customer")
    void getAllAccountsFor_Success() {

        // Arrange
        AccountOwner owner =
                createAccountOwner(1L, 1L, 1L);

        when(accOwnerRepo.findByUserid(1L))
                .thenReturn(List.of(owner));

        // Act
        List<AccountOwnerResponseDTO> response =
                accountOwnerService.getAllAccountsFor(1L);

        // Assert
        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(1L, response.get(0).getAccountId());
        assertEquals(1L, response.get(0).getUserId());

        verify(accOwnerRepo).findByUserid(1L);
    }

    @Test
    @DisplayName("Successfully retrieve multiple accounts for a customer")
    void getAllAccountsFor_MultipleAccounts() {

        // Arrange
        AccountOwner owner1 =
                createAccountOwner(1L, 1L, 1L);

        AccountOwner owner2 =
                createAccountOwner(2L, 2L, 1L);

        when(accOwnerRepo.findByUserid(1L))
                .thenReturn(List.of(owner1, owner2));

        // Act
        List<AccountOwnerResponseDTO> response =
                accountOwnerService.getAllAccountsFor(1L);

        // Assert
        assertNotNull(response);
        assertEquals(2, response.size());
        assertEquals(1L, response.get(0).getAccountId());
        assertEquals(2L, response.get(1).getAccountId());

        verify(accOwnerRepo).findByUserid(1L);
    }

    @Test
    @DisplayName("Return empty list when customer owns no accounts")
    void getAllAccountsFor_EmptyList() {

        // Arrange
        when(accOwnerRepo.findByUserid(99L))
                .thenReturn(List.of());

        // Act
        List<AccountOwnerResponseDTO> response =
                accountOwnerService.getAllAccountsFor(99L);

        // Assert
        assertNotNull(response);
        assertTrue(response.isEmpty());

        verify(accOwnerRepo).findByUserid(99L);
    }

    // ==============================
    // VALIDATE ACCOUNT OWNERSHIP
    // ==============================

    @Test
    @DisplayName("Successfully verify that a user owns an account")
    void getAccountOwnerByAccountAndUser_Success() {

        // Arrange
        AccountOwner owner =
                createAccountOwner(1L, 1L, 1L);

        when(accOwnerRepo.findByAccountidAndUserid(1L, 1L))
                .thenReturn(Optional.of(owner));

        // Act
        AccountOwnerResponseDTO response =
                accountOwnerService.getAccountOwnerByAccountAndUser(
                        1L, 1L
                );

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getOwnerRecordId());
        assertEquals(1L, response.getAccountId());
        assertEquals(1L, response.getUserId());

        verify(accOwnerRepo)
                .findByAccountidAndUserid(1L, 1L);
    }

    @Test
    @DisplayName("Fail ownership verification when user does not own account")
    void getAccountOwnerByAccountAndUser_AccessDenied() {

        // Arrange
        when(accOwnerRepo.findByAccountidAndUserid(1L, 99L))
                .thenReturn(Optional.empty());

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> accountOwnerService
                        .getAccountOwnerByAccountAndUser(1L, 99L)
        );

        // Assert
        assertEquals(
                "User: 99 does not have access to account: 1",
                exception.getMessage()
        );

        verify(accOwnerRepo)
                .findByAccountidAndUserid(1L, 99L);
    }

    // ==============================
    // HELPER METHODS
    // ==============================

    private Account createAccount(Long accountId) {

        Account account = new Account();

        account.setAccountId(accountId);
        account.setBalance(new BigDecimal("500.00"));
        account.setStatus("ACTIVE");

        return account;
    }

    private User createUser(Long userId) {

        User user = new User();

        user.setUserId(userId);
        user.setRole("CUSTOMER");

        return user;
    }

    private AccountOwner createAccountOwner(
            Long ownerRecordId,
            Long accountId,
            Long userId) {

        AccountOwner owner = new AccountOwner();

        owner.setOwnerRecordId(ownerRecordId);
        owner.setAccount(createAccount(accountId));
        owner.setUser(createUser(userId));

        return owner;
    }
}