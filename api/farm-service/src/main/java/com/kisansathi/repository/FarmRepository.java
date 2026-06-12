package com.kisansathi.repository;

import com.kisansathi.entity.Farm;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface FarmRepository extends JpaRepository<Farm, Long>, JpaSpecificationExecutor<Farm> {

    boolean existsByUserIdAndFarmNameIgnoreCase(Long userId, String farmName);

    boolean existsByUserIdAndFarmNameIgnoreCaseAndIdNot(Long userId, String farmName, Long id);

    List<Farm> findAllByUserId(Long userId);
}
