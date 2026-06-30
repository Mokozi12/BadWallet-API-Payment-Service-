package org.badwallet.paymentservice.controller;

import jakarta.validation.Valid;
import org.badwallet.paymentservice.dto.FactureDto;
import org.badwallet.paymentservice.dto.FacturePaymentRequestDto;
import org.badwallet.paymentservice.dto.FacturePaymentResponseDto;
import org.badwallet.paymentservice.service.FactureService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/factures")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class FactureController {

    private final FactureService factureService;

    public FactureController(FactureService factureService) {
        this.factureService = factureService;
    }

    @GetMapping("/{walletCode}/current")
    public ResponseEntity<List<FactureDto>> getCurrentFactures(
            @PathVariable String walletCode,
            @RequestParam(required = false) String unite) {
        return ResponseEntity.ok(factureService.getCurrentFactures(walletCode, unite));
    }

    @GetMapping("/{walletCode}/periode")
    public ResponseEntity<List<FactureDto>> getFacturesByPeriod(
            @PathVariable String walletCode,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(factureService.getFacturesByPeriod(walletCode, debut, fin));
    }

    @PostMapping("/pay-current")
    public ResponseEntity<FacturePaymentResponseDto> payCurrent(
            @RequestBody @Valid FacturePaymentRequestDto request) {
        return ResponseEntity.ok(factureService.payCurrent(request));
    }

    @PostMapping("/pay")
    public ResponseEntity<FacturePaymentResponseDto> payFactures(
            @RequestBody @Valid FacturePaymentRequestDto request) {
        return ResponseEntity.ok(factureService.payFactures(request));
    }
}
