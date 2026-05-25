package com.test.demo.domains.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "order_info")
public class OrderInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Column(name = "address_id", nullable = false)
    private Long addressId;

    @Column(name = "order_number", nullable = false, length = 255)
    private String orderNumber;

    @Column(name = "order_name", nullable = false, length = 255)
    private String orderName;

    @Column(name = "order_phone", nullable = false, length = 255)
    private String orderPhone;

    @Column(name = "order_status", nullable = false, length = 255)
    private String orderStatus = "ORDER_OK";

    @Column(name = "total_amount", nullable = false)
    private Long totalAmount;

    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "orderInfo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderDetail> orderDetails = new ArrayList<>();

    public OrderInfo(
            Long memberId,
            Long addressId,
            String orderNumber,
            String orderName,
            String orderPhone,
            String orderStatus,
            Long totalAmount
    ) {
        this.memberId = memberId;
        this.addressId = addressId;
        this.orderNumber = orderNumber;
        this.orderName = orderName;
        this.orderPhone = orderPhone;
        this.orderStatus = orderStatus;
        this.totalAmount = totalAmount;
        this.orderDate = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

     // 주문에 주문상세를 추가할 때 사용하는 메서드
     // 양방향 관계에서 양쪽 값을 같이 맞춰주는 게 안전
    public void addOrderDetail(OrderDetail orderDetail) {
        this.orderDetails.add(orderDetail);
        orderDetail.setOrderInfo(this);
    }
}