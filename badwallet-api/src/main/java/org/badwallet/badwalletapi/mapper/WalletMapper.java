package org.badwallet.badwalletapi.mapper;

import org.badwallet.badwalletapi.dto.WalletDto;
import org.badwallet.badwalletapi.entity.Wallet;
import org.springframework.stereotype.Component;

@Component
public class WalletMapper {
     public WalletDto toDTO(Wallet wallet) {
        return new WalletDto(
                wallet.getId(),
                wallet.getNumero(),
                wallet.getEmail(),
                wallet.getCode(),
                wallet.getSolde(),
                wallet.getCurrency(),
                wallet.getCreatedAt());
    }
}
