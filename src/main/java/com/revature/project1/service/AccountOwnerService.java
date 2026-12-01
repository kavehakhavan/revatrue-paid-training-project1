package com.revature.project1.service;

import com.revature.project1.controller.dto.AccountResponseDTO;
import com.revature.project1.repository.entity.Account;
import com.revature.project1.repository.entity.User;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.revature.project1.controller.dto.AccountOwnerRequestDTO;
import com.revature.project1.controller.dto.AccountOwnerResponseDTO;
import com.revature.project1.repository.AccountOwnerRepository;
import com.revature.project1.repository.entity.AccountOwner;

import java.util.ArrayList;
import java.util.List;

@Service
public class AccountOwnerService {
    private final AccountOwnerRepository accOwnerRepo;

    public AccountOwnerService(AccountOwnerRepository accOwnerRepo) {
        this.accOwnerRepo = accOwnerRepo;
    }

    // TODO: create a new accountOwner
    @Transactional
    public AccountOwner createAccountOwner(Account newAccount, User user) {
        AccountOwner newAccOwner = new AccountOwner();
        newAccOwner.setAccount(newAccount);
        newAccOwner.setUser(user);

        AccountOwner saved = accOwnerRepo.save(newAccOwner);

        return saved;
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
}
