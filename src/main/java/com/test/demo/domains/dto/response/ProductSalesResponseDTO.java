package com.test.demo.domains.dto.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
* 상품 일별 매출 응답 DTO
* - ymd: 매출 발생 날짜
* - amt: 해당 날짜의 총 매출 금액
*/
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class ProductSalesResponseDTO {
	private String updatedAtKey;
	private String name;			// 예금주명
	private Integer settlementStatus;		// 정산상태
	private LocalDateTime updateAt;		// 판매자 정산테이블의 최근 수정일
    private String ymd;   // 매출 날짜 (YYYY-MM-DD)
    private Integer amt;  // 매출 금액

}





	
    
    
    