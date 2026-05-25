package com.test.demo.domains.repository;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.test.demo.domains.entity.SellerSettlement;


public interface SellerProductSettlementRepository extends JpaRepository<SellerSettlement, Long> {

    @Query(value = """
            SELECT
                DATE_FORMAT(s.updated_at, '%Y-%m-%d %H:%i:%s') AS updatedAtKey,
                s.updated_at                                   AS updatedAt,
                s.status                                       AS settlementStatus
            FROM seller_settlement s
            WHERE s.seller_id = :sellerId
            ORDER BY s.updated_at ASC
            """, nativeQuery = true)
    List<SellerSettlementRow> findAllMetaBySellerId(@Param("sellerId") Long sellerId);

    interface SellerSettlementRow {
        String getUpdatedAtKey();   
        Timestamp getUpdatedAt();   
        Integer getSettlementStatus();
    }
}

