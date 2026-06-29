package org.badwallet.badwalletapi.service;

import lombok.RequiredArgsConstructor;

import org.badwallet.badwalletapi.dto.CreateWalletRequestDto;
import org.badwallet.badwalletapi.dto.DepotRequestDto;
import org.badwallet.badwalletapi.dto.RetraitRequest;
import org.badwallet.badwalletapi.dto.TransactionDto;
import org.badwallet.badwalletapi.dto.TransfertRequestDto;
import org.badwallet.badwalletapi.dto.WalletDto;

import org.badwallet.badwalletapi.dto.response.PageResponse;
import org.badwallet.badwalletapi.entity.Transaction;
import org.badwallet.badwalletapi.entity.Wallet;
import org.badwallet.badwalletapi.enums.TransactionType;
import org.badwallet.badwalletapi.mapper.TransactionMapper;
import org.badwallet.badwalletapi.mapper.WalletMapper;
import org.badwallet.badwalletapi.repository.TransactionRepository;
import org.badwallet.badwalletapi.repository.WalletRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final WalletMapper walletMapper;
    private final TransactionMapper transactionMapper;

    // ===================== SEED =====================
    @Async
    public void seedAsync(int numWallets, int eventsPerWallet) {
        Random random = new Random();
        for (int i = 0; i < numWallets; i++) {
            Wallet wallet = new Wallet();
            wallet.setNumero("+22177000" + String.format("%04d", i));
            wallet.setEmail("user" + i + "@badwallet.com");
            wallet.setCode("WLT-" + String.format("%07d", i));
           wallet.setSolde(random.nextDouble() * 10000);
            wallet.setCurrency("XOF");
            walletRepository.save(wallet);

            for (int j = 0; j < eventsPerWallet; j++) {
                Transaction tx = new Transaction();
                tx.setType(TransactionType.DEPOT);
                tx.setAmount(random.nextDouble() * 10000);
                tx.setFees(0.0);
                tx.setBalanceBefore(wallet.getSolde());
                tx.setBalanceAfter(wallet.getSolde() + tx.getAmount());
                tx.setDescription("Seed transaction " + j);
                tx.setWallet(wallet);
                transactionRepository.save(tx);
            }
        }
    }

    // ===================== CREATION =====================
    @Transactional
    public WalletDto create(CreateWalletRequestDto req) {
        if (walletRepository.existsByNumero(req.phoneNumber()))
            throw new RuntimeException("Numéro de téléphone déjà utilisé");
        if (walletRepository.existsByEmail(req.email()))
            throw new RuntimeException("Email déjà utilisé");
        if (walletRepository.existsByCode(req.code()))
            throw new RuntimeException("Code déjà utilisé");

        Wallet wallet = new Wallet();
        wallet.setNumero(req.phoneNumber());
        wallet.setEmail(req.email());
        wallet.setCode(req.code());
        wallet.setSolde(req.initialBalance());
        wallet.setCurrency(req.currency());

        return walletMapper.toDTO(walletRepository.save(wallet));
    }

    // ===================== LISTING =====================
    public PageResponse<WalletDto> getAll(int page, int size) {
        Page<Wallet> wallets = walletRepository.findAll(PageRequest.of(page, size));
        Page<WalletDto> dtos = wallets.map(walletMapper::toDTO);
        return PageResponse.fromPage(dtos);
    }

    // ===================== CONSULTATION =====================
    public WalletDto getByPhone(String phone) {
        Wallet wallet = walletRepository.findByNumero(phone)
                .orElseThrow(() -> new RuntimeException("Wallet non trouvé"));
        return walletMapper.toDTO(wallet);
    }

    public Double getBalance(String phone) {
        Wallet wallet = walletRepository.findByNumero(phone)
                .orElseThrow(() -> new RuntimeException("Wallet non trouvé"));
        return wallet.getSolde();
    }

    // ===================== DEPOT =====================
    @Transactional
    public TransactionDto deposit(Long id, DepotRequestDto req) {
        Wallet wallet = walletRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Wallet non trouvé"));

        double before = wallet.getSolde();
        wallet.setSolde(before + req.amount());
        walletRepository.save(wallet);

        Transaction tx = new Transaction();
        tx.setType(TransactionType.DEPOT);
        tx.setAmount(req.amount());
        tx.setFees(0.0);
        tx.setBalanceBefore(before);
        tx.setBalanceAfter(wallet.getSolde());
        tx.setDescription("Dépôt via " + req.paymentMethod());
        tx.setWallet(wallet);

        return transactionMapper.toDTO(transactionRepository.save(tx));
    }

    // ===================== RETRAIT =====================
    @Transactional
    public TransactionDto withdraw(RetraitRequest req) {
        Wallet wallet = walletRepository.findByNumero(req.phoneNumber())
                .orElseThrow(() -> new RuntimeException("Wallet non trouvé"));

        // Frais : 1% plafonné à 5000 CFA
        double fees = Math.min(req.amount() * 0.01, 5000);
        double total = req.amount() + fees;

        if (wallet.getSolde() < total)
            throw new RuntimeException("Solde insuffisant");

        double before = wallet.getSolde();
        wallet.setSolde(before - total);
        walletRepository.save(wallet);

        Transaction tx = new Transaction();
        tx.setType(TransactionType.RETRAIT);
        tx.setAmount(req.amount());
        tx.setFees(fees);
        tx.setBalanceBefore(before);
        tx.setBalanceAfter(wallet.getSolde());
        tx.setDescription("Retrait avec frais de " + fees + " CFA");
        tx.setWallet(wallet);

        return transactionMapper.toDTO(transactionRepository.save(tx));
    }

    // ===================== TRANSFERT =====================
    @Transactional
    public TransactionDto transfer(TransfertRequestDto req) {
        Wallet sender = walletRepository.findByNumero(req.senderPhone())
                .orElseThrow(() -> new RuntimeException("Expéditeur non trouvé"));
        Wallet receiver = walletRepository.findByNumero(req.receiverPhone())
                .orElseThrow(() -> new RuntimeException("Destinataire non trouvé"));

        if (sender.getSolde() < req.amount())
            throw new RuntimeException("Solde insuffisant");

        double before = sender.getSolde();
        sender.setSolde(before - req.amount());
        receiver.setSolde(receiver.getSolde() + req.amount());

        walletRepository.save(sender);
        walletRepository.save(receiver);

        // Transaction expéditeur
        Transaction txSent = new Transaction();
        txSent.setType(TransactionType.TRANSFERT);
        txSent.setAmount(req.amount());
        txSent.setFees(0.0);
        txSent.setBalanceBefore(before);
        txSent.setBalanceAfter(sender.getSolde());
        txSent.setDescription("Transfert vers " + req.receiverPhone());
        txSent.setWallet(sender);
        transactionRepository.save(txSent);

        // Transaction destinataire
        Transaction txReceived = new Transaction();
        txReceived.setType(TransactionType.DEPOT);
        txReceived.setAmount(req.amount());
        txReceived.setFees(0.0);
        txReceived.setBalanceBefore(receiver.getSolde() - req.amount());
        txReceived.setBalanceAfter(receiver.getSolde());
        txReceived.setDescription("Transfert reçu de " + req.senderPhone());
        txReceived.setWallet(receiver);
        transactionRepository.save(txReceived);

        return transactionMapper.toDTO(txSent);
    }

    // ===================== HISTORIQUE =====================
    public List<TransactionDto> getTransactions(String phone) {
        Wallet wallet = walletRepository.findByNumero(phone)
                .orElseThrow(() -> new RuntimeException("Wallet non trouvé"));
        return transactionRepository.findByWalletOrderByCreatedAtDesc(wallet)
                .stream()
                .map(transactionMapper::toDTO)
                .toList();
    }
}