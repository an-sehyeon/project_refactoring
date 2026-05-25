package com.test.demo.domains.service;

import com.test.demo.domains.dto.response.ProductSalesResponseDTO;
import com.test.demo.domains.repository.SellerProductSettlementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SellerProductSettlementService {

    private final SellerProductSettlementRepository sellerProductSettlementRepository;

    public List<ProductSalesResponseDTO> findDailyProductSalesWithSettlement(String storeUrl) {

        SellerProductSettlementRepository.StoreKeyRow storeKey =
                sellerProductSettlementRepository.findStoreKeyByStoreUrl(storeUrl);

        List<SellerProductSettlementRepository.DailyProductSalesRow> dailySalesRows =
                sellerProductSettlementRepository.findDailyProductSalesByStoreUrl(storeUrl);

        List<SellerProductSettlementRepository.SellerSettlementRow> settlementRows =
                sellerProductSettlementRepository.findAllMetaBySellerId(storeKey.getSellerId());

        SellerProductSettlementRepository.SellerSettlementRow latestSettlement = null;

        if (settlementRows != null && !settlementRows.isEmpty()) {
            latestSettlement = settlementRows.get(settlementRows.size() - 1);
        }

        List<ProductSalesResponseDTO> result = new ArrayList<>();

        for (SellerProductSettlementRepository.DailyProductSalesRow dailySales : dailySalesRows) {

            ProductSalesResponseDTO dto = ProductSalesResponseDTO.builder()
                    .updatedAtKey(getUpdatedAtKey(latestSettlement))
                    .name(getName(latestSettlement))
                    .settlementStatus(getSettlementStatus(latestSettlement))
                    .updateAt(getUpdateAt(latestSettlement))
                    .ymd(dailySales.getYmd())
                    .amt(toInteger(dailySales.getAmt()))
                    .build();

            result.add(dto);
        }

        return result;
    }

    private String getUpdatedAtKey(SellerProductSettlementRepository.SellerSettlementRow latestSettlement) {
        if (latestSettlement == null) {
            return null;
        }

        return latestSettlement.getUpdatedAtKey();
    }

    private String getName(SellerProductSettlementRepository.SellerSettlementRow latestSettlement) {
        if (latestSettlement == null) {
            return null;
        }

        return latestSettlement.getName();
    }

    private Integer getSettlementStatus(SellerProductSettlementRepository.SellerSettlementRow latestSettlement) {
        if (latestSettlement == null) {
            return null;
        }

        return latestSettlement.getSettlementStatus();
    }

    private LocalDateTime getUpdateAt(SellerProductSettlementRepository.SellerSettlementRow latestSettlement) {
        if (latestSettlement == null) {
            return null;
        }

        return toLocalDateTime(latestSettlement.getUpdatedAt());
    }

    private LocalDateTime toLocalDateTime(Timestamp timestamp) {
        if (timestamp == null) {
            return null;
        }

        return timestamp.toLocalDateTime();
    }

    private Integer toInteger(Number number) {
        if (number == null) {
            return null;
        }

        return number.intValue();
    }
}