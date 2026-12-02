
package com.revature.project1.controller;

// Transactions
import com.revature.project1.controller.dto.TransactionRequestDTO;
import com.revature.project1.controller.dto.TransactionResponseDTO;
import com.revature.project1.repository.TransactionRepository;
import com.revature.project1.repository.entity.Transaction;
import com.revature.project1.service.TransactionService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    public final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

//    // create a transaction, unsure if this need directly
//    @PostMapping
//    public ResponseEntity<TransactionResponseDTO> createTransaction(@Valid @RequestBody TransactionRequestDTO request) {
//        TransactionResponseDTO response = transactionService.createTransaction(request);
//
//        return new ResponseEntity<>(response, HttpStatus.CREATED);
//    }


    // gets all transactions
    @GetMapping("/all")
    public ResponseEntity<List<TransactionResponseDTO>> getAllTransactions() {
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }

    // gets all transactions from a specific account
    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<List<TransactionResponseDTO>> getAllTransactionsFromAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(transactionService.getAllTransactionsFromAccount(accountNumber));
    }

    // gets all transactions from a specific user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TransactionResponseDTO>> getAllTransactionsFromAccount(@PathVariable Long userId) {
        return ResponseEntity.ok(transactionService.getAllTransactionsFromUser(userId));
    }
}
