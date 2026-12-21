package com.example.pagos.commission;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CommissionServiceTest {
    @Mock
    private TierProvider provider;

    @InjectMocks
    private CommissionService service;

    private void conTiers() {
        when(provider.tiers()).thenReturn(new DefaultTierProvider().tiers());
    }

    @ParameterizedTest(name = "monto {0} -> comision {1}")
    @CsvSource({
            "0.00,     0.00",
            "999.99,   30.00",
            "1000.00,  30.00",
            "1000.01,  20.00",
            "10000.00, 200.00",
            "10000.01, 100.00"
    })
    void limitesDeCadaTier(BigDecimal monto, BigDecimal esperado) {
        conTiers();
        assertEquals(esperado, service.calculate(monto));
        verify(provider).tiers();
    }

    @ParameterizedTest(name = "redondeo: {0} -> {1}")
    @CsvSource({
            "1.40, 0.04",
            "1.50, 0.05",
            "1.60, 0.05"
    })
    void redondeaHalfUpADosDecimales(BigDecimal monto, BigDecimal esperado) {
        conTiers();
        assertEquals(esperado, service.calculate(monto));
    }

    @Test
    void rechazaMontoNegativoSinConsultarTiers() {
        assertThrows(IllegalArgumentException.class, () -> service.calculate(new BigDecimal("-0.01")));
        verifyNoInteractions(provider);
    }

    @Test
    void rechazaMontoNulo() {
        assertThrows(IllegalArgumentException.class, () -> service.calculate(null));
        verifyNoInteractions(provider);
    }

    @Test
    void fallaSiNingunTierAplica() {
        when(provider.tiers()).thenReturn(List.of(new Tier(BigDecimal.ONE, BigDecimal.ONE)));
        assertThrows(IllegalStateException.class, () -> service.calculate(BigDecimal.TEN));
    }
}
