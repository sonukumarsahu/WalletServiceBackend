package com.payments.wallet.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "wallets")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Wallet entity")
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(description = "Unique identifier of the wallet", example = "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11")
    private UUID id;

    @OneToOne
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    @Schema(description = "User who owns the wallet")
    private User user;

    @Column(nullable = false, precision = 19, scale = 2)
    @Schema(description = "Current balance in the wallet", example = "100.50")
    private BigDecimal balance = BigDecimal.ZERO;
}