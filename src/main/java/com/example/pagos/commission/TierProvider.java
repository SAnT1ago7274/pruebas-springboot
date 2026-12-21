package com.example.pagos.commission;

import java.util.List;

/** Devuelve los tiers ordenados de menor a mayor. */
public interface TierProvider {
    List<Tier> tiers();
}
