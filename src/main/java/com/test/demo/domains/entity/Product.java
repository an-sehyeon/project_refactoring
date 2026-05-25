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
@Table(name = "product")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Long productId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @Column(name = "type_category_id", nullable = false)
    private Long typeCategoryId;

    @Column(name = "d_category_id", nullable = false)
    private Long dCategoryId;

    @Column(name = "product_name", nullable = false, length = 50)
    private String productName;

    @Column(name = "price", nullable = false)
    private Long price;

    @Column(name = "product_detail", length = 3000)
    private String productDetail;

    @Column(name = "stock", nullable = false)
    private Long stock;

    @Column(name = "sale_cnt", nullable = false)
    private Long saleCnt;

    @Column(name = "view_cnt", nullable = false)
    private Long viewCnt;

    @Column(name = "flagship_check", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private Integer flagshipCheck;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_modified_date", nullable = false)
    private LocalDateTime lastModifiedDate;

    @Column(name = "delete_check", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private Integer deleteCheck;

    @OneToMany(mappedBy = "product")
    private List<OrderDetail> orderDetails = new ArrayList<>();

    public Product(
            Store store,
            Long typeCategoryId,
            Long dCategoryId,
            String productName,
            Long price,
            String productDetail,
            Long stock
    ) {
        this.store = store;
        this.typeCategoryId = typeCategoryId;
        this.dCategoryId = dCategoryId;
        this.productName = productName;
        this.price = price;
        this.productDetail = productDetail;
        this.stock = stock;
        this.saleCnt = 0L;
        this.viewCnt = 0L;
        this.flagshipCheck = 0;
        this.createdAt = LocalDateTime.now();
        this.lastModifiedDate = LocalDateTime.now();
        this.deleteCheck = 0;
    }
}