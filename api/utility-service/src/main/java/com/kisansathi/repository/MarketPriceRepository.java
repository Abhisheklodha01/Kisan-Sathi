package com.kisansathi.repository;

import com.kisansathi.entity.MarketPrice;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MarketPriceRepository extends JpaRepository<MarketPrice, Long> {

    List<MarketPrice> findByStateIgnoreCaseOrderByPriceDateDescDistrictAscMarketNameAsc(String state);

    List<MarketPrice> findByDistrictIgnoreCaseOrderByPriceDateDescMarketNameAscCommodityAsc(String district);

    List<MarketPrice> findByDistrictIgnoreCaseAndMarketNameIgnoreCaseOrderByPriceDateDescCommodityAsc(
            String district, String marketName);

    List<MarketPrice> findByCommodityIgnoreCaseOrderByPriceDateDescDistrictAscMarketNameAsc(String commodity);

    @Query("SELECT p FROM MarketPrice p WHERE "
            + "(:state IS NULL OR LOWER(p.state) = LOWER(:state)) AND "
            + "(:district IS NULL OR LOWER(p.district) = LOWER(:district)) AND "
            + "(:marketName IS NULL OR LOWER(p.marketName) = LOWER(:marketName)) AND "
            + "(:commodity IS NULL OR LOWER(p.commodity) = LOWER(:commodity)) AND "
            + "(:variety IS NULL OR LOWER(p.variety) = LOWER(:variety)) AND "
            + "(:priceDate IS NULL OR p.priceDate = :priceDate) AND "
            + "(:startDate IS NULL OR p.priceDate >= :startDate) AND "
            + "(:endDate IS NULL OR p.priceDate <= :endDate) "
            + "ORDER BY p.priceDate DESC, p.district, p.marketName, p.commodity")
    List<MarketPrice> search(
            @Param("state") String state,
            @Param("district") String district,
            @Param("marketName") String marketName,
            @Param("commodity") String commodity,
            @Param("variety") String variety,
            @Param("priceDate") LocalDate priceDate,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT MAX(p.priceDate) FROM MarketPrice p WHERE "
            + "(:state IS NULL OR LOWER(p.state) = LOWER(:state)) AND "
            + "(:district IS NULL OR LOWER(p.district) = LOWER(:district)) AND "
            + "(:commodity IS NULL OR LOWER(p.commodity) = LOWER(:commodity))")
    Optional<LocalDate> findLatestPriceDate(
            @Param("state") String state,
            @Param("district") String district,
            @Param("commodity") String commodity);

    List<MarketPrice> findByPriceDateOrderByDistrictAscMarketNameAscCommodityAsc(LocalDate priceDate);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM MarketPrice")
    void deleteAllPrices();
}
