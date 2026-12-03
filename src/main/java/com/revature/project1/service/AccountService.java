package com.revature.project1.service;

import com.revature.project1.controller.dto.AccountRequestDTO;
import com.revature.project1.controller.dto.AccountResponseDTO;
import com.revature.project1.repository.AccountRepository;
import com.revature.project1.repository.entity.Account;

// AccountOwner
import com.revature.project1.controller.dto.AccountOwnerRequestDTO;
import com.revature.project1.controller.dto.AccountOwnerResponseDTO;
import com.revature.project1.repository.entity.AccountOwner;

// Transactions
import com.revature.project1.controller.dto.TransactionRequestDTO;
import com.revature.project1.controller.dto.TransactionResponseDTO;
import com.revature.project1.repository.entity.Transaction;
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
    //private Long nextAccountNumber = new Long(100005);

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    // creates an account
    @Transactional
    public AccountResponseDTO addAccount(AccountRequestDTO request) {

        if(request.getBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Balance can not be less than 0.");
        }

        Account newAccount = new Account();
        newAccount.setBalance(request.getBalance());
        //newAccount.setAccountNumber(nextAccountNumber.toString());
        //nextAccountNumber++;

        Account saved = accountRepository.save(newAccount);

        return new AccountResponseDTO(
                saved.getAccountNumber(),
                saved.getBalance(),
                saved.getAccountId()
        );
    }

    // makes a deposit
    @Transactional
    public AccountResponseDTO makeDeposit(TransactionRequestDTO transactionReq){
        Account found = accountRepository.findById(transactionReq.getAccountId())
                .orElseThrow(() -> new IllegalArgumentException(("Account not found: " + transactionReq.getAccountId())));

        found.setBalance(found.getBalance().add(transactionReq.getAmount()));

        return new AccountResponseDTO(
                found.getAccountNumber(),
                found.getBalance(),
                found.getAccountId()
        );
    }

    // make a withdrawal
    public AccountResponseDTO makeWithdrawal(TransactionRequestDTO transactionReq){
        Account found = accountRepository.findById(transactionReq.getAccountId())
                .orElseThrow(() -> new IllegalArgumentException(("Account not found: " + transactionReq.getAccountId())));

        found.setBalance(found.getBalance().subtract(transactionReq.getAmount()));

        return new AccountResponseDTO(
                found.getAccountNumber(),
                found.getBalance(),
                found.getAccountId()
        );
    }

    // make a transfer
    public List<AccountResponseDTO> makeTransfer(TransactionRequestDTO transactionReq){
        Account foundFrom = accountRepository.findById(transactionReq.getAccountId())
                .orElseThrow(() -> new IllegalArgumentException(("Account not found: " + transactionReq.getAccountId())));

        Account foundTo = accountRepository.findById(transactionReq.getToAccountId())
                .orElseThrow(() -> new IllegalArgumentException(("Account not found: " + transactionReq.getToAccountId())));

        foundFrom.setBalance(foundFrom.getBalance().subtract(transactionReq.getAmount()));
        foundTo.setBalance(foundTo.getBalance().add(transactionReq.getAmount()));

        ArrayList<AccountResponseDTO> changedAccounts = new ArrayList<AccountResponseDTO>();
        changedAccounts.add(new AccountResponseDTO(
                foundFrom.getAccountNumber(),
                foundFrom.getBalance(),
                foundFrom.getAccountId())
        );
        changedAccounts.add(new AccountResponseDTO(
                foundTo.getAccountNumber(),
                foundTo.getBalance(),
                foundTo.getAccountId())
        );


        return changedAccounts;
    }

    // gets an account by id
    @Transactional
    public AccountResponseDTO getAccount(Long id) {
        Account found = accountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(("Account not found: " + id)));

        return new AccountResponseDTO(
                found.getAccountNumber(),
                found.getBalance(),
                found.getAccountId()
        );
    }

    // gets all accounts
    @Transactional
    public List<AccountResponseDTO> getAllAccounts() {
        ArrayList<AccountResponseDTO> accounts = new ArrayList<AccountResponseDTO>();

        List<Account> tempAcc = accountRepository.findAll();

        for(int i = 0; i < tempAcc.size(); i++) {
            accounts.add(new AccountResponseDTO(
                    tempAcc.get(i).getAccountNumber(),
                    tempAcc.get(i).getBalance(),
                    tempAcc.get(i).getAccountId()
            ));
        }

        return accounts;
    }

    // gets all accounts for userId
    @Transactional
    public List<AccountResponseDTO> getAllAccountsFor(Long userId) {
        ArrayList<AccountResponseDTO> accounts = new ArrayList<AccountResponseDTO>();

        List<Account> tempAcc = accountRepository.findAll();

        for(int i = 0; i < tempAcc.size(); i++) {
            accounts.add(new AccountResponseDTO(
                    tempAcc.get(i).getAccountNumber(),
                    tempAcc.get(i).getBalance(),
                    tempAcc.get(i).getAccountId()
            ));
        }

        return accounts;
    }

    // delete an account
    @Transactional
    public AccountResponseDTO deleteAccount(Long accountId){
        Account found = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException(("Account not found: " + accountId)));

        accountRepository.delete(found);

        return new AccountResponseDTO(
                found.getAccountNumber(),
                found.getBalance(),
                found.getAccountId()
        );
    }

}
