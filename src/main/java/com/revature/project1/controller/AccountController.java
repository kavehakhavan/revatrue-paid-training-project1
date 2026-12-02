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

    // creates an Account and creates the matching AccountOwners
    @PostMapping
    public ResponseEntity<List<Object>> createAccount(@Valid @RequestBody AccountRequestDTO request) {
        // must provide a user to create an account
        if(request.getUserIds() == null) {
            return null;
        }

        // list of newly created rows
        ArrayList<Object> newRows = new ArrayList<>();

        // create the account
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

    // make deposit, withdrawal or transfer and create the correct Transaction
    @PatchMapping("/{accountId}")
    public ResponseEntity<List<Object>> doTransaction(@PathVariable Long accountId, @Valid @RequestBody TransactionRequestDTO request) {
        // if making a deposit or withdrawal
        ArrayList<Object> updatedRows = new ArrayList<>();

        if(!request.getTransactionType().toLowerCase().equals("transfer")) {
            if(request.getTransactionType().toLowerCase().equals("deposit")){
                updatedRows.add(accountService.makeDeposit(request));
                updatedRows.add(transactionService.createTransaction(request));
                return ResponseEntity.ok(updatedRows);
            }
            else if(request.getTransactionType().toLowerCase().equals("withdrawal")){
                updatedRows.add(accountService.makeWithdrawal(request));
                updatedRows.add(transactionService.createTransaction(request));
                return ResponseEntity.ok(updatedRows);
            }
            else {
                // not a valid type
                return null;
            }
        }
        else{
            // for making transfers
            if(request.getTransactionType().toLowerCase().equals("transfer")) {
                if(request.getToAccountId() == null){
                    return null;
                }

                List updatedAccounts = new ArrayList<>(accountService.makeTransfer(request));

                //add updatedAccounts to updatedRows
                updatedRows.addAll(updatedAccounts);

                updatedRows.add(transactionService.createTransaction(new TransactionRequestDTO(
                        request.getAccountId(),
                        "TRANSFER_OUT",
                        request.getAmount(),
                        request.getUserId()
                )));
                updatedRows.add(transactionService.createTransaction(new TransactionRequestDTO(
                        request.getToAccountId(),
                        "TRANSFER_IN",
                        request.getAmount(),
                        request.getUserId()
                )));
                return ResponseEntity.ok(updatedRows);
            }
            // not a valid type
        }

        return null;
    }

    // add new owner onto an account
    @PostMapping("/{accountId}/{userId}")
    public ResponseEntity<AccountOwnerResponseDTO> addOwner(@PathVariable Long accountId, @PathVariable Long userId) {
        return ResponseEntity.ok(accOwnerServ.createAccountOwner(accountId, userId));
    }
}
