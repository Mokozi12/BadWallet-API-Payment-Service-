package org.badwallet.badwalletapi.mapper;

import org.badwallet.badwalletapi.dto.WalletDto;
import org.badwallet.badwalletapi.entity.Wallet;
import org.springframework.stereotype.Component;

@Component
public class WalletMapper {
     public WalletDto toDTO(Wallet wallet) {
        return WalletDto.builder()
                .id(wallet.getId())
                .phoneNumber(wallet.getNumero())
                .email(wallet.getEmail())
                .code(wallet.getCode())
                .balance(wallet.getSolde())
                .currency(wallet.getCurrency())
                .createdAt(wallet.getCreatedAt())
                .build();
    }
}
