package com.payments.wallet.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response from transfer operation")
public class TransferResponse {

    @Schema(description = "Source wallet ID", example = "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11")
    private UUID fromWalletId;

    @Schema(description = "Destination wallet ID", example = "b0eebc99-9c0b-4ef8-bb6d-6bb9bd380a12")
    private UUID toWalletId;

    @Schema(description = "Amount transferred", example = "75.00")
    private BigDecimal amount;

    @Schema(description = "New balance of source wallet", example = "25.00")
    private BigDecimal fromWalletBalance;

    @Schema(description = "New balance of destination wallet", example = "175.00")
    private BigDecimal toWalletBalance;

    @Schema(description = "Status message")
    private String message;
}
