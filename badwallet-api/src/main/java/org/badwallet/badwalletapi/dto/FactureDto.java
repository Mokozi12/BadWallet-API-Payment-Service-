package org.badwallet.badwalletapi.dto;

import java.time.LocalDate;

public record FactureDto(
        String reference,
        String walletCode,
        String serviceName,
        String unite,
        Double amount,
        LocalDate dueDate,
        boolean paid
) {
}
