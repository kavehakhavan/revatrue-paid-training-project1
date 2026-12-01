
package com.revature.project1.service;

import com.revature.project1.controller.dto.AccountRequestDTO;
import com.revature.project1.controller.dto.AccountResponseDTO;
import com.revature.project1.repository.AccountRepository;
import com.revature.project1.repository.entity.Account;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {
    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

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

}
