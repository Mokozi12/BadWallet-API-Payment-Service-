package org.badwallet.badwalletapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
@Builder
public record RetraitRequest(
     @NotBlank
     String phoneNumber,
    @NotNull @Positive
     Double amount
) {
    
}
