package com.example.pagos.commission;

import java.math.BigDecimal;
import java.util.List;

public class DefaultTierProvider implements TierProvider {
    @Override
    public List<Tier> tiers() {
        return List.of(
                new Tier(new BigDecimal("1000.00"), new BigDecimal("0.03")),
                new Tier(new BigDecimal("10000.00"), new BigDecimal("0.02")),
                new Tier(null, new BigDecimal("0.01")));
    }
}
