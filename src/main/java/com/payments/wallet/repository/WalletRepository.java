package com.payments.wallet.repository;

import com.payments.wallet.model.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface WalletRepository extends JpaRepository<Wallet, UUID> {

    java.util.Optional<com.payments.wallet.model.Wallet> findByUserId(UUID userId);
}