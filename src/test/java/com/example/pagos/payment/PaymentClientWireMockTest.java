package com.example.pagos.payment;

import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.serverError;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Duration;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientException;

class PaymentClientWireMockTest {
    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    private final AuthorizationRequest request =
            new AuthorizationRequest("ACC-1", new BigDecimal("150.75"), "USD");

    private PaymentClient client() {
        return new PaymentClient(wireMock.baseUrl(), Duration.ofMillis(500));
    }

    @Test
    void enviaElJsonYLeeLaRespuesta() {
        wireMock.stubFor(post(urlEqualTo("/payments/authorize"))
                .willReturn(okJson("{\"status\":\"APPROVED\",\"authorizationId\":\"abc\"}")));

        assertEquals("abc", client().authorize(request).authorizationId());

        wireMock.verify(postRequestedFor(urlEqualTo("/payments/authorize"))
                .withRequestBody(equalToJson("{\"accountId\":\"ACC-1\",\"amount\":150.75,\"currency\":\"USD\"}")));
    }

    @Test
    void propagaElError500() {
        wireMock.stubFor(post(urlEqualTo("/payments/authorize")).willReturn(serverError()));
        assertThrows(HttpServerErrorException.class, () -> client().authorize(request));
    }

    @Test
    void cortaPorTimeout() {
        wireMock.stubFor(post(urlEqualTo("/payments/authorize"))
                .willReturn(okJson("{\"status\":\"APPROVED\"}").withFixedDelay(2000)));
        var error = assertThrows(RestClientException.class, () -> client().authorize(request));
        assertInstanceOf(java.net.SocketTimeoutException.class, error.getMostSpecificCause());
    }
}
