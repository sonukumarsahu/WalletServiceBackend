package com.payments.wallet.controller;

import com.payments.wallet.dto.CreateWalletRequest;
import com.payments.wallet.dto.DepositRequest;
import com.payments.wallet.dto.WithdrawRequest;
import com.payments.wallet.model.Wallet;
import com.payments.wallet.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/wallets")
@Tag(name = "Wallet Management", description = "APIs for managing user wallets")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @Operation(
            summary = "Create a new wallet for a user",
            description = "Creates a new wallet for the specified user ID with a zero balance.",
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Wallet created successfully",
                            content = @Content(schema = @Schema(implementation = Wallet.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "User not found"
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request - User already has a wallet"
                    )
            }
    )
    @PostMapping()
    public ResponseEntity<Wallet> createWallet(@Valid @RequestBody CreateWalletRequest request) {
        Wallet wallet = walletService.createWalletForUser(request.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(wallet);
    }

    @Operation(
            summary = "Deposit funds to a wallet",
            description = "Deposits funds into the specified wallet and creates a DEPOSIT transaction record.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Deposit successful",
                            content = @Content(schema = @Schema(implementation = Wallet.class))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid amount or wallet not found"
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Wallet not found"
                    )
            }
    )
    @PostMapping("/{id}/deposit")
    public ResponseEntity<Wallet> deposit(
            @PathVariable UUID id,
            @Valid @RequestBody DepositRequest request) {
        return ResponseEntity.ok(walletService.deposit(id, request.getAmount()));
    }

    @Operation(
            summary = "Withdraw funds from a wallet",
            description = "Withdraws funds from the specified wallet if sufficient balance exists and creates a WITHDRAWAL transaction record.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Withdrawal successful",
                            content = @Content(schema = @Schema(implementation = Wallet.class))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Insufficient funds or invalid amount"
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Wallet not found"
                    )
            }
    )
    @PostMapping("/{id}/withdraw")
    public ResponseEntity<Wallet> withdraw(
            @PathVariable UUID id,
            @Valid @RequestBody WithdrawRequest request) {
        return ResponseEntity.ok(walletService.withdraw(id, request.getAmount()));
    }

    @Operation(
            summary = "Get wallet balance",
            description = "Retrieves the current balance of the specified wallet.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Balance retrieved successfully"
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Wallet not found"
                    )
            }
    )
    @GetMapping("/{id}/balance")
    public ResponseEntity<Map<String, Object>> balance(@PathVariable UUID id) {
        BigDecimal balance = walletService.getBalance(id);
        Map<String, Object> response = new HashMap<>();
        response.put("walletId", id);
        response.put("balance", balance);
        return ResponseEntity.ok(response);
    }

}