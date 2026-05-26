package com.test.demo.domains.repository;

import java.util.List;

import org.springframework.stereotype.Repository;
import com.test.demo.domains.dto.request.ProductFilterRequestDTO;
import com.test.demo.domains.vo.ProductVO;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
public class ProductQueryRepository {
	
    @PersistenceContext
    private EntityManager em;
	
	/**
     * 필터링/검색 조건에 맞는 상품 조회
     * - 카테고리 필터(상/하) & 키워드 검색
     * - 썸네일 1장만
     * - 평균 평점 포함
     * - 정렬: latest/order/view/rating/price_low/price_high
     */
    public List<ProductVO> findProductsByFilter(String storeUrl, ProductFilterRequestDTO filterDTO) {
        StringBuilder jpql = new StringBuilder(
            "SELECT new com.test.demo.domains.vo.ProductVO(" +
            "  p.id, p.name, uc.name, dc.name, p.price, pi.url, COALESCE(AVG(r.rating), 0)) " +
            "FROM Product p " +
            "JOIN DownCategory dc ON p.downCategory.id = dc.id " +
            "JOIN UpCategory uc ON dc.upCategory.id = uc.id " +
            "LEFT JOIN ProductImage pi ON pi.product.id = p.id " +
            "  AND pi.status = com.test.demo.common.constants.ImageStatusEnum.THUMBNAIL " +
            "  AND pi.imageSequence = 1 " +
            "JOIN Seller s ON p.seller.id = s.id " +
            "JOIN Store st ON s.id = st.seller.id " +
            "LEFT JOIN Review r ON r.product.id = p.id " +
            "WHERE st.storeUrl = :storeUrl " +
            "  AND p.isDeleted = false "
        );

        // 카테고리 필터
        if ("ucategory".equalsIgnoreCase(filterDTO.getCategoryType()) && filterDTO.getCategoryId() != null) {
            jpql.append("AND uc.id = :categoryId ");
        } else if ("dcategory".equalsIgnoreCase(filterDTO.getCategoryType()) && filterDTO.getCategoryId() != null) {
            jpql.append("AND dc.id = :categoryId ");
        }

        // 검색어 (상품명 LIKE 검색)
        if (filterDTO.getKeyword() != null && !filterDTO.getKeyword().isEmpty()) {
            jpql.append("AND p.name LIKE CONCAT('%', :keyword, '%') ");
        }

        // 평균 평점 사용 → GROUP BY 필수
        jpql.append("GROUP BY p.id, p.name, uc.name, dc.name, p.price, pi.url ");

        // 정렬 조건
        String sort = (filterDTO.getSort() != null) ? filterDTO.getSort() : "latest";
        switch (sort) {
            case "order"      -> jpql.append("ORDER BY p.saleCount DESC, p.id DESC");
            case "view"       -> jpql.append("ORDER BY p.viewCount DESC, p.id DESC");
            case "rating"     -> jpql.append("ORDER BY AVG(r.rating) DESC, p.id DESC");
            case "price_low"  -> jpql.append("ORDER BY p.price ASC, p.id DESC");
            case "price_high" -> jpql.append("ORDER BY p.price DESC, p.id DESC");
            default           -> jpql.append("ORDER BY p.id DESC"); // 최신순
        }

        var query = em.createQuery(jpql.toString(), ProductVO.class)
                      .setParameter("storeUrl", storeUrl);

        if (filterDTO.getCategoryId() != null) {
            query.setParameter("categoryId", filterDTO.getCategoryId());
        }
        if (filterDTO.getKeyword() != null && !filterDTO.getKeyword().isEmpty()) {
            query.setParameter("keyword", filterDTO.getKeyword());
        }

        return query.getResultList();
    }

}
