package com.payments.wallet.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Plain DTO for transfer requests. Kept as a simple POJO to avoid build-time dependency on Lombok/
 * validation annotations when those dependencies are not available.
 */
public class TransferRequest {

    private UUID fromWalletId;
    private UUID toWalletId;
    private BigDecimal amount;

    // No-arg constructor for deserialization
    public TransferRequest() {
    }

    // All-args constructor
    public TransferRequest(UUID fromWalletId, UUID toWalletId, BigDecimal amount) {
        this.fromWalletId = fromWalletId;
        this.toWalletId = toWalletId;
        this.amount = amount;
    }

    // Explicit getters and setters
    public UUID getFromWalletId() {
        return this.fromWalletId;
    }

    public void setFromWalletId(UUID fromWalletId) {
        this.fromWalletId = fromWalletId;
    }

    public UUID getToWalletId() {
        return this.toWalletId;
    }

    public void setToWalletId(UUID toWalletId) {
        this.toWalletId = toWalletId;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
