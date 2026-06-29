package org.badwallet.badwalletapi.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.badwallet.badwalletapi.dto.CreateWalletRequestDto;
import org.badwallet.badwalletapi.dto.DepotRequestDto;

import org.badwallet.badwalletapi.dto.RetraitRequest;
import org.badwallet.badwalletapi.dto.TransactionDto;
import org.badwallet.badwalletapi.dto.TransfertRequestDto;
import org.badwallet.badwalletapi.dto.WalletDto;
import org.badwallet.badwalletapi.dto.response.PageResponse;
import org.badwallet.badwalletapi.service.WalletService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    // POST /api/wallets/seed
    @PostMapping("/seed")
    public ResponseEntity<String> seed(
            @RequestParam int numWallets,
            @RequestParam int eventsPerWallet) {
        walletService.seedAsync(numWallets, eventsPerWallet);
        return new ResponseEntity<>("Seeding en cours...", HttpStatus.ACCEPTED);
    }

    // POST /api/wallets
    @PostMapping
    public ResponseEntity<WalletDto> create(
            @RequestBody @Valid CreateWalletRequestDto req) {
        return new ResponseEntity<>(walletService.create(req), HttpStatus.CREATED);
    }

    // GET /api/wallets?page=0&size=10
    @GetMapping
    public ResponseEntity<PageResponse<WalletDto>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return new ResponseEntity<>(walletService.getAll(page, size), HttpStatus.OK);
    }

    // GET /api/wallets/{phone}
    @GetMapping("/{phone}")
    public ResponseEntity<WalletDto> getByPhone(
            @PathVariable String phone) {
        return new ResponseEntity<>(walletService.getByPhone(phone), HttpStatus.OK);
    }

    // GET /api/wallets/{phone}/balance
    @GetMapping("/{phone}/balance")
    public ResponseEntity<Double> getBalance(
            @PathVariable String phone) {
        return new ResponseEntity<>(walletService.getBalance(phone), HttpStatus.OK);
    }

    // POST /api/wallets/{id}/deposit
    @PostMapping("/{id}/deposit")
    public ResponseEntity<TransactionDto> deposit(
            @PathVariable Long id,
            @RequestBody @Valid DepotRequestDto req) {
        return new ResponseEntity<>(walletService.deposit(id, req), HttpStatus.OK);
    }

    // POST /api/wallets/withdraw
    @PostMapping("/withdraw")
    public ResponseEntity<TransactionDto> withdraw(
            @RequestBody @Valid RetraitRequest req) {
        return new ResponseEntity<>(walletService.withdraw(req), HttpStatus.OK);
    }

    // POST /api/wallets/transfer
    @PostMapping("/transfer")
    public ResponseEntity<TransactionDto> transfer(
            @RequestBody @Valid TransfertRequestDto req) {
        return new ResponseEntity<>(walletService.transfer(req), HttpStatus.OK);
    }

    // // POST /api/wallets/pay
    // @PostMapping("/pay")
    // public ResponseEntity<TransactionDto> pay(
    //         @RequestBody @Valid PaiementRequestDto req) {
    //     return new ResponseEntity<>(walletService.pay(req), HttpStatus.OK);
    // }

    // // POST /api/wallets/pay-factures
    // @PostMapping("/pay-factures")
    // public ResponseEntity<TransactionDto> payFactures(
    //         @RequestBody @Valid PaiementFactureRequestDto req) {
    //     return new ResponseEntity<>(walletService.payFactures(req), HttpStatus.OK);
    // }

    // GET /api/wallets/{phone}/transactions
    @GetMapping("/{phone}/transactions")
    public ResponseEntity<List<TransactionDto>> getTransactions(
            @PathVariable String phone) {
        return new ResponseEntity<>(walletService.getTransactions(phone), HttpStatus.OK);
    }
}
