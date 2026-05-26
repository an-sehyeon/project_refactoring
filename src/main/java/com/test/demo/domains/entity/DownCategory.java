package com.test.demo.domains.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 하위 카테고리 엔티티
 * <p>
 * 상품의 소분류를 관리하는 엔티티입니다.
 * 각 하위 카테고리는 반드시 하나의 상위 카테고리에 속합니다.
 * </p>
 *
 * <ul>
 *     <li>{@link #id} - 기본 키 (AUTO_INCREMENT)</li>
 *     <li>{@link #name} - 하위 카테고리 이름</li>
 *     <li>{@link #upCategory} - 연결된 상위 카테고리</li>
 * </ul>
 */
@Entity
@Table(name = "down_category")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(callSuper = true, exclude = {"upCategory"})
public class DownCategory{

    /**
     * 기본 키 (AUTO_INCREMENT)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 하위 카테고리 이름
     */
    private String name;

    /**
     * 연결된 상위 카테고리
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "up_category_id", nullable = false)
    private UpCategory upCategory;
}

