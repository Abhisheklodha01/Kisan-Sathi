package com.kisansathi.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.kisansathi.entity.MarketPrice;

@Repository
public interface AnalyticsRepository extends JpaRepository<MarketPrice, Long> {

    @Query(value = """
            SELECT MAX(price_date) FROM market_price
            WHERE (:state IS NULL OR LOWER(state) = LOWER(:state))
              AND (:district IS NULL OR LOWER(district) = LOWER(:district))
            """, nativeQuery = true)
    LocalDate findLatestPriceDate(
            @Param("state") String state,
            @Param("district") String district);

    @Query(value = """
            SELECT market_name, district, AVG(modal_price) AS avg_price, COUNT(*) AS cnt
            FROM market_price
            WHERE price_date = :priceDate
              AND (:state IS NULL OR LOWER(state) = LOWER(:state))
              AND (:district IS NULL OR LOWER(district) = LOWER(:district))
              AND modal_price IS NOT NULL
            GROUP BY market_name, district
            ORDER BY cnt DESC, avg_price DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<Object[]> findTopMandis(
            @Param("priceDate") LocalDate priceDate,
            @Param("state") String state,
            @Param("district") String district,
            @Param("limit") int limit);

    @Query(value = """
            SELECT commodity, AVG(modal_price) AS avg_price, COUNT(*) AS cnt
            FROM market_price
            WHERE price_date = :priceDate
              AND (:state IS NULL OR LOWER(state) = LOWER(:state))
              AND (:district IS NULL OR LOWER(district) = LOWER(:district))
              AND (:commodity IS NULL OR LOWER(commodity) = LOWER(:commodity))
              AND modal_price IS NOT NULL
              AND commodity IS NOT NULL
            GROUP BY commodity
            ORDER BY cnt DESC, avg_price DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<Object[]> findTopCrops(
            @Param("priceDate") LocalDate priceDate,
            @Param("state") String state,
            @Param("district") String district,
            @Param("commodity") String commodity,
            @Param("limit") int limit);

    @Query(value = """
            SELECT price_date, AVG(modal_price) AS avg_price
            FROM market_price
            WHERE LOWER(commodity) = LOWER(:commodity)
              AND (:state IS NULL OR LOWER(state) = LOWER(:state))
              AND (:district IS NULL OR LOWER(district) = LOWER(:district))
              AND modal_price IS NOT NULL
              AND price_date >= :startDate
            GROUP BY price_date
            ORDER BY price_date
            """, nativeQuery = true)
    List<Object[]> findCropPriceTrend(
            @Param("commodity") String commodity,
            @Param("state") String state,
            @Param("district") String district,
            @Param("startDate") LocalDate startDate);

    @Query(value = """
            SELECT price_date, AVG(modal_price) AS avg_price
            FROM market_price
            WHERE LOWER(market_name) = LOWER(:marketName)
              AND LOWER(district) = LOWER(:district)
              AND modal_price IS NOT NULL
              AND price_date >= :startDate
            GROUP BY price_date
            ORDER BY price_date
            """, nativeQuery = true)
    List<Object[]> findMandiPriceTrend(
            @Param("marketName") String marketName,
            @Param("district") String district,
            @Param("startDate") LocalDate startDate);

    @Query(value = """
            SELECT AVG(temperature_max), AVG(temperature_min), AVG(precipitation_sum), COUNT(*)
            FROM weather_report w
            JOIN village_master v ON w.village_id = v.id
            WHERE w.report_date = :reportDate
              AND (:state IS NULL OR LOWER(v.state) = LOWER(:state))
              AND (:district IS NULL OR LOWER(v.district) = LOWER(:district))
            """, nativeQuery = true)
    List<Object[]> findWeatherSummary(
            @Param("reportDate") LocalDate reportDate,
            @Param("state") String state,
            @Param("district") String district);
}
