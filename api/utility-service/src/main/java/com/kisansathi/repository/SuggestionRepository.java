package com.kisansathi.repository;

import com.kisansathi.entity.MarketPrice;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SuggestionRepository extends JpaRepository<MarketPrice, Long> {

    @Query(value = """
            SELECT DISTINCT state FROM market_master
            WHERE LOWER(state) LIKE LOWER(CONCAT('%', :query, '%'))
            ORDER BY state
            LIMIT :limit
            """, nativeQuery = true)
    List<String> suggestStates(@Param("query") String query, @Param("limit") int limit);

    @Query(value = """
            SELECT DISTINCT district FROM market_master
            WHERE LOWER(district) LIKE LOWER(CONCAT('%', :query, '%'))
              AND (:state IS NULL OR LOWER(state) = LOWER(:state))
            ORDER BY district
            LIMIT :limit
            """, nativeQuery = true)
    List<String> suggestDistricts(
            @Param("query") String query,
            @Param("state") String state,
            @Param("limit") int limit);

    @Query(value = """
            SELECT DISTINCT taluka FROM village_master
            WHERE LOWER(taluka) LIKE LOWER(CONCAT('%', :query, '%'))
              AND (:state IS NULL OR LOWER(state) = LOWER(:state))
              AND (:district IS NULL OR LOWER(district) = LOWER(:district))
            ORDER BY taluka
            LIMIT :limit
            """, nativeQuery = true)
    List<String> suggestTalukas(
            @Param("query") String query,
            @Param("state") String state,
            @Param("district") String district,
            @Param("limit") int limit);

    @Query(value = """
            SELECT DISTINCT commodity FROM market_price
            WHERE commodity IS NOT NULL
              AND LOWER(commodity) LIKE LOWER(CONCAT('%', :query, '%'))
              AND (:state IS NULL OR LOWER(state) = LOWER(:state))
              AND (:district IS NULL OR LOWER(district) = LOWER(:district))
            ORDER BY commodity
            LIMIT :limit
            """, nativeQuery = true)
    List<String> suggestCommodities(
            @Param("query") String query,
            @Param("state") String state,
            @Param("district") String district,
            @Param("limit") int limit);

    @Query(value = """
            SELECT DISTINCT market_name FROM market_master
            WHERE LOWER(market_name) LIKE LOWER(CONCAT('%', :query, '%'))
              AND (:state IS NULL OR LOWER(state) = LOWER(:state))
              AND (:district IS NULL OR LOWER(district) = LOWER(:district))
            ORDER BY market_name
            LIMIT :limit
            """, nativeQuery = true)
    List<String> suggestMarkets(
            @Param("query") String query,
            @Param("state") String state,
            @Param("district") String district,
            @Param("limit") int limit);

    @Query(value = """
            SELECT DISTINCT village_name, district, state FROM village_master
            WHERE LOWER(village_name) LIKE LOWER(CONCAT('%', :query, '%'))
              AND (:state IS NULL OR LOWER(state) = LOWER(:state))
              AND (:district IS NULL OR LOWER(district) = LOWER(:district))
            ORDER BY village_name
            LIMIT :limit
            """, nativeQuery = true)
    List<Object[]> suggestVillages(
            @Param("query") String query,
            @Param("state") String state,
            @Param("district") String district,
            @Param("limit") int limit);
}
