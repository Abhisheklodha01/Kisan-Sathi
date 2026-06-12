package com.kisansathi.repository;

import com.kisansathi.entity.CropRevenueHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CropRevenueHistoryRepository
        extends JpaRepository<CropRevenueHistory, Long>,
        JpaSpecificationExecutor<CropRevenueHistory> {

    List<CropRevenueHistory> findAllByFarmIdOrderByCreatedAtDesc(Long farmId);

    @Modifying
    @Query("DELETE FROM CropRevenueHistory c WHERE c.farmId = :farmId")
    void deleteAllByFarmId(@Param("farmId") Long farmId);
}
