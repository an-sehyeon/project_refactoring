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

    @Override
    @Transactional
    public void run(String... args) {
    	System.out.println("-------------------- 상품 검색 필요 더미데이터 삽입 실행--------------------------");

        Long productCount = em.createQuery(
                "SELECT COUNT(p) FROM Product p",
                Long.class
        ).getSingleResult();

//        if (productCount > 0) {
//        	System.out.println("--------------------이미 더미데이터가 있어서 삽입 중단--------------------------");
//            return;
//        }

        Member member = Member.builder()
                .email("test@test.com")
                .name("테스트")
                .password("test1234!")
                .phone("010-1111-1111")
                .registrationNumber("000000-1")
                .build();

        em.persist(member);

        Seller seller = new Seller(
                member.getId(),
                "110123456789",
                "신한은행",
                "테스트 판매자입니다.",
                1
        );

        em.persist(seller);

        Store store = new Store(
                seller,
                "https://dummy-image.com/store-logo.png",
                "테스트 스토어",
                "상품 검색 테스트용 스토어입니다.",
                "test-store-1"
        );

        em.persist(store);

        UpCategory upCategory1 = UpCategory.builder()
                .name("수공예")
                .build();

        UpCategory upCategory2 = UpCategory.builder()
                .name("소품")
                .build();

        em.persist(upCategory1);
        em.persist(upCategory2);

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

        for (int i = 1; i <= 10; i++) {

            DownCategory selectedDownCategory;

            if (i <= 3) {
                selectedDownCategory = downCategory1;
            } else if (i <= 5) {
                selectedDownCategory = downCategory2;
            } else if (i <= 8) {
                selectedDownCategory = downCategory3;
            } else {
                selectedDownCategory = downCategory4;
            }

            Product product = Product.builder()
                    .seller(seller)
                    .store(store)
                    .downCategory(selectedDownCategory)
                    .name("테스트 상품 " + i)
                    .price(10000 + (i * 1000))
                    .detail("상품 검색 테스트용 더미 상품입니다. 번호: " + i)
                    .stock(100)
                    .saleCount(i * 3)
                    .viewCount(i * 10)
                    .isFlagship(i == 1)
                    .build();

            product.setIsDeleted(false);

            em.persist(product);

            ProductImage thumbnail = ProductImage.builder()
                    .product(product)
                    .url("https://dummy-image.com/product-" + i + ".png")
                    .imageSequence(1)
                    .status(ImageStatusEnum.THUMBNAIL)
                    .build();

            thumbnail.setIsDeleted(false);

            em.persist(thumbnail);

            Review review = Review.builder()
                    .member(member)
                    .product(product)
                    .rating(BigDecimal.valueOf((i % 5) + 1))
                    .content("테스트 리뷰 " + i)
                    .build();

            review.setIsDeleted(false);

            em.persist(review);
        }
    }
}