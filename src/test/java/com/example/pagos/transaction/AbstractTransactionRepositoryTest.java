package com.example.pagos.transaction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

/** Las mismas pruebas se ejecutan en H2 y en PostgreSQL. */
// @Transactional hace rollback despues de cada prueba, tambien de las heredadas
@Transactional
abstract class AbstractTransactionRepositoryTest {
    private static final Instant DESDE = Instant.parse("2026-12-01T00:00:00Z");
    private static final Instant HASTA = Instant.parse("2027-01-01T00:00:00Z");

    @Autowired
    TransactionRepository repository;

    @BeforeEach
    void datos() {
        guardar("antes", "1.00", DESDE.minusSeconds(1));
        guardar("medio", "20.50", Instant.parse("2026-12-15T12:00:00Z"));
        guardar("inicio", "10.25", DESDE);
        guardar("fin", "100.00", HASTA);
    }

    private void guardar(String cuenta, String monto, Instant fecha) {
        repository.save(new Transaction(cuenta, new BigDecimal(monto), fecha));
    }

    @Test
    void incluyeElInicioExcluyeElFinYOrdenaPorFecha() {
        var cuentas = repository.findInRange(DESDE, HASTA).stream().map(Transaction::getAccountId).toList();
        assertEquals(List.of("inicio", "medio"), cuentas);
    }

    @Test
    void sumaLosMontosDelRango() {
        assertEquals(0, new BigDecimal("30.75").compareTo(repository.sumInRange(DESDE, HASTA)));
    }

    @Test
    void rangoSinDatos() {
        Instant futuro = Instant.parse("2030-01-01T00:00:00Z");
        assertTrue(repository.findInRange(futuro, futuro.plusSeconds(60)).isEmpty());
        assertEquals(0, BigDecimal.ZERO.compareTo(repository.sumInRange(futuro, futuro.plusSeconds(60))));
    }
}
