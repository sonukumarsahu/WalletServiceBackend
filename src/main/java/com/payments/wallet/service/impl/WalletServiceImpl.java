package com.payments.wallet.service.impl;

import com.payments.wallet.exception.ResourceNotFoundException;
import com.payments.wallet.model.Transaction;
import com.payments.wallet.model.TransactionType;
import com.payments.wallet.model.User;
import com.payments.wallet.model.Wallet;
import com.payments.wallet.repository.TransactionRepository;
import com.payments.wallet.repository.UserRepository;
import com.payments.wallet.repository.WalletRepository;
import com.payments.wallet.service.WalletService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class WalletServiceImpl implements WalletService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    public WalletServiceImpl(UserRepository userRepository, WalletRepository walletRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    @Transactional
    public Wallet createWalletForUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (user.getWallet() != null) {
            throw new RuntimeException("User already has a wallet");
        }

        Wallet wallet = new Wallet();
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setUser(user);
        user.setWallet(wallet);

        user = userRepository.save(user); // Cascade saves wallet
        return user.getWallet();
    }


    @Override
    @Transactional
    public Wallet deposit(UUID walletId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid amount: amount must be greater than zero");
        }

        var wallet = walletRepository.findById(walletId)
            .orElseThrow(() -> new ResourceNotFoundException("Wallet not found with id: " + walletId));

        wallet.setBalance(wallet.getBalance().add(amount));

        transactionRepository.save(
            new Transaction(null, wallet, amount, TransactionType.DEPOSIT, LocalDateTime.now(), "Deposit")
        );

        return walletRepository.save(wallet);
    }

    @Override
    @Transactional
    public Wallet withdraw(UUID walletId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid amount: amount must be greater than zero");
        }

        var wallet = walletRepository.findById(walletId)
            .orElseThrow(() -> new ResourceNotFoundException("Wallet not found with id: " + walletId));

        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient funds: available balance is " + wallet.getBalance() + " but tried to withdraw " + amount);
        }

        wallet.setBalance(wallet.getBalance().subtract(amount));

        transactionRepository.save(
            new Transaction(null, wallet, amount, TransactionType.WITHDRAWAL, LocalDateTime.now(), "Withdrawal")
        );

        return walletRepository.save(wallet);
    }

    @Override
    public BigDecimal getBalance(UUID walletId) {
        return walletRepository.findById(walletId)
            .orElseThrow(() -> new ResourceNotFoundException("Wallet not found with id: " + walletId))
            .getBalance();
    }

    @Override
    @Transactional
    public Map<String, Object> transfer(UUID fromWalletId, UUID toWalletId, BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid amount: amount must be greater than zero");
        }

        if (fromWalletId.equals(toWalletId)) {
            throw new RuntimeException("Cannot transfer to the same wallet");
        }

        var from = walletRepository.findById(fromWalletId)
            .orElseThrow(() -> new ResourceNotFoundException("Source wallet not found with id: " + fromWalletId));

        var to = walletRepository.findById(toWalletId)
            .orElseThrow(() -> new ResourceNotFoundException("Destination wallet not found with id: " + toWalletId));

        if (from.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient funds: available balance is " + from.getBalance() + " but tried to transfer " + amount);
        }

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));

        transactionRepository.save(
            new Transaction(null, from, amount, TransactionType.TRANSFER_OUT, LocalDateTime.now(), "Transfer to " + toWalletId)
        );

        transactionRepository.save(
            new Transaction(null, to, amount, TransactionType.TRANSFER_IN, LocalDateTime.now(), "Transfer from " + fromWalletId)
        );

        walletRepository.save(from);
        walletRepository.save(to);

        Map<String, Object> response = new HashMap<>();
        response.put("fromWalletId", fromWalletId);
        response.put("toWalletId", toWalletId);
        response.put("amount", amount);
        response.put("fromWalletBalance", from.getBalance());
        response.put("toWalletBalance", to.getBalance());
        response.put("message", "Transfer successful");

        return response;
    }

}