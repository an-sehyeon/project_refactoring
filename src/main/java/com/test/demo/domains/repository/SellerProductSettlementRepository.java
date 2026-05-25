package com.test.demo.domains.repository;

import com.test.demo.domains.entity.SellerSettlement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.sql.Timestamp;
import java.util.List;

public interface SellerProductSettlementRepository extends JpaRepository<SellerSettlement, Integer> {

    /*
     * storeUrl로 store_id와 seller_id를 먼저 조회할 때 사용
     */
    interface StoreKeyRow {
        Long getStoreId();
        Long getSellerId();
    }

    interface DailyProductSalesRow {
        String getYmd();
        Number getAmt();
    }

    interface SellerSettlementRow {
        String getUpdatedAtKey();
        Timestamp getUpdatedAt();
        Integer getSettlementStatus();
		String getName();
    }

    /*
     * storeUrl로 store_id와 seller_id를 조회
     *
     * service 흐름:
     * Controller에서 storeUrl을 받음
     * 이 메서드로 store_id, seller_id 조회
     * seller_id로 seller_settlement 조회
     */
    @Query(value = """
            SELECT
                s.store_id  AS storeId,
                s.seller_id AS sellerId
            FROM store s
            WHERE s.store_url = :storeUrl
            """, nativeQuery = true)
    StoreKeyRow findStoreKeyByStoreUrl(@Param("storeUrl") String storeUrl);

    /*
     * 기존 레거시 MyBatis 상품 매출 SQL을 MySQL 문법으로 바꾼 JPA nativeQuery
     */
    @Query(value = """
            SELECT
                DATE_FORMAT(oi.order_date, '%Y-%m-%d') AS ymd,
                CAST(IFNULL(SUM(od.order_price), 0) AS SIGNED) AS amt
            FROM order_info oi
            JOIN order_detail od
                ON oi.order_id = od.order_info_id
            JOIN product p
                ON od.product_id = p.product_id
            JOIN store s
                ON s.store_id = p.store_id
            WHERE s.store_url = :storeUrl
              AND oi.order_status = 'ORDER_OK'
            GROUP BY DATE_FORMAT(oi.order_date, '%Y-%m-%d')
            ORDER BY ymd ASC
            """, nativeQuery = true)
    List<DailyProductSalesRow> findDailyProductSalesByStoreUrl(@Param("storeUrl") String storeUrl);
    
    
    /*
     * 기존 Boot 쪽 seller_settlement 조회 SQL
     */
    @Query(value = """
            SELECT
                DATE_FORMAT(ss.updated_at, '%Y-%m-%d %H:%i:%s') AS updatedAtKey,
                s.profile_info                                  AS name,
                ss.updated_at                                   AS updatedAt,
                ss.status                                       AS settlementStatus
            FROM seller_settlement ss
            JOIN seller s
                ON ss.seller_id = s.seller_id
            WHERE ss.seller_id = :sellerId
            ORDER BY ss.updated_at ASC
            """, nativeQuery = true)
    List<SellerSettlementRow> findAllMetaBySellerId(@Param("sellerId") Long sellerId);
}