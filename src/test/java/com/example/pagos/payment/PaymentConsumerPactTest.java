package com.example.pagos.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Map;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.LambdaDsl;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

// Contrato del consumidor: genera target/pacts/checkout-service-payments-service.json
@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "payments-service", pactVersion = PactSpecVersion.V3)
class PaymentConsumerPactTest {
    private static final Map<String, String> JSON = Map.of("Content-Type", "application/json");

    @Pact(consumer = "checkout-service")
    RequestResponsePact aprobado(PactDslWithProvider builder) {
        return builder
                .given("la cuenta tiene fondos")
                .uponReceiving("una autorizacion dentro del limite")
                .path("/payments/authorize")
                .method("POST")
                .headers(JSON)
                .body(LambdaDsl.newJsonBody(b -> {
                    b.stringType("accountId", "ACC-1");
                    b.numberType("amount", 150.75);
                    b.stringMatcher("currency", "[A-Z]{3}", "USD");
                }).build())
                .willRespondWith()
                .status(200)
                .headers(JSON)
                .body(LambdaDsl.newJsonBody(b -> {
                    b.stringValue("status", "APPROVED");
                    b.stringType("authorizationId", "a1b2c3");
                }).build())
                .toPact();
    }

    @Pact(consumer = "checkout-service")
    RequestResponsePact rechazado(PactDslWithProvider builder) {
        return builder
                .given("la cuenta no tiene fondos")
                .uponReceiving("una autorizacion sin fondos")
                .path("/payments/authorize")
                .method("POST")
                .headers(JSON)
                .body(LambdaDsl.newJsonBody(b -> {
                    b.stringType("accountId", "ACC-2");
                    b.numberValue("amount", 9000);
                    b.stringType("currency", "USD");
                }).build())
                .willRespondWith()
                .status(200)
                .headers(JSON)
                .body(LambdaDsl.newJsonBody(b -> {
                    b.stringValue("status", "DECLINED");
                    b.stringValue("reason", "INSUFFICIENT_FUNDS");
                }).build())
                .toPact();
    }

    private AuthorizationResponse llamar(MockServer server, String cuenta, String monto) {
        var client = new PaymentClient(server.getUrl(), Duration.ofSeconds(5));
        return client.authorize(new AuthorizationRequest(cuenta, new BigDecimal(monto), "USD"));
    }

    @Test
    @PactTestFor(pactMethod = "aprobado")
    void pagoAprobado(MockServer server) {
        assertEquals("APPROVED", llamar(server, "ACC-1", "150.75").status());
    }

    @Test
    @PactTestFor(pactMethod = "rechazado")
    void pagoRechazado(MockServer server) {
        assertEquals("INSUFFICIENT_FUNDS", llamar(server, "ACC-2", "9000").reason());
    }
}
