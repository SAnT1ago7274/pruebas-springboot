package com.example.pagos.payment;

import java.math.BigDecimal;

public record AuthorizationRequest(String accountId, BigDecimal amount, String currency) {
}
