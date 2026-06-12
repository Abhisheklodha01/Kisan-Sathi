package com.kisansathi.repository;

import com.kisansathi.entity.MarketPrice;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AdminStatsRepository extends JpaRepository<MarketPrice, Long> {

    @Query(value = "SELECT COUNT(*) FROM users", nativeQuery = true)
    long countUsers();

    @Query(value = "SELECT COUNT(*) FROM users WHERE UPPER(role) = 'FARMER'", nativeQuery = true)
    long countFarmers();

    @Query(value = "SELECT COUNT(*) FROM users WHERE UPPER(role) = 'ADMIN'", nativeQuery = true)
    long countAdmins();

    @Query(value = "SELECT COUNT(*) FROM farms", nativeQuery = true)
    long countFarms();

    @Query(value = "SELECT COUNT(*) FROM farm_crops", nativeQuery = true)
    long countFarmCrops();

    @Query(value = "SELECT COUNT(*) FROM farm_soil", nativeQuery = true)
    long countFarmSoils();

    @Query(value = "SELECT COUNT(*) FROM village_master", nativeQuery = true)
    long countVillages();

    @Query(value = "SELECT COUNT(*) FROM market_master", nativeQuery = true)
    long countMarkets();

    @Query(value = "SELECT COUNT(*) FROM market_price", nativeQuery = true)
    long countMarketPrices();

    @Query(value = "SELECT COUNT(*) FROM weather_report", nativeQuery = true)
    long countWeatherReports();

    @Query(value = "SELECT COUNT(*) FROM crop_revenue_history", nativeQuery = true)
    long countCropRevenueHistory();

    @Query(value = "SELECT MAX(price_date) FROM market_price", nativeQuery = true)
    LocalDate findLatestMarketPriceDate();

    @Query(value = """
            SELECT id, name, email, phone_number, role, status, created_at
            FROM users
            WHERE (:role IS NULL OR UPPER(role) = UPPER(:role))
            ORDER BY created_at DESC
            LIMIT :limit OFFSET :offset
            """, nativeQuery = true)
    List<Object[]> findUsers(
            @Param("role") String role,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query(value = """
            SELECT f.id, f.farm_name, f.village_name, f.district, f.state, f.area_acres, u.name
            FROM farms f
            JOIN users u ON u.id = f.user_id
            ORDER BY f.created_at DESC
            LIMIT :limit OFFSET :offset
            """, nativeQuery = true)
    List<Object[]> findFarms(@Param("limit") int limit, @Param("offset") int offset);

    @Query(value = """
            SELECT id, village_name, taluka, district, state
            FROM village_master
            ORDER BY village_name
            LIMIT :limit OFFSET :offset
            """, nativeQuery = true)
    List<Object[]> findVillages(@Param("limit") int limit, @Param("offset") int offset);

    @Query(value = """
            SELECT id, state, district, market_name
            FROM market_master
            ORDER BY state, district, market_name
            LIMIT :limit OFFSET :offset
            """, nativeQuery = true)
    List<Object[]> findMarkets(@Param("limit") int limit, @Param("offset") int offset);

    @Query(value = """
            SELECT fc.id, fc.farm_id, f.farm_name, fc.crop_name, fc.season, fc.sowing_month,
                   fc.water_source, fc.is_current
            FROM farm_crops fc
            JOIN farms f ON f.id = fc.farm_id
            ORDER BY fc.created_at DESC
            LIMIT :limit OFFSET :offset
            """, nativeQuery = true)
    List<Object[]> findFarmCrops(@Param("limit") int limit, @Param("offset") int offset);

    @Query(value = """
            SELECT id, state, district, market_name, commodity, variety, modal_price, price_date
            FROM market_price
            ORDER BY price_date DESC, id DESC
            LIMIT :limit OFFSET :offset
            """, nativeQuery = true)
    List<Object[]> findMarketPrices(@Param("limit") int limit, @Param("offset") int offset);

    @Query(value = """
            SELECT w.id, w.village_id, v.village_name, v.district, v.state, w.report_date,
                   w.weather_description, w.temperature_max, w.temperature_min, w.precipitation_sum
            FROM weather_report w
            JOIN village_master v ON v.id = w.village_id
            ORDER BY w.report_date DESC, w.id DESC
            LIMIT :limit OFFSET :offset
            """, nativeQuery = true)
    List<Object[]> findWeatherReports(@Param("limit") int limit, @Param("offset") int offset);

    @Query(value = """
            SELECT cr.id, cr.farm_id, f.farm_name, cr.crop_name, cr.season, cr.harvest_month, cr.revenue
            FROM crop_revenue_history cr
            JOIN farms f ON f.id = cr.farm_id
            ORDER BY cr.created_at DESC
            LIMIT :limit OFFSET :offset
            """, nativeQuery = true)
    List<Object[]> findCropRevenueHistory(@Param("limit") int limit, @Param("offset") int offset);
}
