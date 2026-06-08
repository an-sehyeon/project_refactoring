//package com.test.demo.common.init;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//import com.test.demo.domains.entity.DownCategory;
//import com.test.demo.domains.entity.OrderDetail;
//import com.test.demo.domains.entity.OrderInfo;
//import com.test.demo.domains.entity.Product;
//import com.test.demo.domains.entity.Seller;
//import com.test.demo.domains.entity.SellerSettlement;
//import com.test.demo.domains.entity.Store;
//import com.test.demo.domains.entity.UpCategory;
//import com.test.demo.domains.repository.OrderInfoRepository;
//import com.test.demo.domains.repository.ProductRepository;
//import com.test.demo.domains.repository.SellerRepository;
//import com.test.demo.domains.repository.SellerSettlementRepository;
//import com.test.demo.domains.repository.StoreRepository;
//
//import jakarta.persistence.EntityManager;
//import jakarta.persistence.PersistenceContext;
//import jakarta.transaction.Transactional;
//import lombok.RequiredArgsConstructor;
//
//@Component
//@RequiredArgsConstructor
//public class DummyDataInit implements CommandLineRunner {
//
//    private final SellerRepository sellerRepository;
//    private final StoreRepository storeRepository;
//    private final ProductRepository productRepository;
//    private final OrderInfoRepository orderInfoRepository;
//    private final SellerSettlementRepository sellerSettlementReopository;
//
//    @PersistenceContext
//    private EntityManager em;
//
//    @Override
//    @Transactional
//    public void run(String... args) {
//        System.out.println("-------------------- 상품 매출 필요 더미데이터 삽입 실행--------------------------");
//
//        if (orderInfoRepository.count() > 0 || sellerSettlementReopository.count() > 0) {
//            System.out.println("--------------------이미 상품매출 더미데이터가 있어서 삽입 중단--------------------------");
//            return;
//        }
//
//        Seller seller = new Seller(
//                1L,
//                "111-1111-1234",
//                "신한은행",
//                "테스트 판매자 소개",
//                1
//        );
//
//        sellerRepository.save(seller);
//
//        UpCategory upCategory = UpCategory.builder()
//                .name("상품매출 테스트 상위카테고리")
//                .build();
//
//        em.persist(upCategory);
//
//        DownCategory downCategory = DownCategory.builder()
//                .name("상품매출 테스트 하위카테고리")
//                .upCategory(upCategory)
//                .build();
//
//        em.persist(downCategory);
//
//        List<Store> stores = new ArrayList<>();
//
//        for (int i = 1; i <= 10; i++) {
//            Store store = new Store(
//                    seller,
//                    "sales-logo-" + i + ".png",
//                    "매출 테스트 스토어" + i,
//                    "매출 테스트 스토어 상세 설명 " + i,
//                    "sales-store-" + i
//            );
//
//            stores.add(store);
//        }
//
//        storeRepository.saveAll(stores);
//
//        List<Product> products = new ArrayList<>();
//
//        for (int i = 1; i <= 10; i++) {
//            Store store = stores.get(i - 1);
//
//            Product product = Product.builder()
//                    .seller(seller)
//                    .store(store)
//                    .downCategory(downCategory)
//                    .name("매출 테스트 상품" + i)
//                    .price(10000 + (i * 1000))
//                    .detail("매출 테스트 상품 상세 설명" + i)
//                    .stock(100)
//                    .saleCount(i * 3)
//                    .viewCount(i * 10)
//                    .isFlagship(i == 1)
//                    .build();
//
//            product.setIsDeleted(false);
//
//            products.add(product);
//        }
//
//        productRepository.saveAll(products);
//
//        List<OrderInfo> orders = new ArrayList<>();
//
//        for (int i = 1; i <= 10; i++) {
//            Product product = products.get(i - 1);
//
//            Long orderCnt = (long) i;
//            Long orderPrice = product.getPrice().longValue() * orderCnt;
//
//            OrderInfo orderInfo = new OrderInfo(
//                    1L,
//                    1L,
//                    "ORDER-NO-" + i,
//                    "주문자" + i,
//                    "010-1111-" + String.format("%04d", i),
//                    "ORDER_OK",
//                    orderPrice
//            );
//
//            OrderDetail orderDetail = new OrderDetail(
//                    product,
//                    orderCnt,
//                    orderPrice,
//                    "ORDER_OK"
//            );
//
//            orderInfo.addOrderDetail(orderDetail);
//
//            orders.add(orderInfo);
//        }
//
//        orderInfoRepository.saveAllAndFlush(orders);
//
//        List<SellerSettlement> settlements = new ArrayList<>();
//
//        for (int i = 1; i <= 10; i++) {
//            SellerSettlement settlement = new SellerSettlement(
//                    seller,
//                    50000 + (i * 10000),
//                    1
//            );
//
//            settlements.add(settlement);
//        }
//
//        sellerSettlementReopository.saveAllAndFlush(settlements);
//
//        System.out.println("--------------------상품매출 더미데이터 삽입 완료--------------------------");
//    }
//}