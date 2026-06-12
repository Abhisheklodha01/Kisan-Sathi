package com.kisansathi.repository;

import com.kisansathi.entity.VillageMaster;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface VillageMasterRepository
        extends JpaRepository<VillageMaster, Long>, JpaSpecificationExecutor<VillageMaster> {

    boolean existsByVillageNameIgnoreCaseAndTalukaIgnoreCaseAndDistrictIgnoreCase(
            String villageName, String taluka, String district);

    boolean existsByVillageNameIgnoreCaseAndTalukaIgnoreCaseAndDistrictIgnoreCaseAndIdNot(
            String villageName, String taluka, String district, Long id);

    @EntityGraph(attributePaths = "typicalSoilTypes")
    Optional<VillageMaster> findWithSoilTypesById(Long id);

    @EntityGraph(attributePaths = "typicalSoilTypes")
    List<VillageMaster> findAllWithSoilTypesByOrderByVillageNameAsc();

    @EntityGraph(attributePaths = "typicalSoilTypes")
    List<VillageMaster> findWithSoilTypesByVillageNameContainingIgnoreCaseOrderByVillageNameAsc(
            String villageName);

    @Override
    @EntityGraph(attributePaths = "typicalSoilTypes")
    List<VillageMaster> findAll(Specification<VillageMaster> spec);
}
