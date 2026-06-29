package org.badwallet.badwalletapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateWalletRequestDto(
     @NotBlank
     String phoneNumber,
    @Email @NotBlank
     String email,
    @NotNull @Positive
     Double initialBalance,
    @NotBlank
     String code,
    @NotBlank
     String currency
) {
    
}
