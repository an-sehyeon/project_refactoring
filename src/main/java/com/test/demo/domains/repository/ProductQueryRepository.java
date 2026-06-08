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
     *
     * 1차 성능 개선 적용 내용
     * - 기존에는 Review 테이블을 LEFT JOIN 해서 AVG(r.rating)을 매번 계산했다.
     * - 이제는 Product 테이블의 reviewRating 컬럼을 사용한다.
     * - 따라서 Review JOIN과 GROUP BY를 제거할 수 있다.
     *
     * 기대 효과
     * - 리뷰 테이블 조인 비용 감소
     * - AVG 계산 비용 감소
     * - GROUP BY 비용 감소
     * - 평점순 정렬 시 p.reviewRating 인덱스 활용 가능성 증가
     */
    public List<ProductVO> findProductsByFilter(String storeUrl, ProductFilterRequestDTO filterDTO) {

        StringBuilder jpql = new StringBuilder(
                "SELECT new com.test.demo.domains.vo.ProductVO(" +
                "  p.id, " +
                "  p.name, " +
                "  uc.name, " +
                "  dc.name, " +
                "  p.price, " +
                "  pi.url, " +
                "  p.reviewRating" +
                ") " +
                "FROM Product p " +
                "JOIN p.downCategory dc " +
                "JOIN dc.upCategory uc " +
                "JOIN p.store st " +
                "LEFT JOIN ProductImage pi ON pi.product.id = p.id " +
                "  AND pi.status = com.test.demo.common.constants.ImageStatusEnum.THUMBNAIL " +
                "  AND pi.imageSequence = 1 " +
                "WHERE st.storeUrl = :storeUrl " +
                "  AND p.isDeleted = false "
        );

        /*
         * 카테고리 필터
         *
         * categoryType=ucategory이면 상위 카테고리 기준 검색
         * categoryType=dcategory이면 하위 카테고리 기준 검색
         */
        if ("ucategory".equalsIgnoreCase(filterDTO.getCategoryType())
                && filterDTO.getCategoryId() != null) {

            jpql.append("AND uc.id = :categoryId ");

        } else if ("dcategory".equalsIgnoreCase(filterDTO.getCategoryType())
                && filterDTO.getCategoryId() != null) {

            jpql.append("AND dc.id = :categoryId ");
        }

        /*
         * 검색어 필터
         *
         * 현재는 LIKE '%keyword%' 방식이다.
         * 이 방식은 일반 B-Tree 인덱스를 제대로 활용하기 어렵다.
         * keyword 검색 성능까지 크게 개선하려면 이후 FULLTEXT INDEX 또는 Elasticsearch를 검토할 수 있다.
         */
        if (filterDTO.getKeyword() != null && !filterDTO.getKeyword().isEmpty()) {
            jpql.append("AND p.name LIKE CONCAT('%', :keyword, '%') ");
        }

        /*
         * 정렬 조건
         *
         * 기존 rating 정렬:
         * ORDER BY AVG(r.rating) DESC
         *
         * 개선 후 rating 정렬:
         * ORDER BY p.reviewRating DESC
         */
        String sort = (filterDTO.getSort() != null) ? filterDTO.getSort() : "latest";

        switch (sort) {
            case "order" ->
                    jpql.append("ORDER BY p.saleCount DESC, p.id DESC");

            case "view" ->
                    jpql.append("ORDER BY p.viewCount DESC, p.id DESC");

            case "rating" ->
                    jpql.append("ORDER BY p.reviewRating DESC, p.id DESC");

            case "price_low" ->
                    jpql.append("ORDER BY p.price ASC, p.id DESC");

            case "price_high" ->
                    jpql.append("ORDER BY p.price DESC, p.id DESC");

            default ->
                    jpql.append("ORDER BY p.id DESC");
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