package org.badwallet.badwalletapi.repository;

import org.badwallet.badwalletapi.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {
    Optional<Wallet> findByNumero(String phoneNumber);
    Optional<Wallet> findByCode(String code);
    boolean existsByNumero(String phoneNumber);
    boolean existsByEmail(String email);
    boolean existsByCode(String code);
}