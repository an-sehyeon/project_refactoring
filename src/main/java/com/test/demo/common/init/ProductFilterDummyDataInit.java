package com.test.demo.common.init;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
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
public class ProductFilterDummyDataInit implements CommandLineRunner {

    @PersistenceContext
    private EntityManager em;

    // 상품 검색 성능 테스트용 상품 개수
    private static final int TOTAL_PRODUCT_COUNT = 100_000;

    // 한 번에 DB에 반영할 상품 개수
    // 상품 1개마다 Product, ProductImage, Review가 들어가므로 실제 insert는 더 많다.
    private static final int BATCH_SIZE = 1_000;

    // 상품 검색 테스트용 스토어 URL
    private static final String TEST_STORE_URL = "test-store-1";

    @Override
    @Transactional
    public void run(String... args) {

        System.out.println("-------------------- 상품 검색 성능 테스트용 더미데이터 삽입 실행 --------------------------");

        /*
         * 이미 테스트용 스토어에 상품 데이터가 있으면 중복 삽입을 막는다.
         *
         * 주의할 점:
         * Store 엔티티의 필드명은 url이 아니라 storeUrl이다.
         * JPQL에서는 DB 컬럼명 store_url이 아니라 엔티티 필드명 storeUrl을 사용해야 한다.
         */
        Long productCount = em.createQuery(
                "SELECT COUNT(p) FROM Product p WHERE p.store.storeUrl = :storeUrl",
                Long.class
        )
        .setParameter("storeUrl", TEST_STORE_URL)
        .getSingleResult();

        if (productCount > 0) {
            System.out.println("-------------------- 이미 테스트용 상품 데이터가 있어서 삽입 중단 --------------------------");
            System.out.println("현재 테스트용 상품 개수: " + productCount);
            return;
        }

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
         *
         * Seller 생성자는 memberId를 받는 구조이다.
         * Member를 먼저 persist 했기 때문에 member.getId()를 사용할 수 있다.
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
         * 상품 검색 API에서 사용할 테스트 스토어 생성
         *
         * Store 엔티티의 PK 필드명은 storeId이고,
         * URL 필드명은 storeUrl이다.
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
         * 여기서 한 번 flush를 해준다.
         *
         * 이유:
         * member, seller, store, category의 PK 값을 확실하게 확보하기 위해서이다.
         * 특히 Seller, Store는 IDENTITY 전략이므로 DB insert 이후 PK가 확정된다.
         */
        em.flush();

        /*
         * 이후 em.clear()를 하면 위에서 만든 객체들이 영속성 컨텍스트에서 분리된다.
         * 그래서 id 값만 따로 저장해두고, 반복문 안에서는 getReference로 다시 참조해서 사용한다.
         *
         * 중요:
         * Seller 엔티티의 PK getter는 getId()가 아니라 getSellerId()이다.
         * Store 엔티티의 PK getter는 getId()가 아니라 getStoreId()이다.
         */
        Long memberId = member.getId();
        Long sellerId = seller.getSellerId();
        Long storeId = store.getStoreId();

        Long downCategoryId1 = downCategory1.getId();
        Long downCategoryId2 = downCategory2.getId();
        Long downCategoryId3 = downCategory3.getId();
        Long downCategoryId4 = downCategory4.getId();

        /*
         * 기본 데이터 생성이 끝났으므로 영속성 컨텍스트를 비운다.
         * 이후 10만 건 상품 데이터를 넣을 때 메모리 부담을 줄이기 위함이다.
         */
        em.clear();

        long startTime = System.currentTimeMillis();

        /*
         * clear 이후 다시 사용할 참조 변수들
         * batch 단위로 clear가 일어나기 때문에, clear 이후에는 다시 getReference로 가져와야 한다.
         */
        Member memberRef = null;
        Seller sellerRef = null;
        Store storeRef = null;

        DownCategory downCategoryRef1 = null;
        DownCategory downCategoryRef2 = null;
        DownCategory downCategoryRef3 = null;
        DownCategory downCategoryRef4 = null;

        for (int i = 1; i <= TOTAL_PRODUCT_COUNT; i++) {

            /*
             * 첫 번째 반복이거나, 직전에 em.clear()가 실행된 다음 반복이면
             * 연관관계에 사용할 엔티티 참조를 다시 가져온다.
             *
             * i == 1:
             * 처음 시작할 때
             *
             * i % BATCH_SIZE == 1:
             * 1000개 저장 후 clear가 실행된 다음 1001번째,
             * 2001번째, 3001번째 데이터에서 다시 참조를 가져오기 위함이다.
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

            /*
             * 10만 개 상품을 4개 하위 카테고리에 나눠서 넣는다.
             *
             * 이렇게 해두면 나중에 카테고리 필터 검색 성능을 테스트할 수 있다.
             *
             * 예:
             * - 뜨개질 카테고리 검색
             * - 자수 카테고리 검색
             * - 키링 카테고리 검색
             * - 인테리어 카테고리 검색
             */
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
             * 상품 생성
             *
             * 상품명에 카테고리 키워드를 넣어두면 keyword 검색 테스트에도 사용할 수 있다.
             *
             * 예:
             * keyword=뜨개질
             * keyword=자수
             * keyword=키링
             * keyword=인테리어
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
                    .build();

            product.setIsDeleted(false);

            em.persist(product);

            /*
             * 상품 썸네일 이미지 생성
             *
             * 기존 상품 검색 쿼리에서 ProductImage를 조인하고,
             * THUMBNAIL, imageSequence = 1 조건으로 썸네일을 가져오는 구조라면
             * 이미지 데이터도 같이 있어야 검색 결과가 정상적으로 나온다.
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
             * 상품 검색 쿼리에서 AVG(r.rating)으로 평균 평점을 계산한다면
             * 리뷰 데이터도 함께 넣어야 실제 검색 쿼리와 비슷한 환경에서 테스트할 수 있다.
             */
            Review review = Review.builder()
                    .member(memberRef)
                    .product(product)
                    .rating(BigDecimal.valueOf((i % 5) + 1))
                    .content("상품 검색 성능 테스트용 리뷰 " + i)
                    .build();

            review.setIsDeleted(false);

            em.persist(review);

            /*
             * 1000개 상품마다 DB에 반영하고 영속성 컨텍스트를 비운다.
             *
             * 실제로는 상품 1000개마다
             * Product 1000건,
             * ProductImage 1000건,
             * Review 1000건이 들어간다.
             *
             * 즉, batch 1번마다 대략 3000건 insert가 발생한다.
             */
            if (i % BATCH_SIZE == 0) {
                em.flush();
                em.clear();

                System.out.println(i + "개 상품 더미데이터 삽입 완료");
            }
        }

        /*
         * 반복문 종료 후 남아있는 데이터가 있다면 DB에 반영한다.
         * 현재는 100,000이 1,000으로 나누어떨어지지만,
         * 나중에 TOTAL_PRODUCT_COUNT를 바꿀 수도 있으므로 남겨두는 게 안전하다.
         */
        em.flush();
        em.clear();

        long endTime = System.currentTimeMillis();

        System.out.println("-------------------- 상품 검색 성능 테스트용 더미데이터 삽입 완료 --------------------------");
        System.out.println("삽입 상품 개수: " + TOTAL_PRODUCT_COUNT);
        System.out.println("삽입 이미지 개수: " + TOTAL_PRODUCT_COUNT);
        System.out.println("삽입 리뷰 개수: " + TOTAL_PRODUCT_COUNT);
        System.out.println("전체 예상 INSERT 수: " + (TOTAL_PRODUCT_COUNT * 3) + "건 이상");
        System.out.println("걸린 시간: " + (endTime - startTime) + "ms");
        System.out.println("걸린 시간: " + ((endTime - startTime) / 1000.0) + "초");
    }
}