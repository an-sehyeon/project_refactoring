package com.test.demo.common.init;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.test.demo.common.constants.ImageStatusEnum;
import com.test.demo.domains.entity.DownCategory;
import com.test.demo.domains.entity.Member;
import com.test.demo.domains.entity.Product;
import com.test.demo.domains.entity.ProductImage;
import com.test.demo.domains.entity.Review;
import com.test.demo.domains.entity.Seller;
import com.test.demo.domains.entity.Store;
import com.test.demo.domains.entity.UpCategory;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Component
@Order(2)
public class ProductFilterDummyDataInit implements CommandLineRunner {

    @PersistenceContext
    private EntityManager em;

    // 상품 검색 성능 테스트용 상품 개수
    private static final int TOTAL_PRODUCT_COUNT = 100_000;

    // 한 번에 DB에 반영할 상품 개수
    private static final int BATCH_SIZE = 1_000;

    // 상품 검색 테스트용 스토어 URL
    private static final String TEST_STORE_URL = "test-store-1";

    @Override
    @Transactional
    public void run(String... args) {

        System.out.println("-------------------- 상품 검색 성능 테스트용 더미데이터 확인 시작 --------------------------");

        /*
         * 테스트용 스토어에 이미 상품 데이터가 있는지 확인한다.
         *
         * 기존 개선 전 코드로 이미 10만 건 더미데이터를 넣은 상태라면,
         * 여기서 productCount가 0보다 크게 나온다.
         */
        Long productCount = em.createQuery(
                "SELECT COUNT(p) FROM Product p WHERE p.store.storeUrl = :storeUrl",
                Long.class
        )
        .setParameter("storeUrl", TEST_STORE_URL)
        .getSingleResult();

        /*
         * 이미 상품 데이터가 있으면 더미데이터를 다시 넣지 않는다.
         *
         * 대신 새로 추가된 product.review_rating 컬럼만 채운다.
         * 이렇게 하면 기존 10만 건 데이터를 그대로 재사용할 수 있다.
         */
        if (productCount > 0) {
            System.out.println("-------------------- 이미 테스트용 상품 데이터가 존재합니다 --------------------------");
            System.out.println("현재 테스트용 상품 개수: " + productCount);

            backfillReviewRatingIfNeeded();

            System.out.println("-------------------- 더미데이터 추가 삽입 없이 종료 --------------------------");
            return;
        }

        System.out.println("-------------------- 테스트용 상품 데이터가 없어서 신규 더미데이터 삽입 시작 --------------------------");

        /*
         * 리뷰 작성자로 사용할 테스트 회원 생성
         */
        Member member = Member.builder()
                .email("test@test.com")
                .name("테스트")
                .password("test1234!")
                .phone("010-1111-1111")
                .registrationNumber("000000-1")
                .build();

        em.persist(member);

        /*
         * 테스트용 판매자 생성
         */
        Seller seller = new Seller(
                member.getId(),
                "110123456789",
                "신한은행",
                "테스트 판매자입니다.",
                1
        );

        em.persist(seller);

        /*
         * 상품 검색 API에서 storeUrl로 조회할 테스트 스토어 생성
         */
        Store store = new Store(
                seller,
                "https://dummy-image.com/store-logo.png",
                "테스트 스토어",
                "상품 검색 테스트용 스토어입니다.",
                TEST_STORE_URL
        );

        em.persist(store);

        /*
         * 상위 카테고리 생성
         */
        UpCategory upCategory1 = UpCategory.builder()
                .name("수공예")
                .build();

        UpCategory upCategory2 = UpCategory.builder()
                .name("소품")
                .build();

        em.persist(upCategory1);
        em.persist(upCategory2);

        /*
         * 하위 카테고리 생성
         */
        DownCategory downCategory1 = DownCategory.builder()
                .name("뜨개질")
                .upCategory(upCategory1)
                .build();

        DownCategory downCategory2 = DownCategory.builder()
                .name("자수")
                .upCategory(upCategory1)
                .build();

        DownCategory downCategory3 = DownCategory.builder()
                .name("키링")
                .upCategory(upCategory2)
                .build();

        DownCategory downCategory4 = DownCategory.builder()
                .name("인테리어")
                .upCategory(upCategory2)
                .build();

        em.persist(downCategory1);
        em.persist(downCategory2);
        em.persist(downCategory3);
        em.persist(downCategory4);

        /*
         * 기본 데이터의 PK 값을 확보하기 위해 flush 한다.
         */
        em.flush();

        Long memberId = member.getId();
        Long sellerId = seller.getSellerId();
        Long storeId = store.getStoreId();

        Long downCategoryId1 = downCategory1.getId();
        Long downCategoryId2 = downCategory2.getId();
        Long downCategoryId3 = downCategory3.getId();
        Long downCategoryId4 = downCategory4.getId();

        /*
         * 이후 10만 건 상품 데이터를 넣기 전에 영속성 컨텍스트를 비운다.
         */
        em.clear();

        long startTime = System.currentTimeMillis();

        Member memberRef = null;
        Seller sellerRef = null;
        Store storeRef = null;

        DownCategory downCategoryRef1 = null;
        DownCategory downCategoryRef2 = null;
        DownCategory downCategoryRef3 = null;
        DownCategory downCategoryRef4 = null;

        for (int i = 1; i <= TOTAL_PRODUCT_COUNT; i++) {

            /*
             * batch 단위로 clear가 실행되므로,
             * clear 이후에는 연관관계에 사용할 참조 엔티티를 다시 가져온다.
             */
            if (i == 1 || i % BATCH_SIZE == 1) {
                memberRef = em.getReference(Member.class, memberId);
                sellerRef = em.getReference(Seller.class, sellerId);
                storeRef = em.getReference(Store.class, storeId);

                downCategoryRef1 = em.getReference(DownCategory.class, downCategoryId1);
                downCategoryRef2 = em.getReference(DownCategory.class, downCategoryId2);
                downCategoryRef3 = em.getReference(DownCategory.class, downCategoryId3);
                downCategoryRef4 = em.getReference(DownCategory.class, downCategoryId4);
            }

            DownCategory selectedDownCategory;
            String categoryKeyword;

            int categoryIndex = i % 4;

            if (categoryIndex == 1) {
                selectedDownCategory = downCategoryRef1;
                categoryKeyword = "뜨개질";
            } else if (categoryIndex == 2) {
                selectedDownCategory = downCategoryRef2;
                categoryKeyword = "자수";
            } else if (categoryIndex == 3) {
                selectedDownCategory = downCategoryRef3;
                categoryKeyword = "키링";
            } else {
                selectedDownCategory = downCategoryRef4;
                categoryKeyword = "인테리어";
            }

            /*
             * 상품 1개당 리뷰 1개를 생성할 것이므로,
             * 이 rating 값이 곧 해당 상품의 평균 평점이 된다.
             */
            BigDecimal rating = BigDecimal.valueOf((i % 5) + 1);

            /*
             * 상품 생성
             *
             * 개선 후 코드에서는 reviewRating 컬럼이 추가되었기 때문에
             * 신규로 더미데이터를 생성하는 경우에는 여기서 바로 값을 넣는다.
             */
            Product product = Product.builder()
                    .seller(sellerRef)
                    .store(storeRef)
                    .downCategory(selectedDownCategory)
                    .name(categoryKeyword + " 테스트 상품 " + i)
                    .price(10_000 + (i % 50_000))
                    .detail("상품 검색 성능 테스트용 더미 상품입니다. 번호: " + i)
                    .stock(100)
                    .saleCount(i % 1_000)
                    .viewCount(i % 10_000)
                    .isFlagship(i <= 10)
                    .reviewRating(rating.doubleValue())
                    .build();

            product.setIsDeleted(false);

            em.persist(product);

            /*
             * 상품 썸네일 이미지 생성
             */
            ProductImage thumbnail = ProductImage.builder()
                    .product(product)
                    .url("https://dummy-image.com/product-" + i + ".png")
                    .imageSequence(1)
                    .status(ImageStatusEnum.THUMBNAIL)
                    .build();

            thumbnail.setIsDeleted(false);

            em.persist(thumbnail);

            /*
             * 리뷰 생성
             *
             * 상품 1개당 리뷰 1개이므로,
             * review.rating 값과 product.reviewRating 값이 같다.
             */
            Review review = Review.builder()
                    .member(memberRef)
                    .product(product)
                    .rating(rating)
                    .content("상품 검색 성능 테스트용 리뷰 " + i)
                    .build();

            review.setIsDeleted(false);

            em.persist(review);

            /*
             * 1000개 상품마다 DB에 반영하고 영속성 컨텍스트를 비운다.
             */
            if (i % BATCH_SIZE == 0) {
                em.flush();
                em.clear();

                System.out.println(i + "개 상품 더미데이터 삽입 완료");
            }
        }

        /*
         * 반복문 종료 후 남아있는 데이터가 있다면 DB에 반영한다.
         */
        em.flush();
        em.clear();

        long endTime = System.currentTimeMillis();

        System.out.println("-------------------- 상품 검색 성능 테스트용 더미데이터 삽입 완료 --------------------------");
        System.out.println("삽입 상품 개수: " + TOTAL_PRODUCT_COUNT);
        System.out.println("삽입 이미지 개수: " + TOTAL_PRODUCT_COUNT);
        System.out.println("삽입 리뷰 개수: " + TOTAL_PRODUCT_COUNT);
        System.out.println("상품 review_rating 컬럼 값도 함께 세팅 완료");
        System.out.println("전체 예상 INSERT 수: " + (TOTAL_PRODUCT_COUNT * 3) + "건 이상");
        System.out.println("걸린 시간: " + (endTime - startTime) + "ms");
        System.out.println("걸린 시간: " + ((endTime - startTime) / 1000.0) + "초");
    }

