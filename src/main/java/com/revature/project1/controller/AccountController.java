package com.revature.project1.controller;

// Accounts
import com.revature.project1.controller.dto.AccountOwnerResponseDTO;
import com.revature.project1.controller.dto.AccountRequestDTO;
import com.revature.project1.controller.dto.AccountResponseDTO;
import com.revature.project1.repository.AccountRepository;
import com.revature.project1.service.AccountService;

// AccountOwner
import com.revature.project1.controller.dto.AccountOwnerRequestDTO;
import com.revature.project1.controller.dto.AccountOwnerResponseDTO;
import com.revature.project1.service.AccountOwnerService;
import com.revature.project1.repository.entity.AccountOwner;

// Transactions
import com.revature.project1.controller.dto.TransactionRequestDTO;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    public final AccountService accountService;
    public final AccountOwnerService accOwnerServ;

    public AccountController(AccountService accountService, AccountOwnerService accOwnerServ) {
        this.accountService = accountService;
        this.accOwnerServ =  accOwnerServ;
    }

    // creates an account
    // TODO: create a matching AccountOwner
    @PostMapping
    public ResponseEntity<AccountResponseDTO> createAccount(@Valid @RequestBody AccountRequestDTO request) {
        AccountResponseDTO response = accountService.addAccount(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // gets an account by id
    @GetMapping("/{accountId}")
    public ResponseEntity<AccountResponseDTO> getAccount(@PathVariable Long accountId) {
        return ResponseEntity.ok(accountService.getAccount(accountId));
    }

    // gets all accounts
    @GetMapping("/all")
    public ResponseEntity<List<AccountResponseDTO>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }

    // gets all accounts for a specific user id
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AccountResponseDTO>> getAllAccountsFor(@PathVariable Long userId) {
        ArrayList<AccountResponseDTO> accounts = new ArrayList<AccountResponseDTO>();

        List<AccountOwnerResponseDTO> accountOwners = accOwnerServ.getAllAccountsFor(userId);

        for(int i = 0; i < accountOwners.size(); i++) {
            accounts.add(accountService.getAccount(accountOwners.get(i).getAccountId()));
        }

        return ResponseEntity.ok(accounts);
    }

    // TODO: make deposit, withdrawal or transfer and create transaction
    @PatchMapping("/{accountId}")
    public ResponseEntity<AccountResponseDTO> deposit(@PathVariable Long accountId, @Valid @RequestBody TransactionRequestDTO transaction) {
        return null;
    }

}
