package com.test.demo.domains.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "order_detail")
public class OrderDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_detail_id")
    private Long orderDetailId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_info_id", nullable = false)
    private OrderInfo orderInfo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "order_cnt", nullable = false)
    private Long orderCnt;

    @Column(name = "order_price", nullable = false)
    private Long orderPrice;

    @Column(name = "order_status", nullable = false, length = 30)
    private String orderStatus;

    public OrderDetail(
            Product product,
            Long orderCnt,
            Long orderPrice,
            String orderStatus
    ) {
        this.product = product;
        this.orderCnt = orderCnt;
        this.orderPrice = orderPrice;
        this.orderStatus = orderStatus;
    }

    //OrderInfo의 addOrderDetail에서 호출해서 주문과 주문상세 관계를 맞춤
    void setOrderInfo(OrderInfo orderInfo) {
        this.orderInfo = orderInfo;
    }
}