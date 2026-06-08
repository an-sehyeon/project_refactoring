package com.test.demo.domains.controller;

import java.util.List;
import org.springframework.util.StopWatch;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.test.demo.common.ApiResponse;
import com.test.demo.common.ResponseCode;
import com.test.demo.domains.dto.request.ProductFilterRequestDTO;
import com.test.demo.domains.dto.response.ProductResponseDTO;
import com.test.demo.domains.service.StoreMainProductService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class ProductFilterController {
	
	private final StoreMainProductService storeMainProductService;
	
	/**
     * 특정 스토어의 전체상품 조회 (필터링/검색 포함)
     * @param storeUrl 스토어 URL
     * @param filterDTO 필터링/검색 조건
     * @return 상품 리스트
     */
	
	
	/**
	 * 상품 검색 / 필터 조회 API
	 *
	 * 테스트 주소:
	 * GET http://localhost:8080/api/{storeUrl}/products
	 *
	 * 테스트 예시:
	 * GET http://localhost:8080/api/test-store-1/products
	 * GET http://localhost:8080/api/test-store-1/products?keyword=테스트
	 * GET http://localhost:8080/api/test-store-1/products?categoryType=ucategory&categoryId=1
	 * GET http://localhost:8080/api/test-store-1/products?categoryType=dcategory&categoryId=1
	 * GET http://localhost:8080/api/test-store-1/products?sort=price_low
	 *
	 * 응답 형식:
	 * ApiResponse<List<ProductResponseDTO>>
	 */
    @GetMapping("/{storeUrl}/products")
    public ApiResponse<List<ProductResponseDTO>> getAllProductsByStore(
            @PathVariable("storeUrl") String storeUrl,
            @ModelAttribute ProductFilterRequestDTO filterDTO
    ) {
        log.info("스토어 전체상품 조회 API 호출, storeUrl={}, filter={}", storeUrl, filterDTO);
        
        StopWatch stopWatch = new StopWatch();
        
        stopWatch.start();

        List<ProductResponseDTO> products = storeMainProductService.getFilteredProductsByStore(storeUrl, filterDTO);
        
        stopWatch.stop();
        
        log.info("상품 검색 API 호출 시간 : {}ms", stopWatch.getTotalTimeMillis());
        log.info("검색 조건 : {}", filterDTO);

        if (products == null || products.isEmpty()) {
            return new ApiResponse<>(ResponseCode.STORE_ALL_PRODUCTS_NOT_FOUND, null);
        }
        return new ApiResponse<>(ResponseCode.STORE_ALL_PRODUCTS_FOUND, products);
    }

}
