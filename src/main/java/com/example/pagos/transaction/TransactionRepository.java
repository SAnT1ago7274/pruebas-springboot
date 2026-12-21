package com.example.pagos.transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Rangos semiabiertos: incluye "from" y excluye "to". */
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("select t from Transaction t where t.createdAt >= :from and t.createdAt < :to order by t.createdAt")
    List<Transaction> findInRange(@Param("from") Instant from, @Param("to") Instant to);

    @Query("select coalesce(sum(t.amount), 0) from Transaction t where t.createdAt >= :from and t.createdAt < :to")
    BigDecimal sumInRange(@Param("from") Instant from, @Param("to") Instant to);
}
