package org.badwallet.paymentservice.service;

import org.badwallet.paymentservice.dto.FactureDto;
import org.badwallet.paymentservice.dto.FacturePaymentRequestDto;
import org.badwallet.paymentservice.dto.FacturePaymentResponseDto;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class FactureService {

    private static final List<String> SERVICES = List.of("ISM", "WOYAFAL", "RAPIDO", "SENELEC");
    private final Set<String> paidReferences = ConcurrentHashMap.newKeySet();

    public List<FactureDto> getCurrentFactures(String walletCode, String unite) {
        LocalDate today = LocalDate.now();
        return getFacturesByPeriod(walletCode, today.withDayOfMonth(1), today.plusMonths(1).withDayOfMonth(1))
                .stream()
                .filter(facture -> !facture.paid())
                .filter(facture -> unite == null || facture.unite().equalsIgnoreCase(unite))
                .toList();
    }

    public List<FactureDto> getFacturesByPeriod(String walletCode, LocalDate debut, LocalDate fin) {
        return generateFactures(walletCode).stream()
                .filter(facture -> !facture.dueDate().isBefore(debut))
                .filter(facture -> facture.dueDate().isBefore(fin) || facture.dueDate().isEqual(fin))
                .toList();
    }

    public FacturePaymentResponseDto payCurrent(FacturePaymentRequestDto request) {
        String serviceName = request.serviceName().toUpperCase();
        return new FacturePaymentResponseDto(
                request.walletCode(),
                serviceName,
                request.amount(),
                List.of(),
                "Paiement " + serviceName + " du mois en cours effectue");
    }

    public FacturePaymentResponseDto payFactures(FacturePaymentRequestDto request) {
        String serviceName = request.serviceName().toUpperCase();
        List<FactureDto> selected = generateFactures(request.walletCode()).stream()
                .filter(facture -> facture.serviceName().equalsIgnoreCase(serviceName))
                .filter(facture -> request.factureReferences().contains(facture.reference()))
                .toList();

        if (selected.size() != request.factureReferences().size()) {
            throw new IllegalArgumentException("Une ou plusieurs factures sont introuvables");
        }

        double total = selected.stream().mapToDouble(FactureDto::amount).sum();
        selected.forEach(facture -> paidReferences.add(facture.reference()));

        return new FacturePaymentResponseDto(
                request.walletCode(),
                serviceName,
                total,
                selected.stream().map(FactureDto::reference).toList(),
                "Paiement de " + selected.size() + " facture(s) " + serviceName + " effectue");
    }

    private List<FactureDto> generateFactures(String walletCode) {
        int walletNumber = walletNumber(walletCode);
        LocalDate currentMonth = LocalDate.now().withDayOfMonth(10);
        List<FactureDto> factures = new ArrayList<>();

        for (String service : SERVICES) {
            for (int i = 1; i <= 3; i++) {
                factures.add(createFacture(walletCode, service, walletNumber, i, currentMonth.plusDays(i)));
            }
            for (int i = 4; i <= 5; i++) {
                factures.add(createFacture(walletCode, service, walletNumber, i, currentMonth.minusMonths(1).plusDays(i)));
            }
        }

        return factures;
    }

    private FactureDto createFacture(String walletCode, String service, int walletNumber, int index, LocalDate dueDate) {
        String reference = "FAC-" + service + "-" + walletNumber + "-" + index;
        double amount = 1000.0 * (index + 1);
        return new FactureDto(reference, walletCode, service, service, amount, dueDate, paidReferences.contains(reference));
    }

    private int walletNumber(String walletCode) {
        String digits = walletCode.replaceAll("\\D", "");
        if (digits.isBlank()) {
            return Math.floorMod(walletCode.hashCode(), 100000);
        }
        String boundedDigits = digits.length() > 9 ? digits.substring(digits.length() - 9) : digits;
        return Integer.parseInt(boundedDigits);
    }
}
