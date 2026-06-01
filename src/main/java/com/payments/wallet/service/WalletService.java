package com.payments.wallet.service;

import com.payments.wallet.model.Wallet;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;


public interface WalletService {
    Wallet createWalletForUser(UUID userId);

    Wallet deposit(UUID walletId, BigDecimal amount);
    Wallet withdraw(UUID walletId, BigDecimal amount);
    BigDecimal getBalance(UUID walletId);
    Map<String, Object> transfer(UUID fromWalletId, UUID toWalletId, BigDecimal amount);
}