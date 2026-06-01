package com.payments.wallet.controller;

import com.payments.wallet.dto.TransferRequest;
import com.payments.wallet.service.WalletService;
// Removed OpenAPI and jakarta.validation annotations to avoid missing dependency issues
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/transfers")
@CrossOrigin(origins = "http://localhost:3000")
public class TransferController {

    private final WalletService walletService;

    public TransferController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> transfer(@RequestBody TransferRequest request) {
        Map<String, Object> result = walletService.transfer(
                request.getFromWalletId(),
                request.getToWalletId(),
                request.getAmount()
        );
        return ResponseEntity.ok(result);
    }
}

