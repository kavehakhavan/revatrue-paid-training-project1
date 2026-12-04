package com.revature.project1;

import com.revature.project1.controller.dto.AccountRequestDTO;
import com.revature.project1.controller.dto.AccountResponseDTO;
import com.revature.project1.controller.dto.TransactionRequestDTO;
import com.revature.project1.repository.AccountRepository;
import com.revature.project1.repository.UserRepository;
import com.revature.project1.repository.entity.Account;
import com.revature.project1.repository.entity.User;
import com.revature.project1.service.AccountService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AccountService accountService;

    // ==============================
    // CREATE ACCOUNT TESTS
    // ==============================

    @Test
    @DisplayName("Successfully create a bank account")
    void addAccount_Success() {

        // Arrange
        AccountRequestDTO request =
                new AccountRequestDTO(
                        List.of(1L),
                        new BigDecimal("500.00")
                );

        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> {
                    Account entity = invocation.getArgument(0);
                    entity.setAccountId(1L);
                    entity.setAccountNumber("100000");
                    return entity;
                });

        // Act
        AccountResponseDTO response =
                accountService.addAccount(request);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getAccountId());
        assertEquals("100000", response.getAccountNumber());
        assertEquals(new BigDecimal("500.00"), response.getBalance());
        assertEquals("ACTIVE", response.getStatus());

        verify(accountRepository).save(any(Account.class));
    }

    @Test
    @DisplayName("Fail account creation with negative balance")
    void addAccount_NegativeBalance() {

        // Arrange
        AccountRequestDTO request =
                new AccountRequestDTO(
                        List.of(1L),
                        new BigDecimal("-100.00")
                );

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.addAccount(request)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        verify(accountRepository, never()).save(any(Account.class));
    }

    // ==============================
    // DEPOSIT TESTS
    // ==============================

    @Test
    @DisplayName("Successfully deposit money into an account")
    void makeDeposit_Success() {

        // Arrange
        Account account = createAccount(1L, "500.00");

        TransactionRequestDTO request =
                new TransactionRequestDTO(
                        1L,
                        "DEPOSIT",
                        new BigDecimal("100.00"),
                        1L
                );

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        // Act
        AccountResponseDTO response =
                accountService.makeDeposit(request);

        // Assert
        assertNotNull(response);
        assertEquals(new BigDecimal("600.00"), response.getBalance());

        verify(accountRepository).findById(1L);
    }

    @Test
    @DisplayName("Fail deposit with negative amount")
    void makeDeposit_NegativeAmount() {

        // Arrange
        TransactionRequestDTO request =
                new TransactionRequestDTO(
                        1L,
                        "DEPOSIT",
                        new BigDecimal("-100.00"),
                        1L
                );

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.makeDeposit(request)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        verifyNoInteractions(accountRepository);
    }

    @Test
    @DisplayName("Fail deposit into nonexistent account")
    void makeDeposit_AccountNotFound() {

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
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.makeDeposit(request)
        );

        // Assert
        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        verify(accountRepository).findById(99L);
    }

    @Test
    @DisplayName("Fail deposit into closed account")
    void makeDeposit_ClosedAccount() {

        // Arrange
        Account account = createAccount(1L, "0.00");
        account.setStatus("CLOSED");

        TransactionRequestDTO request =
                new TransactionRequestDTO(
                        1L,
                        "DEPOSIT",
                        new BigDecimal("100.00"),
                        1L
                );

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.makeDeposit(request)
        );

        // Assert
        assertEquals(HttpStatus.CONFLICT,
                exception.getStatusCode());

        assertEquals(new BigDecimal("0.00"), account.getBalance());
    }

    // ==============================
    // WITHDRAWAL TESTS
    // ==============================

    @Test
    @DisplayName("Successfully withdraw money from an account")
    void makeWithdrawal_Success() {

        // Arrange
        Account account = createAccount(1L, "500.00");

        TransactionRequestDTO request =
                new TransactionRequestDTO(
                        1L,
                        "WITHDRAWAL",
                        new BigDecimal("100.00"),
                        1L
                );

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        // Act
        AccountResponseDTO response =
                accountService.makeWithdrawal(request);

        // Assert
        assertNotNull(response);
        assertEquals(new BigDecimal("400.00"), response.getBalance());

        verify(accountRepository).findById(1L);
    }

    @Test
    @DisplayName("Fail withdrawal when funds are insufficient")
    void makeWithdrawal_InsufficientFunds() {

        // Arrange
        Account account = createAccount(1L, "500.00");

        TransactionRequestDTO request =
                new TransactionRequestDTO(
                        1L,
                        "WITHDRAWAL",
                        new BigDecimal("600.00"),
                        1L
                );

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.makeWithdrawal(request)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals(new BigDecimal("500.00"), account.getBalance());
    }

    // ==============================
    // TRANSFER TESTS
    // ==============================

    @Test
    @DisplayName("Successfully transfer money between accounts")
    void makeTransfer_Success() {

        // Arrange
        Account fromAccount = createAccount(1L, "500.00");
        Account toAccount = createAccount(2L, "200.00");

        TransactionRequestDTO request =
                new TransactionRequestDTO(
                        1L,
                        "TRANSFER",
                        new BigDecimal("100.00"),
                        1L
                );

        request.setToAccountId(2L);

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(fromAccount));

        when(accountRepository.findById(2L))
                .thenReturn(Optional.of(toAccount));

        // Act
        List<AccountResponseDTO> response =
                accountService.makeTransfer(request);

        // Assert
        assertNotNull(response);
        assertEquals(2, response.size());

        assertEquals(new BigDecimal("400.00"),
                response.get(0).getBalance());

        assertEquals(new BigDecimal("300.00"),
                response.get(1).getBalance());

        verify(accountRepository).findById(1L);
        verify(accountRepository).findById(2L);
    }

    @Test
    @DisplayName("Fail transfer when funds are insufficient")
    void makeTransfer_InsufficientFunds() {

        // Arrange
        Account fromAccount = createAccount(1L, "500.00");
        Account toAccount = createAccount(2L, "200.00");

        TransactionRequestDTO request =
                new TransactionRequestDTO(
                        1L,
                        "TRANSFER",
                        new BigDecimal("600.00"),
                        1L
                );

        request.setToAccountId(2L);

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(fromAccount));

        when(accountRepository.findById(2L))
                .thenReturn(Optional.of(toAccount));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.makeTransfer(request)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals(new BigDecimal("500.00"),
                fromAccount.getBalance());

        assertEquals(new BigDecimal("200.00"),
                toAccount.getBalance());
    }

    @Test
    @DisplayName("Fail transfer into the same account")
    void makeTransfer_SameAccount() {

        // Arrange
        Account account = createAccount(1L, "500.00");

        TransactionRequestDTO request =
                new TransactionRequestDTO(
                        1L,
                        "TRANSFER",
                        new BigDecimal("100.00"),
                        1L
                );

        request.setToAccountId(1L);

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.makeTransfer(request)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals(new BigDecimal("500.00"), account.getBalance());
    }

    // ==============================
    // VIEW ACCOUNT TESTS
    // ==============================

    @Test
    @DisplayName("Successfully retrieve an account by ID")
    void getAccount_Success() {

        // Arrange
        Account account = createAccount(1L, "500.00");

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        // Act
        AccountResponseDTO response =
                accountService.getAccount(1L);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getAccountId());
        assertEquals("100000", response.getAccountNumber());
        assertEquals(new BigDecimal("500.00"), response.getBalance());
        assertEquals("ACTIVE", response.getStatus());

        verify(accountRepository).findById(1L);
    }

    @Test
    @DisplayName("Fail retrieval when account does not exist")
    void getAccount_NotFound() {

        // Arrange
        when(accountRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.getAccount(99L)
        );

        // Assert
        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        verify(accountRepository).findById(99L);
    }

    @Test
    @DisplayName("Successfully retrieve all bank accounts")
    void getAllAccounts_Success() {

        // Arrange
        Account account1 = createAccount(1L, "500.00");
        Account account2 = createAccount(2L, "200.00");

        when(accountRepository.findAll())
                .thenReturn(List.of(account1, account2));

        // Act
        List<AccountResponseDTO> response =
                accountService.getAllAccounts();

        // Assert
        assertNotNull(response);
        assertEquals(2, response.size());

        assertEquals(1L, response.get(0).getAccountId());
        assertEquals(2L, response.get(1).getAccountId());

        verify(accountRepository).findAll();
    }

    // ==============================
    // CANCEL ACCOUNT TESTS
    // ==============================

    @Test
    @DisplayName("Administrator successfully cancels an empty account")
    void cancelAccount_Success() {

        // Arrange
        Account account = createAccount(1L, "0.00");

        User admin = new User();
        admin.setRole("ADMIN");

        when(userRepository.findById(8L))
                .thenReturn(Optional.of(admin));

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        AccountResponseDTO response =
                accountService.cancelAccount(1L, 8L);

        // Assert
        assertNotNull(response);
        assertEquals("CLOSED", response.getStatus());
        assertEquals("CLOSED", account.getStatus());

        verify(userRepository).findById(8L);
        verify(accountRepository).findById(1L);
        verify(accountRepository).save(account);
    }

    @Test
    @DisplayName("Fail cancellation when account contains funds")
    void cancelAccount_NonZeroBalance() {

        // Arrange
        Account account = createAccount(1L, "500.00");

        User admin = new User();
        admin.setRole("ADMIN");

        when(userRepository.findById(8L))
                .thenReturn(Optional.of(admin));

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.cancelAccount(1L, 8L)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals("ACTIVE", account.getStatus());

        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    @DisplayName("Fail cancellation when user is not an administrator")
    void cancelAccount_Forbidden() {

        // Arrange
        User customer = new User();
        customer.setRole("CUSTOMER");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.cancelAccount(1L, 1L)
        );

        // Assert
        assertEquals(HttpStatus.FORBIDDEN,
                exception.getStatusCode());

        verifyNoInteractions(accountRepository);
    }

    @Test
    @DisplayName("Fail cancellation when account is already closed")
    void cancelAccount_AlreadyClosed() {

        // Arrange
        Account account = createAccount(1L, "0.00");
        account.setStatus("CLOSED");

        User admin = new User();
        admin.setRole("ADMIN");

        when(userRepository.findById(8L))
                .thenReturn(Optional.of(admin));

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.cancelAccount(1L, 8L)
        );

        // Assert
        assertEquals(HttpStatus.CONFLICT,
                exception.getStatusCode());

        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    @DisplayName("Fail cancellation when administrator does not exist")
    void cancelAccount_AdminNotFound() {

        // Arrange
        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.cancelAccount(1L, 99L)
        );

        // Assert
        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        verifyNoInteractions(accountRepository);
    }

    // ==============================
    // HELPER METHOD
    // ==============================

    private Account createAccount(Long id, String balance) {

        Account account = new Account();

        account.setAccountId(id);
        account.setAccountNumber(String.valueOf(99999L + id));
        account.setBalance(new BigDecimal(balance));
        account.setStatus("ACTIVE");

        return account;
    }
}