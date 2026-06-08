package com.test.demo.domains.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "product")
@Getter 
@Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@ToString(callSuper = true, exclude = {"seller", "downCategory"})
public class Product extends BaseEntity {

 @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
 private Long id;

 // ✅ seller_id → seller 테이블과 정확히 매핑
 @ManyToOne(fetch = FetchType.LAZY, optional = false)
 @JoinColumn(name = "seller_id", nullable = false)
 private Seller seller;
 

 @ManyToOne(fetch = FetchType.LAZY)
 @JoinColumn(name = "store_id", nullable = false)
 private Store store;

 @ManyToOne(fetch = FetchType.LAZY, optional = false)
 @JoinColumn(name = "down_category_id", nullable = false)
 private DownCategory downCategory;

 @Column(nullable = false)
 private String name;

 @Column(nullable = false)
 private Integer price;

 private String detail;

 @Builder.Default
 @Column(nullable = false)
 private Integer stock = 0;

 @Builder.Default
 @Column(name = "sale_count", nullable = false)
 private Integer saleCount = 0;

 @Builder.Default
 @Column(name = "view_count", nullable = false)
 private Integer viewCount = 0;

 @Builder.Default
 @Column(nullable = false, columnDefinition = "TINYINT")
 private Boolean isFlagship = false;
 
 @Builder.Default
 @Column(name = "review_rating", nullable = false)
 private Double reviewRating = 0.0;

 @PrePersist
 private void applyDefaults() {
     if (stock == null) stock = 0;
     if (saleCount == null) saleCount = 0;
     if (viewCount == null) viewCount = 0;
     if (isFlagship == null) isFlagship = false;
     if (reviewRating == null) reviewRating = 0.0;
 }
}

