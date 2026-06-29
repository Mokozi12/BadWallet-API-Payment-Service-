package org.badwallet.badwalletapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TransfertRequestDto( @NotBlank
     String senderPhone,
    @NotBlank
     String receiverPhone,
    @NotNull @Positive
     Double amount) {
    
}
