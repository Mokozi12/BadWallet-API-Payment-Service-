package org.badwallet.paymentservice.dto;

import java.util.List;

public record FacturePaymentResponseDto(
        String walletCode,
        String serviceName,
        Double totalAmount,
        List<String> paidReferences,
        String message
) {
}
