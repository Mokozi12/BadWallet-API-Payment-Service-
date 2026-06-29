package org.badwallet.badwalletapi.dto;

import java.time.LocalDateTime;

import lombok.Builder;


@Builder
public record WalletDto(
      Long id,
        String phoneNumber,
        String email,
        String code,
        Double balance,
        String currency,
        LocalDateTime createdAt
) {
}
  