package com.kisansathi.repository;

import com.kisansathi.entity.VillageMaster;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface VillageRepository extends JpaRepository<VillageMaster, Long> {

    @Query("SELECT v FROM VillageMaster v "
            + "WHERE v.latitude IS NULL OR v.longitude IS NULL "
            + "ORDER BY v.id")
    List<VillageMaster> findVillagesWithoutCoordinates(Pageable pageable);

    @Query("SELECT v FROM VillageMaster v "
            + "WHERE v.latitude IS NOT NULL AND v.longitude IS NOT NULL "
            + "ORDER BY v.id")
    List<VillageMaster> findVillagesWithCoordinates();
}
