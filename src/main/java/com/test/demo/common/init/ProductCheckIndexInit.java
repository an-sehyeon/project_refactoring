package com.test.demo.common.init;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Component
@Order(1)
public class ProductCheckIndexInit implements CommandLineRunner {

    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public void run(String... args) {

        System.out.println("-------------------- 상품 검색 성능 개선용 인덱스 생성 확인 시작 --------------------------");

        /*
         * store.store_url은 Store 엔티티에서 unique = true로 설정되어 있다.
         * unique index가 이미 생성되어 있을 가능성이 높기 때문에 여기서는 따로 생성하지 않는다.
         */

        /*
         * 기본 상품 검색용 인덱스
         *
         * 사용 조건:
         * WHERE p.store_id = ?
         * AND p.is_deleted = false
         * ORDER BY p.id DESC
         */
        createIndexIfNotExists(
                "product",
                "idx_product_store_deleted_id",
                "CREATE INDEX idx_product_store_deleted_id " +
                        "ON product (store_id, is_deleted, id)"
        );

        /*
         * 하위 카테고리 필터 검색용 인덱스
         *
         * 사용 조건:
         * WHERE p.store_id = ?
         * AND p.is_deleted = false
         * AND p.down_category_id = ?
         */
        createIndexIfNotExists(
                "product",
                "idx_product_store_deleted_down_category_id",
                "CREATE INDEX idx_product_store_deleted_down_category_id " +
                        "ON product (store_id, is_deleted, down_category_id, id)"
        );

        /*
         * 판매순 정렬용 인덱스
         *
         * 사용 조건:
         * WHERE p.store_id = ?
         * AND p.is_deleted = false
         * ORDER BY p.sale_count DESC, p.id DESC
         */
        createIndexIfNotExists(
                "product",
                "idx_product_store_deleted_sale_count_id",
                "CREATE INDEX idx_product_store_deleted_sale_count_id " +
                        "ON product (store_id, is_deleted, sale_count, id)"
        );

        /*
         * 조회순 정렬용 인덱스
         *
         * 사용 조건:
         * WHERE p.store_id = ?
         * AND p.is_deleted = false
         * ORDER BY p.view_count DESC, p.id DESC
         */
        createIndexIfNotExists(
                "product",
                "idx_product_store_deleted_view_count_id",
                "CREATE INDEX idx_product_store_deleted_view_count_id " +
                        "ON product (store_id, is_deleted, view_count, id)"
        );

        /*
         * 가격순 정렬용 인덱스
         *
         * 사용 조건:
         * WHERE p.store_id = ?
         * AND p.is_deleted = false
         * ORDER BY p.price ASC, p.id DESC
         * ORDER BY p.price DESC, p.id DESC
         */
        createIndexIfNotExists(
                "product",
                "idx_product_store_deleted_price_id",
                "CREATE INDEX idx_product_store_deleted_price_id " +
                        "ON product (store_id, is_deleted, price, id)"
        );

        /*
         * 평점순 정렬용 인덱스
         *
         * 개선 후 Repository에서 AVG(r.rating) 대신 p.reviewRating을 사용한다.
         *
         * 사용 조건:
         * WHERE p.store_id = ?
         * AND p.is_deleted = false
         * ORDER BY p.review_rating DESC, p.id DESC
         */
        createIndexIfNotExists(
                "product",
                "idx_product_store_deleted_review_rating_id",
                "CREATE INDEX idx_product_store_deleted_review_rating_id " +
                        "ON product (store_id, is_deleted, review_rating, id)"
        );

        /*
         * 상품 이미지 조인 최적화용 인덱스
         *
         * 사용 조건:
         * LEFT JOIN product_image pi
         * ON pi.product_id = p.id
         * AND pi.status = ?
         * AND pi.image_sequence = 1
         *
         * ProductImage의 imageSequence 필드는 DB에서 image_sequence로 생성될 가능성이 높다.
         */
        createIndexIfNotExists(
                "product_image",
                "idx_product_image_product_status_sequence_deleted",
                "CREATE INDEX idx_product_image_product_status_sequence_deleted " +
                        "ON product_image (product_id, status, image_sequence, is_deleted)"
        );

        /*
         * 상위 카테고리 필터 검색용 인덱스
         *
         * 사용 조건:
         * down_category.up_category_id = ?
         */
        createIndexIfNotExists(
                "down_category",
                "idx_down_category_up_category",
                "CREATE INDEX idx_down_category_up_category " +
                        "ON down_category (up_category_id)"
        );

        System.out.println("-------------------- 상품 검색 성능 개선용 인덱스 생성 확인 완료 --------------------------");
    }

    /*
     * 인덱스가 없을 때만 생성하는 메서드
     *
     * 서버를 여러 번 실행해도 같은 인덱스를 중복 생성하지 않도록
     * information_schema.statistics에서 먼저 존재 여부를 확인한다.
     */
    private void createIndexIfNotExists(String tableName, String indexName, String createIndexSql) {

        Number count = (Number) em.createNativeQuery(
                        "SELECT COUNT(1) " +
                                "FROM information_schema.statistics " +
                                "WHERE table_schema = DATABASE() " +
                                "AND table_name = :tableName " +
                                "AND index_name = :indexName"
                )
                .setParameter("tableName", tableName)
                .setParameter("indexName", indexName)
                .getSingleResult();

        if (count.longValue() > 0) {
            System.out.println("이미 존재하는 인덱스: " + indexName);
            return;
        }

        em.createNativeQuery(createIndexSql).executeUpdate();

        System.out.println("인덱스 생성 완료: " + indexName);
    }
}