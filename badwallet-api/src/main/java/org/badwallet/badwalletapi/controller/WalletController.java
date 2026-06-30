package org.badwallet.badwalletapi.controller;

import jakarta.validation.Valid;
import org.badwallet.badwalletapi.dto.CreateWalletRequestDto;
import org.badwallet.badwalletapi.dto.DepotRequestDto;
import org.badwallet.badwalletapi.dto.PaiementFactureRequestDto;
import org.badwallet.badwalletapi.dto.PaiementRequestDto;
import org.badwallet.badwalletapi.dto.RetraitRequest;
import org.badwallet.badwalletapi.dto.TransactionDto;
import org.badwallet.badwalletapi.dto.TransfertRequestDto;
import org.badwallet.badwalletapi.dto.WalletDto;
import org.badwallet.badwalletapi.dto.response.PageResponse;
import org.badwallet.badwalletapi.service.WalletService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/wallets")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping("/seed")
    public ResponseEntity<String> seed(
            @RequestParam int numWallets,
            @RequestParam int eventsPerWallet) {
        walletService.seedAsync(numWallets, eventsPerWallet);
        return new ResponseEntity<>("Seeding en cours...", HttpStatus.ACCEPTED);
    }

    @PostMapping
    public ResponseEntity<WalletDto> create(@RequestBody @Valid CreateWalletRequestDto req) {
        return new ResponseEntity<>(walletService.create(req), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<PageResponse<WalletDto>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return new ResponseEntity<>(walletService.getAll(page, size), HttpStatus.OK);
    }

    @GetMapping("/{phone}")
    public ResponseEntity<WalletDto> getByPhone(@PathVariable String phone) {
        return new ResponseEntity<>(walletService.getByPhone(normalizePhone(phone)), HttpStatus.OK);
    }

    @GetMapping("/{phone}/balance")
    public ResponseEntity<Double> getBalance(@PathVariable String phone) {
        return new ResponseEntity<>(walletService.getBalance(normalizePhone(phone)), HttpStatus.OK);
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<TransactionDto> deposit(
            @PathVariable Long id,
            @RequestBody @Valid DepotRequestDto req) {
        return new ResponseEntity<>(walletService.deposit(id, req), HttpStatus.OK);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<TransactionDto> withdraw(@RequestBody @Valid RetraitRequest req) {
        return new ResponseEntity<>(walletService.withdraw(req), HttpStatus.OK);
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionDto> transfer(@RequestBody @Valid TransfertRequestDto req) {
        return new ResponseEntity<>(walletService.transfer(req), HttpStatus.OK);
    }

    @PostMapping("/pay")
    public ResponseEntity<TransactionDto> pay(@RequestBody @Valid PaiementRequestDto req) {
        return new ResponseEntity<>(walletService.pay(req), HttpStatus.OK);
    }

    @PostMapping("/pay-factures")
    public ResponseEntity<TransactionDto> payFactures(@RequestBody @Valid PaiementFactureRequestDto req) {
        return new ResponseEntity<>(walletService.payFactures(req), HttpStatus.OK);
    }

    @GetMapping("/{phone}/transactions")
    public ResponseEntity<List<TransactionDto>> getTransactions(@PathVariable String phone) {
        return new ResponseEntity<>(walletService.getTransactions(normalizePhone(phone)), HttpStatus.OK);
    }

    private String normalizePhone(String phone) {
        if (phone != null && phone.startsWith(" ")) {
            return phone.replaceFirst(" ", "+");
        }
        return phone;
    }
}
