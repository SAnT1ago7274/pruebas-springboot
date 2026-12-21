package com.example.pagos.payment;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PaymentController {
    private static final BigDecimal LIMITE = new BigDecimal("5000.00");

    @PostMapping("/payments/authorize")
    public AuthorizationResponse authorize(@RequestBody AuthorizationRequest request) {
        if (request.amount().compareTo(LIMITE) > 0) {
            return new AuthorizationResponse("DECLINED", null, "INSUFFICIENT_FUNDS");
        }
        return new AuthorizationResponse("APPROVED", UUID.randomUUID().toString(), null);
    }
}
