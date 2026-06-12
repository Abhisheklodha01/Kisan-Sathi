package com.kisansathi.repository;

import com.kisansathi.entity.FarmSoil;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface FarmSoilRepository
        extends JpaRepository<FarmSoil, Long>, JpaSpecificationExecutor<FarmSoil> {

    Optional<FarmSoil> findByFarmId(Long farmId);

    boolean existsByFarmId(Long farmId);
}
