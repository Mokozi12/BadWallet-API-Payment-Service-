package org.badwallet.badwalletapi.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import org.badwallet.badwalletapi.enums.PaymentMethod;

@Builder
public record DepotRequestDto(
    @NotNull @Positive Double amount,
    @NotNull PaymentMethod paymentMethod
) {
}