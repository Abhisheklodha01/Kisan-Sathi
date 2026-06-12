package com.kisansathi.repository;

import com.kisansathi.entity.WeatherReport;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface WeatherReportRepository extends JpaRepository<WeatherReport, Long> {

    List<WeatherReport> findByVillageIdOrderByReportDateDesc(Long villageId);

    Optional<WeatherReport> findByVillageIdAndReportDate(Long villageId, LocalDate reportDate);

    List<WeatherReport> findByReportDateOrderByVillageIdAsc(LocalDate reportDate);

    @Query("SELECT w FROM WeatherReport w JOIN VillageMaster v ON w.villageId = v.id "
            + "WHERE LOWER(v.villageName) = LOWER(:villageName) "
            + "AND w.reportDate BETWEEN :startDate AND :endDate "
            + "ORDER BY w.reportDate DESC")
    List<WeatherReport> findByVillageNameAndReportDateBetween(
            @Param("villageName") String villageName,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT w FROM WeatherReport w JOIN VillageMaster v ON w.villageId = v.id "
            + "WHERE LOWER(v.district) = LOWER(:district) "
            + "AND w.reportDate BETWEEN :startDate AND :endDate "
            + "ORDER BY w.reportDate DESC")
    List<WeatherReport> findByDistrictAndReportDateBetween(
            @Param("district") String district,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT w FROM WeatherReport w JOIN VillageMaster v ON w.villageId = v.id "
            + "WHERE LOWER(v.taluka) = LOWER(:taluka) "
            + "AND w.reportDate BETWEEN :startDate AND :endDate "
            + "ORDER BY w.reportDate DESC")
    List<WeatherReport> findByTalukaAndReportDateBetween(
            @Param("taluka") String taluka,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT w FROM WeatherReport w JOIN VillageMaster v ON w.villageId = v.id "
            + "WHERE LOWER(v.state) = LOWER(:state) "
            + "AND w.reportDate BETWEEN :startDate AND :endDate "
            + "ORDER BY w.reportDate DESC")
    List<WeatherReport> findByStateAndReportDateBetween(
            @Param("state") String state,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    void deleteByVillageId(Long villageId);
}
