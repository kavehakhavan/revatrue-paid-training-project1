package com.revature.project1.controller;

// Accounts
import com.revature.project1.controller.dto.*;
import com.revature.project1.repository.AccountRepository;
import com.revature.project1.service.AccountService;

// AccountOwner
import com.revature.project1.service.AccountOwnerService;
import com.revature.project1.repository.entity.AccountOwner;

// Transactions
import com.revature.project1.service.TransactionService;
import com.revature.project1.repository.entity.Transaction;

// User
import com.revature.project1.service.UserService;
import com.revature.project1.repository.entity.User;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    public final AccountService accountService;
    public final AccountOwnerService accOwnerServ;
    public final TransactionService transactionService;
    public final UserService userService;

    public AccountController(AccountService accountService, AccountOwnerService accOwnerServ, TransactionService transactionService, UserService userService) {
        this.accountService = accountService;
        this.accOwnerServ = accOwnerServ;
        this.transactionService = transactionService;
        this.userService = userService;
    }

    // creates an Account and creates the matching AccountOwners
    @PostMapping
    public ResponseEntity<List<Object>> createAccount(@Valid @RequestBody AccountRequestDTO request) {
        // Basic checks
        // must provide a user to create an account
        if(request.getUserIds() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You must provide the users of the accounts.");
        }
        // User must be real
        else {
            for(int i = 0; i < request.getUserIds().size(); i++) {
                UserResponseDTO check = userService.getUserById(request.getUserIds().get(i));
                if(check == null || check.getFirstName() == null || check.getLastName() == null){
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The provided users must exist.");
                }
            }
        }
        // Balance cannot be 0
        if(request.getBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Balance can not be less than 0.");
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

    // add new owner onto an account
    @PostMapping("/{accountId}/{userId}")
    public ResponseEntity<AccountOwnerResponseDTO> addOwner(@PathVariable Long accountId, @PathVariable Long userId) {
        return ResponseEntity.ok(accOwnerServ.createAccountOwner(accountId, userId));
    }

    // make deposit, withdrawal or transfer and create the correct Transaction
    @PatchMapping("/{accountId}")
    public ResponseEntity<List<Object>> doTransaction(@PathVariable Long accountId, @Valid @RequestBody TransactionRequestDTO request) {
        // basic checks
        {
            // amount cannot be less than 0
            if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0 ) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be a positive number.");
            }
            // account must exist
            if (request.getAccountId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Account for transaction must be provided.");
            } else {
                AccountResponseDTO check = accountService.getAccount(request.getAccountId());
                if (check == null || check.getAccountId() == null || check.getAccountId() < 0 || check.getBalance() == null || check.getBalance().compareTo(BigDecimal.ZERO) < 0) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Account given must exist.");
                }
            }
            // user must exist
            if (request.getUserId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User for transaction must be provided.");
            } else {
                UserResponseDTO check = userService.getUserById(request.getUserId());
                if (check == null || check.getFirstName() == null || check.getLastName() == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The provided users must exist.");
                }
            }
//            // user must have access
//            try{
//                AccountOwnerResponseDTO check = accOwnerServ.getAccountOwnerByAccountAndUser(request.getAccountId(), request.getUserId());
//                if(check == null || check.getOwnerRecordId() == null || check.getOwnerRecordId() < 0){
//                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Owner Record Id for User: " + request.getUserId() + " and Account: " + request.getAccountId() + " was not found.");
//                }
//            }
//            catch(IllegalArgumentException e) {
//                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
//            }
            // Retrieve the user's role
            UserResponseDTO transactionUser = userService.getUserById(request.getUserId());

            // Admins can access all accounts.
            // Other users must own the account.
            if (!"ADMIN".equals(transactionUser.getRole())) {

                try {
                    AccountOwnerResponseDTO check =
                            accOwnerServ.getAccountOwnerByAccountAndUser(
                                    request.getAccountId(),
                                    request.getUserId()
                            );

                    if (check == null ||
                            check.getOwnerRecordId() == null ||
                            check.getOwnerRecordId() < 0) {

                        throw new ResponseStatusException(
                                HttpStatus.FORBIDDEN,
                                "User does not have access to this account."
                        );
                    }

                } catch (IllegalArgumentException e) {
                    throw new ResponseStatusException(
                            HttpStatus.FORBIDDEN, e.getMessage()
                    );
                }
            }
        }



        // if making a deposit or withdrawal
        ArrayList<Object> updatedRows = new ArrayList<>();

        if(!request.getTransactionType().toLowerCase().equals("transfer")) {
            if(request.getTransactionType().toLowerCase().equals("deposit")){
                updatedRows.add(accountService.makeDeposit(request));
                updatedRows.add(transactionService.createTransaction(request));
                return ResponseEntity.ok(updatedRows);
            }
            else if(request.getTransactionType().toLowerCase().equals("withdrawal")){
                // check for over draw
                {
                    AccountResponseDTO check = accountService.getAccount(request.getAccountId());
                    if (check.getBalance().compareTo(request.getAmount()) < 0) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You do not have enough funds in the account to withdraw.");
                    }
                }

                updatedRows.add(accountService.makeWithdrawal(request));
                updatedRows.add(transactionService.createTransaction(request));
                return ResponseEntity.ok(updatedRows);
            }
            else {
                // not a valid transaction type
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Transaction type not understood. Only DEPOSIT, WITHDRAWAL, and TRANSFER are accepted");
            }
        }
        else{
            // for making transfers
            if(request.getTransactionType().toLowerCase().equals("transfer")) {
                // toAccount must not be null
                if(request.getToAccountId() == null){
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Account transferring to must not be blank.");
                }
                // toAccount must exist
                else {
                    AccountResponseDTO check = accountService.getAccount(request.getToAccountId());
                    if(check == null || check.getAccountId() == null || check.getAccountId() < 0 || check.getBalance() == null || check.getBalance().compareTo(BigDecimal.ZERO) < 0){
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Account transferring to must exist.");
                    }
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

    // Cancel an account (Admin only)
    @PatchMapping("/{accountId}/cancel")
    public ResponseEntity<AccountResponseDTO> cancelAccount(
            @PathVariable Long accountId,
            @RequestParam Long adminId) {

        return ResponseEntity.ok(
                accountService.cancelAccount(accountId, adminId)
        );
    }

    // Permanently delete an account
    @DeleteMapping("/{accountId}")
    public ResponseEntity<AccountResponseDTO> deleteAccount(
            @PathVariable Long accountId) {

        return ResponseEntity.ok(
                accountService.deleteAccount(accountId)
        );
    }

}
