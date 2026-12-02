package com.revature.project1.controller;

// Accounts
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
import com.revature.project1.controller.dto.TransactionResponseDTO;
import com.revature.project1.service.TransactionService;
import com.revature.project1.repository.entity.Transaction;

// User
import com.revature.project1.service.UserService;
import com.revature.project1.repository.entity.User;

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
    public final TransactionService transactionService;

    public AccountController(AccountService accountService, AccountOwnerService accOwnerServ, TransactionService transactionService) {
        this.accountService = accountService;
        this.accOwnerServ = accOwnerServ;
        this.transactionService = transactionService;
    }

    // creates an account
    // TEST: create a matching AccountOwner
    @PostMapping
    public ResponseEntity<List<Object>> createAccount(@Valid @RequestBody AccountRequestDTO request) {
        if(request.getUserIds() == null) {
            // must provide a new user to create an account
            return null;
        }

        ArrayList<Object> newRows = new ArrayList<>();

        AccountResponseDTO response = accountService.addAccount(request);
        newRows.add(response);
        request.setAccountId(response.getAccountId());

        // add accountOwners
        for(int i = 0; i < request.getUserIds().size(); i++){
            //System.out.println("AccountController given id: " + request.getUserIds().get(i));
            AccountOwnerResponseDTO newAccOwner = accOwnerServ.createAccountOwner(request.getAccountId(), request.getUserIds().get(i));
            newRows.add(newAccOwner);
        }

        return new ResponseEntity<>(newRows, HttpStatus.CREATED);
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

    // TEST: make deposit, withdrawal or transfer and create transaction
    @PatchMapping("/{accountId}")
    public ResponseEntity<List<AccountResponseDTO>> deposit(@PathVariable Long accountId, @Valid @RequestBody TransactionRequestDTO request) {
        // if making a deposit or withdrawal
        if(request.getToAccountId() == null) {
            if(request.getTransactionType().toLowerCase().equals("deposit")){
                accountService.makeDeposit(request);
                transactionService.createTransaction(request);
            }
            else if(request.getTransactionType().toLowerCase().equals("withdrawal")){
                accountService.makeWithdrawal(request);
                transactionService.createTransaction(request);
            }
            else {
                // not a valid type
                return null;
            }
        }
        else{
            if(request.getTransactionType().toLowerCase().equals("transfer")) {
                accountService.makeTransfer(request);
                transactionService.createTransaction(new TransactionRequestDTO(
                        request.getAccountId(),
                        "TRANSFER_OUT",
                        request.getAmount(),
                        request.getUserId()
                ));
                transactionService.createTransaction(new TransactionRequestDTO(
                        request.getToAccountId(),
                        "TRANSFER_IN",
                        request.getAmount(),
                        request.getUserId()
                ));
            }

            // not a valid type
            return null;
        }

        return null;
    }

}
