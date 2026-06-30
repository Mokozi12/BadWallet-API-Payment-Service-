package org.badwallet.badwalletapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record FacturePaymentRequestDto(
        @NotBlank String walletCode,
        @NotBlank String serviceName,
        @NotNull @Positive Double amount,
        @NotEmpty List<String> factureReferences
) {
}
