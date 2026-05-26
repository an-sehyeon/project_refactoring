package com.test.demo.domains.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 상위 카테고리 엔티티
 * <p>
 * 상품의 대분류를 관리하는 엔티티입니다.
 * 하나의 상위 카테고리는 여러 하위 카테고리를 가질 수 있습니다.
 * </p>
 *
 * <ul>
 *     <li>{@link #id} - 기본 키 (AUTO_INCREMENT)</li>
 *     <li>{@link #name} - 상위 카테고리 이름</li>
 * </ul>
 */
@Entity
@Table(name = "up_category")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UpCategory {

    /**
     * 기본 키 (AUTO_INCREMENT)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 상위 카테고리 이름
     */
    private String name;
}