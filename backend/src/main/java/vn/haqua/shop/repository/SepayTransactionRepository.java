package vn.haqua.shop.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.haqua.shop.entity.SepayTransaction;

public interface SepayTransactionRepository extends JpaRepository<SepayTransaction, Long> {

    boolean existsBySepayId(long sepayId);

    Optional<SepayTransaction> findBySepayId(long sepayId);
}
