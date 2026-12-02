
package com.revature.project1.service;

import com.revature.project1.controller.dto.TransactionRequestDTO;
import com.revature.project1.controller.dto.TransactionResponseDTO;
import com.revature.project1.repository.TransactionRepository;
import com.revature.project1.repository.entity.Transaction;

import com.revature.project1.repository.entity.Account;
import com.revature.project1.repository.entity.User;

import com.revature.project1.repository.AccountRepository;
import com.revature.project1.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.time.OffsetDateTime;

@Service
public class TransactionService {
    private final TransactionRepository transRepo;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public TransactionService(TransactionRepository transRepo, AccountRepository accountRepository, UserRepository userRepository) {
        this.transRepo = transRepo;
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    // creates a transaction
    @Transactional
    public TransactionResponseDTO createTransaction(TransactionRequestDTO request) {
        Transaction newTransaction = new Transaction();
        Account foundAccount = accountRepository.findById(request.getAccountId())
                .orElseThrow(() -> new IllegalArgumentException(("Account not found: " + request.getAccountId())));

        User foundUser = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException(("User not found: " + request.getUserId())));

        newTransaction.setAccount(foundAccount);
        newTransaction.setAmount(request.getAmount());
        newTransaction.setTransactionType(request.getTransactionType());
        newTransaction.setUser(foundUser);
        newTransaction.setTransactionTimestamp(OffsetDateTime.now());

        Transaction saved = transRepo.save(newTransaction);

        return new TransactionResponseDTO(
                saved.getTransactionId(),
                saved.getAccount().getAccountNumber(),
                saved.getAccount().getAccountId(),
                saved.getTransactionType(),
                saved.getAmount(),
                saved.getUser().getUserId(),
                saved.getTransactionTimestamp()
        );
    }

    // gets all transactions
    @Transactional
    public List<TransactionResponseDTO> getAllTransactions(){
        ArrayList<TransactionResponseDTO> transactions = new ArrayList<TransactionResponseDTO>();

        List<Transaction> tempTrans = transRepo.findAll();

        for(int i = 0; i < tempTrans.size(); i++) {
            transactions.add(new TransactionResponseDTO(
                    tempTrans.get(i).getTransactionId(),
                    tempTrans.get(i).getAccount().getAccountNumber(),
                    tempTrans.get(i).getAccount().getAccountId(),
                    tempTrans.get(i).getTransactionType(),
                    tempTrans.get(i).getAmount(),
                    tempTrans.get(i).getUser().getUserId(),
                    tempTrans.get(i).getTransactionTimestamp()
            ));
        }

        return transactions;
    }

    // gets all transactions from a specific account
    @Transactional
    public List<TransactionResponseDTO> getAllTransactionsFromAccount(String accountNumber) {
        ArrayList<TransactionResponseDTO> transactions = new ArrayList<TransactionResponseDTO>();

        List<Transaction> tempTrans = transRepo.findByAccountNumberWithDetails(accountNumber);

        for(int i = 0; i < tempTrans.size(); i++) {
            transactions.add(new TransactionResponseDTO(
                    tempTrans.get(i).getTransactionId(),
                    tempTrans.get(i).getAccount().getAccountNumber(),
                    tempTrans.get(i).getAccount().getAccountId(),
                    tempTrans.get(i).getTransactionType(),
                    tempTrans.get(i).getAmount(),
                    tempTrans.get(i).getUser().getUserId(),
                    tempTrans.get(i).getTransactionTimestamp()
            ));
        }

        return transactions;
    }

    // gets all transactions from a specific user
    @Transactional
    public List<TransactionResponseDTO> getAllTransactionsFromUser(Long userId) {
        ArrayList<TransactionResponseDTO> transactions = new ArrayList<TransactionResponseDTO>();

        List<Transaction> tempTrans = transRepo.findByUserIdWithDetails(userId);

        for(int i = 0; i < tempTrans.size(); i++) {
            transactions.add(new TransactionResponseDTO(
                    tempTrans.get(i).getTransactionId(),
                    tempTrans.get(i).getAccount().getAccountNumber(),
                    tempTrans.get(i).getAccount().getAccountId(),
                    tempTrans.get(i).getTransactionType(),
                    tempTrans.get(i).getAmount(),
                    tempTrans.get(i).getUser().getUserId(),
                    tempTrans.get(i).getTransactionTimestamp()
            ));
        }

        return transactions;
    }

}
