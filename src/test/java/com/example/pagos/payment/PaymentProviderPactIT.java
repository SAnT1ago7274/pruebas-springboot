package com.example.pagos.payment;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactFolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

// Verifica que la API real cumpla el contrato generado por el consumidor
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Provider("payments-service")
@PactFolder("target/pacts")
class PaymentProviderPactIT {
    @LocalServerPort
    private int port;

    @BeforeEach
    void destino(PactVerificationContext context) {
        context.setTarget(new HttpTestTarget("localhost", port));
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void cumpleElContrato(PactVerificationContext context) {
        context.verifyInteraction();
    }

    @State("la cuenta tiene fondos")
    void conFondos() {
        // la regla actual aprueba montos hasta 5000
    }

    @State("la cuenta no tiene fondos")
    void sinFondos() {
        // la regla actual rechaza montos mayores a 5000
    }
}
