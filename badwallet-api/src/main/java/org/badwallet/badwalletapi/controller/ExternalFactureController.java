package org.badwallet.badwalletapi.controller;

import org.badwallet.badwalletapi.dto.FactureDto;
import org.badwallet.badwalletapi.service.ExternalPaymentService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/external/factures")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class ExternalFactureController {

    private final ExternalPaymentService externalPaymentService;

    public ExternalFactureController(ExternalPaymentService externalPaymentService) {
        this.externalPaymentService = externalPaymentService;
    }

    @GetMapping("/{walletCode}/current")
    public ResponseEntity<List<FactureDto>> getCurrentFactures(
            @PathVariable String walletCode,
            @RequestParam(required = false) String unite) {
        return ResponseEntity.ok(externalPaymentService.getCurrentFactures(walletCode, unite));
    }

    @GetMapping("/{walletCode}/periode")
    public ResponseEntity<List<FactureDto>> getFacturesByPeriod(
            @PathVariable String walletCode,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(externalPaymentService.getFacturesByPeriod(walletCode, debut, fin));
    }
}
