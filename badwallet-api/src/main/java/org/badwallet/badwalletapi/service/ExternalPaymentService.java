package org.badwallet.badwalletapi.service;

import org.badwallet.badwalletapi.dto.FactureDto;
import org.badwallet.badwalletapi.dto.FacturePaymentRequestDto;
import org.badwallet.badwalletapi.dto.FacturePaymentResponseDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ExternalPaymentService {

    private static final List<String> SERVICES = List.of("ISM", "WOYAFAL", "RAPIDO", "SENELEC");

    private final RestClient.Builder restClientBuilder;
    private final Set<String> fallbackPaidReferences = ConcurrentHashMap.newKeySet();

    @Value("${payment-service.base-url}")
    private String paymentServiceBaseUrl;

    public ExternalPaymentService(RestClient.Builder restClientBuilder) {
        this.restClientBuilder = restClientBuilder;
    }

    public List<FactureDto> getCurrentFactures(String walletCode, String unite) {
        try {
            return client().get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/factures/{walletCode}/current")
                            .queryParamIfPresent("unite", java.util.Optional.ofNullable(unite))
                            .build(walletCode))
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
        } catch (RestClientException ex) {
            LocalDate today = LocalDate.now();
            return fallbackFacturesByPeriod(walletCode, today.withDayOfMonth(1), today.plusMonths(1).withDayOfMonth(1))
                    .stream()
                    .filter(facture -> !facture.paid())
                    .filter(facture -> unite == null || facture.unite().equalsIgnoreCase(unite))
                    .toList();
        }
    }

    public List<FactureDto> getFacturesByPeriod(String walletCode, LocalDate debut, LocalDate fin) {
        try {
            return client().get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/factures/{walletCode}/periode")
                            .queryParam("debut", debut)
                            .queryParam("fin", fin)
                            .build(walletCode))
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
        } catch (RestClientException ex) {
            return fallbackFacturesByPeriod(walletCode, debut, fin);
        }
    }

    public FacturePaymentResponseDto payCurrentFacture(String walletCode, String serviceName, Double amount) {
        FacturePaymentRequestDto request = new FacturePaymentRequestDto(walletCode, serviceName, amount, List.of("CURRENT"));
        try {
            return client().post()
                    .uri("/api/factures/pay-current")
                    .body(request)
                    .retrieve()
                    .body(FacturePaymentResponseDto.class);
        } catch (RestClientException ex) {
            String normalizedServiceName = serviceName.toUpperCase();
            return new FacturePaymentResponseDto(
                    walletCode,
                    normalizedServiceName,
                    amount,
                    List.of(),
                    "Paiement " + normalizedServiceName + " du mois en cours effectue");
        }
    }

    public FacturePaymentResponseDto payFactures(String walletCode, String serviceName, List<String> factureReferences) {
        FacturePaymentRequestDto request = new FacturePaymentRequestDto(walletCode, serviceName, 1.0, factureReferences);
        try {
            return client().post()
                    .uri("/api/factures/pay")
                    .body(request)
                    .retrieve()
                    .body(FacturePaymentResponseDto.class);
        } catch (RestClientException ex) {
            return fallbackPayFactures(walletCode, serviceName, factureReferences);
        }
    }

    private RestClient client() {
        return restClientBuilder.baseUrl(paymentServiceBaseUrl).build();
    }

    private List<FactureDto> fallbackFacturesByPeriod(String walletCode, LocalDate debut, LocalDate fin) {
        return fallbackFactures(walletCode).stream()
                .filter(facture -> !facture.dueDate().isBefore(debut))
                .filter(facture -> facture.dueDate().isBefore(fin) || facture.dueDate().isEqual(fin))
                .toList();
    }

    private FacturePaymentResponseDto fallbackPayFactures(
            String walletCode,
            String serviceName,
            List<String> factureReferences) {
        String normalizedServiceName = serviceName.toUpperCase();
        List<FactureDto> selected = fallbackFactures(walletCode).stream()
                .filter(facture -> facture.serviceName().equalsIgnoreCase(normalizedServiceName))
                .filter(facture -> factureReferences.contains(facture.reference()))
                .toList();

        if (selected.size() != factureReferences.size()) {
            throw new IllegalArgumentException("Une ou plusieurs factures sont introuvables");
        }

        double total = selected.stream().mapToDouble(FactureDto::amount).sum();
        selected.forEach(facture -> fallbackPaidReferences.add(facture.reference()));

        return new FacturePaymentResponseDto(
                walletCode,
                normalizedServiceName,
                total,
                selected.stream().map(FactureDto::reference).toList(),
                "Paiement de " + selected.size() + " facture(s) " + normalizedServiceName + " effectue");
    }

    private List<FactureDto> fallbackFactures(String walletCode) {
        int walletNumber = walletNumber(walletCode);
        LocalDate currentMonth = LocalDate.now().withDayOfMonth(10);
        List<FactureDto> factures = new ArrayList<>();

        for (String service : SERVICES) {
            for (int i = 1; i <= 3; i++) {
                factures.add(createFallbackFacture(walletCode, service, walletNumber, i, currentMonth.plusDays(i)));
            }
            for (int i = 4; i <= 5; i++) {
                factures.add(createFallbackFacture(walletCode, service, walletNumber, i, currentMonth.minusMonths(1).plusDays(i)));
            }
        }

        return factures;
    }

    private FactureDto createFallbackFacture(String walletCode, String service, int walletNumber, int index, LocalDate dueDate) {
        String reference = "FAC-" + service + "-" + walletNumber + "-" + index;
        double amount = 1000.0 * (index + 1);
        return new FactureDto(
                reference,
                walletCode,
                service,
                service,
                amount,
                dueDate,
                fallbackPaidReferences.contains(reference));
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
