package com.example.pagos.commission;

import java.math.BigDecimal;

/** upTo es el limite superior inclusivo; null significa sin limite. */
public record Tier(BigDecimal upTo, BigDecimal rate) {
}
