package org.badwallet.badwalletapi.dto;

import java.time.LocalDateTime;

import org.badwallet.badwalletapi.enums.TransactionType;

import lombok.Builder;


@Builder
public record TransactionDto(
    Long id,
        TransactionType type,
        Double amount,
        Double fees,
        Double balanceBefore,
        Double balanceAfter,
        String description,
        LocalDateTime createdAt
        ) {
} 