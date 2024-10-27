package com.practice09group04.backend.bank.service;

import com.practice09group04.backend.bank.entity.Account;
import com.practice09group04.backend.bank.entity.TransactionRecord;
import com.practice09group04.backend.bank.errors.InsufficientBalanceException;
import com.practice09group04.backend.bank.errors.UnMatchedPINException;
import com.practice09group04.backend.bank.repository.AccountRepository;
import com.practice09group04.backend.bank.repository.TransactionRecordRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionRecordService {


    @PersistenceContext
    private EntityManager entityManager;

    private final TransactionRecordRepository transactionRecordRepository;
    private final AccountRepository accountRepository;

    public TransactionRecordService(
            EntityManager entityManager,
            TransactionRecordRepository transactionRecordRepository,
            AccountRepository accountRepository) {
        this.entityManager = entityManager;
        this.transactionRecordRepository = transactionRecordRepository;
        this.accountRepository = accountRepository;
    }

    public TransactionRecord performRollbackTransaction(
            Long fromAccountNumber, Long toAccountNumber,Double amount, String memo
    ) {
        if (amount <0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        Account fromAccount = null;
        if (fromAccountNumber!=null) {
            fromAccount = accountRepository.findById(fromAccountNumber).orElseThrow();
            entityManager.refresh(fromAccount);

            if (fromAccount.getBalance() < amount) {
                throw new InsufficientBalanceException();
            }
            fromAccount.modifyBalance(-amount);
            accountRepository.save(fromAccount);
        }

        Account toAccount = null;
        if (toAccountNumber!=null) {
            toAccount = accountRepository.findById(toAccountNumber).orElseThrow();
            toAccount.modifyBalance(amount);
            accountRepository.save(toAccount);
        }

        TransactionRecord transactionRecord = TransactionRecord
                .builder()
                .amount(amount)
                .fromAccount(fromAccount)
                .toAccount(toAccount)
                .memo(memo)
                .build();

        transactionRecord =  transactionRecordRepository.save(transactionRecord);

        return transactionRecord;
    }


    public TransactionRecord performTransaction(
            Long fromAccountNumber, Long toAccountNumber,Double amount, String securePIN, String memo
    ) {
        if (amount<0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        Account fromAccount = null;
        if (fromAccountNumber!=null) {
            fromAccount = accountRepository.findById(fromAccountNumber).orElseThrow();
            entityManager.refresh(fromAccount);

            //Check if PIN is matched
            if (!fromAccount.getPin().equals(securePIN)) {
                throw new UnMatchedPINException();
            }

            if (fromAccount.getBalance() < amount) {
                throw new InsufficientBalanceException();
            }
            fromAccount.modifyBalance(-amount);
            accountRepository.save(fromAccount);
        }

        Account toAccount = null;
        if (toAccountNumber!=null) {
            toAccount = accountRepository.findById(toAccountNumber).orElseThrow();
            toAccount.modifyBalance(amount);
            accountRepository.save(toAccount);
        }

       TransactionRecord transactionRecord = TransactionRecord
               .builder()
               .amount(amount)
               .fromAccount(fromAccount)
               .toAccount(toAccount)
               .memo(memo)
               .build();

        transactionRecord =  transactionRecordRepository.save(transactionRecord);

        return transactionRecord;
    }

}
