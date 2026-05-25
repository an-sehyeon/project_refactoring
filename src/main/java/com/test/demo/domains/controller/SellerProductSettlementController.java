package com.test.demo.domains.controller;

import com.test.demo.domains.dto.response.ProductSalesResponseDTO;
import com.test.demo.domains.service.SellerProductSettlementService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class SellerProductSettlementController {

    private final SellerProductSettlementService sellerProductSettlementService;

    /*
     * 상품 일별 매출 + 판매자 정산 정보 조회 API
     * 요청 예시
     * GET /api/daily-sales?storeUrl=test-store-1
     * 
     * 응답 형태
     * [
		    {
		        "updatedAtKey": "2026-05-25 11:20:07",
		        "name": "테스트 판매자 소개",
		        "settlementStatus": 1,
		        "updateAt": "2026-05-25T11:20:07.952245",
		        "ymd": "2026-05-25",
		        "amt": 11000
		    }
		]
     */
    @GetMapping("/daily-sales")
    public List<ProductSalesResponseDTO> getDailyProductSalesWithSettlement(
            @RequestParam("storeUrl") String storeUrl
    ) {
        return sellerProductSettlementService.findDailyProductSalesWithSettlement(storeUrl);
    }
}