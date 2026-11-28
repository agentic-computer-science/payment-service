package com.agenticcs.payment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PaymentController {

    private final PaymentMethodCatalog catalog;
    private final IdempotencyCache idempotency;

    public PaymentController(PaymentMethodCatalog catalog, IdempotencyCache idempotency) {
        this.catalog = catalog;
        this.idempotency = idempotency;
    }

    public record QuoteRequest(String method, BigDecimal amount) {}

    public record Quote(String id, String method, BigDecimal amount, BigDecimal fee, BigDecimal total) {}

    @GetMapping("/payment-methods")
    public List<String> methods() {
        return catalog.all().stream().map(PaymentMethod::getCode).toList();
    }

    @PostMapping("/payments/quote")
    public Quote quote(@RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody QuoteRequest request) {
        if (idempotencyKey == null) {
            return newQuote(request);
        }
        return idempotency.computeIfAbsent(idempotencyKey, () -> newQuote(request));
    }

    private Quote newQuote(QuoteRequest request) {
        PaymentMethod method = catalog.find(request.method())
                .orElseThrow(() -> new NoSuchElementException("Unknown payment method: " + request.method()));
        BigDecimal fee = request.amount()
                .multiply(method.getFeePercent())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal total = request.amount().add(fee).setScale(2, RoundingMode.HALF_UP);
        return new Quote(UUID.randomUUID().toString(), method.getCode(), request.amount(), fee, total);
    }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> unknownMethod(NoSuchElementException e) {
        return Map.of("error", e.getMessage());
    }
}
