package com.kisansathi.repository;

import com.kisansathi.entity.FarmCrop;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FarmCropRepository
        extends JpaRepository<FarmCrop, Long>, JpaSpecificationExecutor<FarmCrop> {

    List<FarmCrop> findAllByFarmIdOrderByCreatedAtDesc(Long farmId);

    Optional<FarmCrop> findByFarmIdAndIsCurrentTrue(Long farmId);

    @Modifying
    @Query("UPDATE FarmCrop c SET c.isCurrent = false WHERE c.farmId = :farmId")
    void clearCurrentByFarmId(@Param("farmId") Long farmId);
}
