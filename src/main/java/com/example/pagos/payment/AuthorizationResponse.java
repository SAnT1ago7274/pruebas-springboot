package com.example.pagos.payment;

public record AuthorizationResponse(String status, String authorizationId, String reason) {
}
