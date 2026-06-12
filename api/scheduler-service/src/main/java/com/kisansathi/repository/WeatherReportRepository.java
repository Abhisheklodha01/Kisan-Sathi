package com.kisansathi.repository;

import com.kisansathi.entity.WeatherReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WeatherReportRepository extends JpaRepository<WeatherReport, Long> {

    void deleteByVillageId(Long villageId);
}
