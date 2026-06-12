package com.kisansathi.service;

import com.kisansathi.entity.WeatherReport;
import com.kisansathi.repository.WeatherReportRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WeatherReportStoreService {

    private final WeatherReportRepository weatherReportRepository;

    public WeatherReportStoreService(WeatherReportRepository weatherReportRepository) {
        this.weatherReportRepository = weatherReportRepository;
    }

    @Transactional
    public void replaceVillageReports(Long villageId, List<WeatherReport> reports) {
        weatherReportRepository.deleteByVillageId(villageId);
        weatherReportRepository.saveAll(reports);
    }
}
