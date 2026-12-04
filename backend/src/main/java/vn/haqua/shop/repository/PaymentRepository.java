package vn.haqua.shop.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.haqua.shop.entity.Payment;
import vn.haqua.shop.enums.PaymentTxnStatus;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findFirstByOrderIdAndStatus(Long orderId, PaymentTxnStatus status);

}