    /*
     * 기존 더미데이터가 이미 있는 경우,
     * 새로 추가된 product.review_rating 컬럼만 채우는 메서드
     *
     * 사용 목적:
     * - 개선 전 코드로 생성한 상품 10만 건, 리뷰 10만 건을 그대로 재사용한다.
     * - DB를 삭제하고 다시 더미데이터를 넣는 시간을 줄인다.
     * - review_rating 값이 비어 있거나 0인 상품만 대상으로 업데이트한다.
     *
     * 현재 더미데이터는 상품 1개당 리뷰 1개 구조이므로,
     * AVG(rating)을 계산해도 결과는 해당 리뷰 1개의 rating 값과 같다.
     */
    private void backfillReviewRatingIfNeeded() {

        System.out.println("-------------------- 기존 상품 데이터 review_rating 보정 확인 시작 --------------------------");

        /*
         * review_rating이 아직 채워지지 않은 상품 개수를 확인한다.
         *
         * 조건:
         * - test-store-1 스토어 상품만 대상
         * - 삭제되지 않은 상품만 대상
         * - review_rating이 NULL 또는 0인 상품만 대상
         *
         * 주의:
         * 현재 더미데이터의 리뷰 평점은 1~5점이므로,
         * 정상적으로 보정된 상품의 review_rating은 0이 될 수 없다.
         * 따라서 0인 상품은 아직 보정되지 않은 상품으로 봐도 된다.
         */
        Number targetCount = (Number) em.createNativeQuery(
                "SELECT COUNT(1) " +
                "FROM product p " +
                "JOIN store st ON p.store_id = st.store_id " +
                "WHERE st.store_url = :storeUrl " +
                "AND p.is_deleted = 0 " +
                "AND (p.review_rating IS NULL OR p.review_rating = 0)"
        )
        .setParameter("storeUrl", TEST_STORE_URL)
        .getSingleResult();

        if (targetCount.longValue() == 0) {
            System.out.println("-------------------- review_rating 보정 대상 상품이 없습니다 --------------------------");
            return;
        }

        System.out.println("review_rating 보정 대상 상품 개수: " + targetCount.longValue());

        long startTime = System.currentTimeMillis();

        /*
         * 기존 리뷰 테이블의 rating 평균값을 product.review_rating에 넣는다.
         *
         * 현재 더미데이터는 상품 1개당 리뷰 1개이므로,
         * AVG(r.rating)은 사실상 해당 리뷰의 rating 값과 같다.
         *
         * 그래도 AVG를 사용한 이유:
         * - 기존 개선 전 쿼리의 의미와 동일하게 맞추기 위해서
         * - 나중에 상품당 리뷰가 여러 개가 되더라도 같은 로직을 사용할 수 있게 하기 위해서
         */
        int updatedCount = em.createNativeQuery(
                "UPDATE product p " +
                "JOIN store st ON p.store_id = st.store_id " +
                "LEFT JOIN ( " +
                "    SELECT r.product_id, AVG(r.rating) AS avg_rating " +
                "    FROM review r " +
                "    WHERE r.is_deleted = 0 " +
                "    GROUP BY r.product_id " +
                ") review_avg ON p.id = review_avg.product_id " +
                "SET p.review_rating = COALESCE(review_avg.avg_rating, 0) " +
                "WHERE st.store_url = :storeUrl " +
                "AND p.is_deleted = 0 " +
                "AND (p.review_rating IS NULL OR p.review_rating = 0)"
        )
        .setParameter("storeUrl", TEST_STORE_URL)
        .executeUpdate();

        long endTime = System.currentTimeMillis();

        System.out.println("-------------------- 기존 상품 데이터 review_rating 보정 완료 --------------------------");
        System.out.println("review_rating 업데이트 상품 개수: " + updatedCount);
        System.out.println("걸린 시간: " + (endTime - startTime) + "ms");
        System.out.println("걸린 시간: " + ((endTime - startTime) / 1000.0) + "초");
    }
}