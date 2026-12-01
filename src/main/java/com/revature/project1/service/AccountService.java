package com.revature.project1.service;

import com.revature.project1.controller.dto.AccountRequestDTO;
import com.revature.project1.controller.dto.AccountResponseDTO;
import com.revature.project1.repository.AccountRepository;
import com.revature.project1.repository.entity.Account;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class AccountService {
    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    // creates an account
    @Transactional
    public AccountResponseDTO addAccount(AccountRequestDTO request) {

        Account newAccount = new Account();
        newAccount.setAccountNumber(request.getAccountNumber());
        newAccount.setBalance(request.getBalance());

        Account saved = accountRepository.save(newAccount);

        return new AccountResponseDTO(
                saved.getAccountNumber(),
                saved.getBalance(),
                saved.getAccountId()
        );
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

}
