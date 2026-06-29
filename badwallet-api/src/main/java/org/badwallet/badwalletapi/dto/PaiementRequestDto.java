package org.badwallet.badwalletapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PaiementRequestDto( @NotBlank
    String phoneNumber,
    @NotBlank
    String serviceName,
    @NotNull @Positive
    Double amount
) { 
 
    
}
