package com.revature.project1.service;

import com.revature.project1.controller.dto.AccountRequestDTO;
import com.revature.project1.controller.dto.AccountResponseDTO;
import com.revature.project1.controller.dto.TransactionRequestDTO;
import com.revature.project1.repository.AccountRepository;
import com.revature.project1.repository.UserRepository;
import com.revature.project1.repository.entity.Account;
import com.revature.project1.repository.entity.User;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    // Constructor Injection
    public AccountService(AccountRepository accountRepository,
                          UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    // Creates an account
    @Transactional
    public AccountResponseDTO addAccount(AccountRequestDTO request) {

        if (request.getBalance() == null ||
                request.getBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Balance cannot be less than 0 or null."
            );
        }

        Account newAccount = new Account();
        newAccount.setBalance(request.getBalance());
        newAccount.setStatus("ACTIVE");

        Account saved = accountRepository.save(newAccount);

        return convertToResponseDTO(saved);
    }

    // Makes a deposit
    @Transactional
    public AccountResponseDTO makeDeposit(
            TransactionRequestDTO transactionReq) {

        validateAmount(transactionReq.getAmount());

        Account found = findAccountEntity(
                transactionReq.getAccountId()
        );

        validateActiveAccount(found);

        found.setBalance(
                found.getBalance().add(transactionReq.getAmount())
        );

        return convertToResponseDTO(found);
    }

    // Makes a withdrawal
    @Transactional
    public AccountResponseDTO makeWithdrawal(
            TransactionRequestDTO transactionReq) {

        validateAmount(transactionReq.getAmount());

        Account found = findAccountEntity(
                transactionReq.getAccountId()
        );

        validateActiveAccount(found);

        if (found.getBalance().compareTo(
                transactionReq.getAmount()) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient funds."
            );
        }

        found.setBalance(
                found.getBalance().subtract(transactionReq.getAmount())
        );

        return convertToResponseDTO(found);
    }

    // Makes a transfer
    @Transactional
    public List<AccountResponseDTO> makeTransfer(
            TransactionRequestDTO transactionReq) {

        validateAmount(transactionReq.getAmount());

        Account foundFrom = findAccountEntity(
                transactionReq.getAccountId()
        );

        Account foundTo = findAccountEntity(
                transactionReq.getToAccountId()
        );

        validateActiveAccount(foundFrom);
        validateActiveAccount(foundTo);

        if (foundFrom.getAccountId().equals(foundTo.getAccountId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot transfer funds to the same account."
            );
        }

        if (foundFrom.getBalance().compareTo(
                transactionReq.getAmount()) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient funds."
            );
        }

        foundFrom.setBalance(
                foundFrom.getBalance().subtract(
                        transactionReq.getAmount()
                )
        );

        foundTo.setBalance(
                foundTo.getBalance().add(
                        transactionReq.getAmount()
                )
        );

        ArrayList<AccountResponseDTO> changedAccounts =
                new ArrayList<>();

        changedAccounts.add(convertToResponseDTO(foundFrom));
        changedAccounts.add(convertToResponseDTO(foundTo));

        return changedAccounts;
    }

    // Gets an account by ID
    @Transactional(readOnly = true)
    public AccountResponseDTO getAccount(Long id) {

        Account found = findAccountEntity(id);

        return convertToResponseDTO(found);
    }

    // Gets all accounts
    @Transactional(readOnly = true)
    public List<AccountResponseDTO> getAllAccounts() {

        ArrayList<AccountResponseDTO> accounts =
                new ArrayList<>();

        List<Account> tempAcc = accountRepository.findAll();

        for (Account account : tempAcc) {
            accounts.add(convertToResponseDTO(account));
        }

        return accounts;
    }

    // Gets all accounts for user ID
    @Transactional(readOnly = true)
    public List<AccountResponseDTO> getAllAccountsFor(Long userId) {

        ArrayList<AccountResponseDTO> accounts =
                new ArrayList<>();

        List<Account> tempAcc = accountRepository.findAll();

        for (Account account : tempAcc) {
            accounts.add(convertToResponseDTO(account));
        }

        return accounts;
    }

    // Cancels an account
    @Transactional
    public AccountResponseDTO cancelAccount(
            Long accountId, Long adminId) {

        if (adminId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Administrator ID is required."
            );
        }

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found: " + adminId
                ));

        // Only administrators can cancel accounts
        if (!"ADMIN".equals(admin.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only administrators can cancel accounts."
            );
        }

        Account account = findAccountEntity(accountId);

        // Account must be active
        validateActiveAccount(account);

        // Account balance must be zero
        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Account balance must be zero before cancellation."
            );
        }

        account.setStatus("CLOSED");

        Account saved = accountRepository.save(account);

        return convertToResponseDTO(saved);
    }

    // Helper: Find account entity
    private Account findAccountEntity(Long accountId) {

        if (accountId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Account ID is required."
            );
        }

        return accountRepository.findById(accountId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Account not found: " + accountId
                ));
    }

    // Helper: Validate account status
    private void validateActiveAccount(Account account) {

        if (!"ACTIVE".equals(account.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Account is closed."
            );
        }
    }

    // Helper: Validate transaction amount
    private void validateAmount(BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Amount must be a positive number."
            );
        }
    }

    // Helper: Convert entity to response DTO
    private AccountResponseDTO convertToResponseDTO(Account account) {

        return new AccountResponseDTO(
                account.getAccountNumber(),
                account.getBalance(),
                account.getAccountId(),
                account.getStatus()
        );
    }

    // Permanently delete an account
    @Transactional
    public AccountResponseDTO deleteAccount(Long accountId) {

        Account found = findAccountEntity(accountId);

        AccountResponseDTO response = convertToResponseDTO(found);

        accountRepository.delete(found);

        return response;
    }
}