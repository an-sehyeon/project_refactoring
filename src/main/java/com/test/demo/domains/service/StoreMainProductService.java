package com.test.demo.domains.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.test.demo.domains.dto.request.ProductFilterRequestDTO;
import com.test.demo.domains.dto.response.ProductResponseDTO;
import com.test.demo.domains.repository.ProductQueryRepository;
import com.test.demo.domains.vo.ProductVO;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StopWatch;

/**
 * 구매자 스토어 메인 - 상품 조회 Service 구현체
 * - Repository는 VO로만 반환, Service는 VO→DTO 변환 책임
 */

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StoreMainProductService {
	
	private final ProductQueryRepository productQueryRepository;

    /**
     * 필터/검색 조회
     */
    public List<ProductResponseDTO> getFilteredProductsByStore(String storeUrl, ProductFilterRequestDTO filterDTO) {
        log.info("스토어 필터 상품 조회 Service 실행, storeUrl={}, filter={}", storeUrl, filterDTO);

        StopWatch stopWatch = new StopWatch();
        
        stopWatch.start();
        
        List<ProductVO> vos = productQueryRepository.findProductsByFilter(storeUrl, filterDTO);
        
        stopWatch.stop();
        
        log.info("상품 검색 쿼리 조회 시간 : {}ms", stopWatch.getTotalTimeMillis());
        log.info("조회된 상품 개수 : {}", vos.size());
        
        return vos.stream().map(ProductResponseDTO::from).toList();
    }

}
