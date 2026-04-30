package com.neobank.service;

import com.neobank.dto.TransactionRequest;
import com.neobank.dto.TransactionResponse;
import com.neobank.entity.Account;
import com.neobank.entity.Transaction;
import com.neobank.entity.User;
import com.neobank.repository.AccountRepository;
import com.neobank.repository.TransactionRepository;
import com.neobank.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public TransactionService(TransactionRepository transactionRepository,
                               AccountRepository accountRepository,
                               UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TransactionResponse deposit(TransactionRequest request) {
        Account account = getOwnedAccount(request.getAccountId());

        account.setBalance(account.getBalance().add(request.getAmount()));
        accountRepository.save(account);

        Transaction txn = new Transaction();
        txn.setAccount(account);
        txn.setType(Transaction.TransactionType.CREDIT);
        txn.setAmount(request.getAmount());
        txn.setDescription(request.getDescription());
        txn.setBalanceAfter(account.getBalance());

        return TransactionResponse.from(transactionRepository.save(txn));
    }

    @Transactional
    public TransactionResponse withdraw(TransactionRequest request) {
        Account account = getOwnedAccount(request.getAccountId());

        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Insufficient balance");
        }

        account.setBalance(account.getBalance().subtract(request.getAmount()));
        accountRepository.save(account);

        Transaction txn = new Transaction();
        txn.setAccount(account);
        txn.setType(Transaction.TransactionType.DEBIT);
        txn.setAmount(request.getAmount());
        txn.setDescription(request.getDescription());
        txn.setBalanceAfter(account.getBalance());

        return TransactionResponse.from(transactionRepository.save(txn));
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionHistory(Long accountId) {
        // Verify ownership
        getOwnedAccount(accountId);
        return transactionRepository
            .findByAccountIdOrderByTransactionDateDesc(accountId)
            .stream()
            .map(TransactionResponse::from)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionHistory(Long accountId, int page, int size) {
        // Verify ownership
        getOwnedAccount(accountId);

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 200);
        Pageable pageable = PageRequest.of(safePage, safeSize);

        return transactionRepository
            .findByAccountIdOrderByTransactionDateDesc(accountId, pageable)
            .stream()
            .map(TransactionResponse::from)
            .toList();
    }

    private Account getOwnedAccount(Long accountId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        Account account = accountRepository.findById(accountId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));

        if (!account.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }

        return account;
    }
}
