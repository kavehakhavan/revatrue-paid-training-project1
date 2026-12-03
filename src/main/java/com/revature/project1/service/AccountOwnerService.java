package com.revature.project1.service;

import com.revature.project1.controller.dto.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.revature.project1.repository.AccountOwnerRepository;
import com.revature.project1.repository.entity.AccountOwner;

import com.revature.project1.repository.UserRepository;
import com.revature.project1.repository.entity.User;

import com.revature.project1.repository.AccountRepository;
import com.revature.project1.repository.entity.Account;

import java.util.ArrayList;
import java.util.List;

@Service
public class AccountOwnerService {
    private final AccountOwnerRepository accOwnerRepo;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public AccountOwnerService(AccountOwnerRepository accOwnerRepo, AccountRepository accountRepository, UserRepository userRepository) {
        this.accOwnerRepo = accOwnerRepo;
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    // create a new accountOwner
    @Transactional
    public AccountOwnerResponseDTO createAccountOwner(Long accountId, Long userId) {
        AccountOwner newAccOwner = new AccountOwner();
        newAccOwner.setAccount(accountRepository.getReferenceById(accountId));
        newAccOwner.setUser(userRepository.getReferenceById(userId));

        AccountOwner saved = accOwnerRepo.save(newAccOwner);

        return new AccountOwnerResponseDTO(
                saved.getOwnerRecordId(),
                saved.getAccount().getAccountId(),
                saved.getUser().getUserId()
        );
    }

    @Transactional
    public List<AccountOwnerResponseDTO> getAllAccountsFor(Long userId){
        ArrayList<AccountOwnerResponseDTO> accounts = new ArrayList<AccountOwnerResponseDTO>();

        List<AccountOwner> tempAcc = accOwnerRepo.findByUserid(userId);

        for(int i = 0; i < tempAcc.size(); i++) {
            accounts.add(new AccountOwnerResponseDTO(
                    tempAcc.get(i).getAccount().getAccountId(),
                    tempAcc.get(i).getUser().getUserId()
            ));
        }

        return accounts;
    }

    @Transactional
    public AccountOwnerResponseDTO getAccountOwnerByAccountAndUser(Long accountId, Long userId) {
        AccountOwner found = accOwnerRepo.findByAccountidAndUserid(accountId, userId)
                .orElseThrow(() -> new IllegalArgumentException(("User: " + userId + " does not have access to account: " + accountId)));

        return new AccountOwnerResponseDTO(
                found.getOwnerRecordId(),
                found.getAccount().getAccountId(),
                found.getUser().getUserId()
        );
    }
}
