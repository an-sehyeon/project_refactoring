package com.test.demo.domains.entity;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.test.demo.common.constants.ImageStatusEnum;
import com.test.demo.common.constants.ImageStatusEnumConverter;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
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
import lombok.Setter;
import lombok.ToString;

/**
 * 상품 이미지 엔티티
 * <p>
 * 상품에 등록되는 이미지 정보를 관리하는 엔티티입니다.
 * 각 이미지는 상품과 연관되며, 썸네일 또는 상세 이미지로 구분됩니다.
 * </p>
 *
 * <ul>
 *     <li>{@link #id} - 기본 키 (AUTO_INCREMENT)</li>
 *     <li>{@link #product} - 연결된 상품</li>
 *     <li>{@link #url} - 이미지 파일 경로</li>
 *     <li>{@link #imageSequence} - 등록 순서 (썸네일 우선순위 결정)</li>
 *     <li>{@link #status} - 이미지 상태 (DESCRIPTION or THUMBNAIL)</li>
 * </ul>
 */
@Entity
@Table(name = "product_image")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EntityListeners(value = AuditingEntityListener.class) // 변경이 일어나면 자동으로 넣어줌
public class ProductImage {

    /**
     * 기본 키 (AUTO_INCREMENT)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 연결된 상품
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /**
     * 이미지 파일 경로
     */
    private String url;

    /**
     * 이미지 등록 순서 (썸네일 우선순위 결정)
     */
    private Integer imageSequence;

    /**
     * 이미지 상태 (DESCRIPTION, THUMBNAIL)
     */
    @Column(columnDefinition = "TINYINT")
    @Convert(converter = ImageStatusEnumConverter.class)
    private ImageStatusEnum status;

    /*
     * 생성 시간
     */
    @CreatedDate
    @Column(updatable = false)
    LocalDateTime createdAt;
    /*
     * 삭제 시간
     */
    private LocalDateTime deletedAt;

    /*
     * 삭제 여부
     */
    @Column(nullable = false, name = "is_deleted", columnDefinition = "TINYINT")
    private Boolean isDeleted;
}
