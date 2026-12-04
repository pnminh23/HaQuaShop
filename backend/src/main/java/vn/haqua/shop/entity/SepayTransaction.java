package vn.haqua.shop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.haqua.shop.enums.SepayOutcome;

/** Mọi giao dịch SePay đã nhận: chống xử lý trùng và để tra lại khoản cần xử lý tay. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "sepay_transactions")
public class SepayTransaction extends BaseEntity {

    @Column(nullable = false, unique = true)
    private long sepayId;

    private String gateway;
    private String accountNumber;
    private long amount;

    @Column(length = 1000)
    private String content;

    private String referenceCode;

    @ManyToOne(fetch = FetchType.LAZY)
    private Order order;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private SepayOutcome outcome;
}
