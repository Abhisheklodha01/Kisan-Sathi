package com.kisansathi.repository;

import com.kisansathi.entity.MarketMaster;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MarketMasterRepository extends JpaRepository<MarketMaster, Long> {

    List<MarketMaster> findByStateIgnoreCaseOrderByDistrictAscMarketNameAsc(String state);

    List<MarketMaster> findByDistrictIgnoreCaseOrderByMarketNameAsc(String district);

    Optional<MarketMaster> findByDistrictIgnoreCaseAndMarketNameIgnoreCase(
            String district, String marketName);

    @Query("SELECT m FROM MarketMaster m WHERE "
            + "(:state IS NULL OR LOWER(m.state) = LOWER(:state)) AND "
            + "(:district IS NULL OR LOWER(m.district) = LOWER(:district)) AND "
            + "(:marketName IS NULL OR LOWER(m.marketName) = LOWER(:marketName)) "
            + "ORDER BY m.state, m.district, m.marketName")
    List<MarketMaster> search(
            @Param("state") String state,
            @Param("district") String district,
            @Param("marketName") String marketName);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM MarketMaster")
    void deleteAllMarkets();
}
