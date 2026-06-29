package org.badwallet.badwalletapi.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public record PaiementFactureRequestDto(
       @NotBlank
     String phoneNumber,
    @NotBlank
     String serviceName,
    @NotEmpty
     List<String> factureReferences
) {
} 