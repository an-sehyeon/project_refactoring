//package com.test.demo.common.init;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//import com.test.demo.domains.entity.OrderDetail;
//import com.test.demo.domains.entity.OrderInfo;
//import com.test.demo.domains.entity.Product;
//import com.test.demo.domains.entity.Seller;
//import com.test.demo.domains.entity.SellerSettlement;
//import com.test.demo.domains.entity.Store;
//import com.test.demo.domains.repository.OrderInfoRepository;
//import com.test.demo.domains.repository.ProductRepository;
//import com.test.demo.domains.repository.SellerRepository;
//import com.test.demo.domains.repository.SellerSettlementRepository;
//import com.test.demo.domains.repository.StoreRepository;
//
//import jakarta.transaction.Transactional;
//import lombok.RequiredArgsConstructor;
//
//@Component
//@RequiredArgsConstructor
//public class DummyDataInit implements CommandLineRunner{
//
//
//	
//	private final SellerRepository sellerRepository;
//	private final StoreRepository storeRepository;
//	private final ProductRepository productRepository;
//	private final OrderInfoRepository orderInfoRepository;
//	private final SellerSettlementRepository sellerSettlementReopository;
//
//
//	@Override
//	@Transactional
//	public void run(String...args) {
//		System.out.println("--------------------더미데이티 삽임 실행--------------------------");
//		Seller seller = new Seller(
//				1L,
//				"111-1111-1234",
//				"신한은행",
//				"테스트 판매자 소개",	
//				1
//			);
//			sellerRepository.save(seller);
//			
//		List<Store> stores = new ArrayList<Store>();
//		
//		for(int i = 1; i <= 10; i++) {
//			Store store = new Store(
//					seller,
//					"logo-" + i + ".png",
//					"테스트 스토어" + i,
//					"테스트 스토어 상세 설명 " + i,
//					"test-store" + i
//				);
//			stores.add(store);
//		}
//		storeRepository.saveAll(stores);
//	
//	
//	List<Product> products = new ArrayList<Product>();
//	
//	for(int i = 1; i <= 10; i++) {
//		Store store = stores.get(i - 1);
//		
//		Product product = new Product(
//				store,
//				1L,
//				1L,
//				"테스트 상품" + i,
//				10000 + (i * 1000L),
//				"테스트 상품 상세 설명" + i,
//				100L
//			);
//		products.add(product);
//	}
//	
//	productRepository.saveAll(products);
//	
//	
//	List<OrderInfo> orders = new ArrayList<>();
//	
//	for(int i = 1; i <= 10; i++) {
//		Product product = products.get(i-1);
//		
//		Long orderCnt = (long) i;
//		Long orderPrice = product.getPrice() * orderCnt;
//		
//		OrderInfo orderInfo = new OrderInfo(
//					1L,
//					1L,
//					"ORDER-NO-" + i,
//					"주문자" + i,
//					"010-1111-111" + String.format("%04d",i),
//					"ORDER_OK",
//					orderPrice
//				); 
//		OrderDetail orderDetail = new OrderDetail(
//					product, 
//					orderCnt, 
//					orderPrice, 
//					"ORDER_OK"
//				);
//		orderInfo.addOrderDetail(orderDetail);
//		
//		orders.add(orderInfo);
//	}
//	
//	orderInfoRepository.saveAllAndFlush(orders);
//	
//	List<SellerSettlement> settlements = new ArrayList<SellerSettlement>();
//	
//	for(int i = 1; i <= 10; i++) {
//		SellerSettlement settlement = new SellerSettlement(
//						seller, 
//						50000 + (i * 10000), 
//						1
//					);
//		settlements.add(settlement);
//	}
//	
//	sellerSettlementReopository.saveAllAndFlush(settlements);
//		
//	}
//}