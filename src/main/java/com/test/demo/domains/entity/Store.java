package com.test.demo.domains.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "store")
public class Store {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "store_id")
    private Long storeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    private Seller seller;

    @Column(name = "logo_img", nullable = false, length = 255)
    private String logoImg;

    @Column(name = "store_name", nullable = false, length = 100)
    private String storeName;

    @Column(name = "store_detail", nullable = false, length = 4000)
    private String storeDetail;

    @Column(name = "store_url", nullable = false, unique = true, length = 20)
    private String storeUrl;

    @Column(name = "sale_cnt", nullable = false)
    private Long saleCnt;

    @Column(name = "view_cnt", nullable = false)
    private Long viewCnt;

    @OneToMany(mappedBy = "store")
    private List<Product> products = new ArrayList<>();


    public Store(
            Seller seller,
            String logoImg,
            String storeName,
            String storeDetail,
            String storeUrl
    ) {
        this.seller = seller;
        this.logoImg = logoImg;
        this.storeName = storeName;
        this.storeDetail = storeDetail;
        this.storeUrl = storeUrl;
        this.saleCnt = 0L;
        this.viewCnt = 0L;
    }
}