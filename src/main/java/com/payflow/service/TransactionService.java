package com.payflow.service;

import com.payflow.entity.Transaction;
import com.payflow.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    @Autowired
    public TransactionService(TransactionRepository transactionRepository) {
        /*
         * During startup, Spring Boot detects this @Service class and the Spring Data
         * JPA repository. It builds the repository bean, then supplies it to this
         * constructor through dependency injection so business logic can stay in the
         * service layer.
         */
        this.transactionRepository = transactionRepository;
    }

    public Transaction sendMoney(Transaction transaction) {
        return transactionRepository.save(transaction);
    }
}
