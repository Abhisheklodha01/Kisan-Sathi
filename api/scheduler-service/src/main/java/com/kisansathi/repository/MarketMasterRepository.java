package com.kisansathi.repository;

import com.kisansathi.entity.MarketMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface MarketMasterRepository extends JpaRepository<MarketMaster, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM MarketMaster")
    void deleteAllMarkets();
}
