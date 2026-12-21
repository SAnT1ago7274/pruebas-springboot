package com.example.pagos.commission;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CommissionService {
    private final TierProvider provider;

    public CommissionService(TierProvider provider) {
        this.provider = provider;
    }

    public BigDecimal calculate(BigDecimal amount) {
        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException("El monto debe ser cero o positivo");
        }
        for (Tier tier : provider.tiers()) {
            if (tier.upTo() == null || amount.compareTo(tier.upTo()) <= 0) {
                return amount.multiply(tier.rate()).setScale(2, RoundingMode.HALF_UP);
            }
        }
        throw new IllegalStateException("No hay un tier para el monto " + amount);
    }
}
