package com.revature.project1;

import com.revature.project1.controller.dto.TransactionRequestDTO;
import com.revature.project1.controller.dto.TransactionResponseDTO;
import com.revature.project1.repository.TransactionRepository;
import com.revature.project1.repository.AccountRepository;
import com.revature.project1.repository.UserRepository;
import com.revature.project1.repository.entity.Transaction;
import com.revature.project1.repository.entity.Account;
import com.revature.project1.repository.entity.User;
import com.revature.project1.service.TransactionService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {

    @Mock
    private TransactionRepository transRepo;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TransactionService transactionService;

    // ==============================
    // CREATE TRANSACTION TESTS
    // ==============================

    @Test
    @DisplayName("Successfully create a transaction")
    void createTransaction_Success() {

        // Arrange
        Account account = createAccount();
        User user = createUser();

        TransactionRequestDTO request =
                new TransactionRequestDTO(
                        1L,
                        "DEPOSIT",
                        new BigDecimal("100.00"),
                        1L
                );

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(transRepo.save(any(Transaction.class)))
                .thenAnswer(invocation -> {
                    Transaction entity = invocation.getArgument(0);
                    entity.setTransactionId(1L);
                    return entity;
                });

        // Act
        TransactionResponseDTO response =
                transactionService.createTransaction(request);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getTransactionId());
        assertEquals(1L, response.getAccountId());
        assertEquals("DEPOSIT", response.getTransactionType());
        assertEquals(new BigDecimal("100.00"), response.getAmount());
        assertEquals(1L, response.getUserId());

        verify(accountRepository).findById(1L);
        verify(userRepository).findById(1L);
        verify(transRepo).save(any(Transaction.class));
    }

    @Test
    @DisplayName("Fail transaction creation when account does not exist")
    void createTransaction_AccountNotFound() {

        // Arrange
        TransactionRequestDTO request =
                new TransactionRequestDTO(
                        99L,
                        "DEPOSIT",
                        new BigDecimal("100.00"),
                        1L
                );

        when(accountRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.createTransaction(request)
        );

        // Assert
        assertEquals("Account not found: 99",
                exception.getMessage());

        verify(accountRepository).findById(99L);
        verifyNoInteractions(userRepository);
        verify(transRepo, never()).save(any(Transaction.class));
    }

    @Test
    @DisplayName("Fail transaction creation when user does not exist")
    void createTransaction_UserNotFound() {

        // Arrange
        Account account = createAccount();

        TransactionRequestDTO request =
                new TransactionRequestDTO(
                        1L,
                        "DEPOSIT",
                        new BigDecimal("100.00"),
                        99L
                );

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.createTransaction(request)
        );

        // Assert
        assertEquals("User not found: 99",
                exception.getMessage());

        verify(accountRepository).findById(1L);
        verify(userRepository).findById(99L);
        verify(transRepo, never()).save(any(Transaction.class));
    }

    // ==============================
    // VIEW ALL TRANSACTIONS TESTS
    // ==============================

    @Test
    @DisplayName("Successfully retrieve all transactions")
    void getAllTransactions_Success() {

        // Arrange
        Transaction transaction = createTransaction();

        when(transRepo.findAll())
                .thenReturn(List.of(transaction));

        // Act
        List<TransactionResponseDTO> response =
                transactionService.getAllTransactions();

        // Assert
        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(1L, response.get(0).getTransactionId());
        assertEquals("DEPOSIT",
                response.get(0).getTransactionType());

        assertEquals(new BigDecimal("100.00"),
                response.get(0).getAmount());

        verify(transRepo).findAll();
    }

    @Test
    @DisplayName("Return empty list when no transactions exist")
    void getAllTransactions_EmptyList() {

        // Arrange
        when(transRepo.findAll())
                .thenReturn(List.of());

        // Act
        List<TransactionResponseDTO> response =
                transactionService.getAllTransactions();

        // Assert
        assertNotNull(response);
        assertTrue(response.isEmpty());

        verify(transRepo).findAll();
    }

    // ==============================
    // VIEW ACCOUNT TRANSACTIONS
    // ==============================

    @Test
    @DisplayName("Successfully retrieve transactions by account number")
    void getAllTransactionsFromAccount_Success() {

        // Arrange
        Transaction transaction = createTransaction();

        when(transRepo.findByAccountNumberWithDetails("100000"))
                .thenReturn(List.of(transaction));

        // Act
        List<TransactionResponseDTO> response =
                transactionService.getAllTransactionsFromAccount(
                        "100000"
                );

        // Assert
        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(1L, response.get(0).getAccountId());
        assertEquals("100000",
                response.get(0).getAccountNumber());

        verify(transRepo)
                .findByAccountNumberWithDetails("100000");
    }

    @Test
    @DisplayName("Return empty list when account has no transactions")
    void getAllTransactionsFromAccount_EmptyList() {

        // Arrange
        when(transRepo.findByAccountNumberWithDetails("100000"))
                .thenReturn(List.of());

        // Act
        List<TransactionResponseDTO> response =
                transactionService.getAllTransactionsFromAccount(
                        "100000"
                );

        // Assert
        assertNotNull(response);
        assertTrue(response.isEmpty());

        verify(transRepo)
                .findByAccountNumberWithDetails("100000");
    }

    // ==============================
    // VIEW USER TRANSACTIONS
    // ==============================

    @Test
    @DisplayName("Successfully retrieve transactions by user ID")
    void getAllTransactionsFromUser_Success() {

        // Arrange
        Transaction transaction = createTransaction();

        when(transRepo.findByUserIdWithDetails(1L))
                .thenReturn(List.of(transaction));

        // Act
        List<TransactionResponseDTO> response =
                transactionService.getAllTransactionsFromUser(1L);

        // Assert
        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(1L, response.get(0).getUserId());
        assertEquals("DEPOSIT",
                response.get(0).getTransactionType());

        verify(transRepo).findByUserIdWithDetails(1L);
    }

    @Test
    @DisplayName("Return empty list when user has no transactions")
    void getAllTransactionsFromUser_EmptyList() {

        // Arrange
        when(transRepo.findByUserIdWithDetails(1L))
                .thenReturn(List.of());

        // Act
        List<TransactionResponseDTO> response =
                transactionService.getAllTransactionsFromUser(1L);

        // Assert
        assertNotNull(response);
        assertTrue(response.isEmpty());

        verify(transRepo).findByUserIdWithDetails(1L);
    }

    // ==============================
    // HELPER METHODS
    // ==============================

    private Account createAccount() {

        Account account = new Account();

        account.setAccountId(1L);
        account.setAccountNumber("100000");
        account.setBalance(new BigDecimal("500.00"));
        account.setStatus("ACTIVE");

        return account;
    }

    private User createUser() {

        User user = new User();

        user.setUserId(1L);
        user.setUsername("john");
        user.setRole("CUSTOMER");

        return user;
    }

    private Transaction createTransaction() {

        Transaction transaction = new Transaction();

        transaction.setTransactionId(1L);
        transaction.setAccount(createAccount());
        transaction.setUser(createUser());
        transaction.setTransactionType("DEPOSIT");
        transaction.setAmount(new BigDecimal("100.00"));
        transaction.setTransactionTimestamp(OffsetDateTime.now());

        return transaction;
    }
}