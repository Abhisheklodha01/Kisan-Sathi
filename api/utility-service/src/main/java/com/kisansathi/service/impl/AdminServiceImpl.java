package com.kisansathi.service.impl;

import com.kisansathi.repository.AdminStatsRepository;
import com.kisansathi.service.AdminService;
import com.kisansathi.wrapper.admin.response.AdminCropRevenueSummaryResponse;
import com.kisansathi.wrapper.admin.response.AdminDashboardResponse;
import com.kisansathi.wrapper.admin.response.AdminDashboardStatsResponse;
import com.kisansathi.wrapper.admin.response.AdminFarmCropSummaryResponse;
import com.kisansathi.wrapper.admin.response.AdminFarmSummaryResponse;
import com.kisansathi.wrapper.admin.response.AdminMarketPriceSummaryResponse;
import com.kisansathi.wrapper.admin.response.AdminMarketSummaryResponse;
import com.kisansathi.wrapper.admin.response.AdminUserSummaryResponse;
import com.kisansathi.wrapper.admin.response.AdminVillageSummaryResponse;
import com.kisansathi.wrapper.admin.response.AdminWeatherReportSummaryResponse;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AdminServiceImpl implements AdminService {

    private static final int DEFAULT_LIST_LIMIT = 25;
    private static final int MAX_LIST_LIMIT = 200;

    @Autowired
    private AdminStatsRepository adminStatsRepository;

    @Override
    public AdminDashboardResponse getDashboard(int listLimit) {
        int effectiveLimit = normalizeLimit(listLimit);
        return AdminDashboardResponse.builder()
                .stats(getStats())
                .recentUsers(getUsers(null, effectiveLimit, 0))
                .recentFarms(getFarms(effectiveLimit, 0))
                .recentVillages(getVillages(effectiveLimit, 0))
                .recentMarkets(getMarkets(effectiveLimit, 0))
                .build();
    }

    @Override
    public AdminDashboardStatsResponse getStats() {
        return AdminDashboardStatsResponse.builder()
                .totalUsers(adminStatsRepository.countUsers())
                .totalFarmers(adminStatsRepository.countFarmers())
                .totalAdmins(adminStatsRepository.countAdmins())
                .totalFarms(adminStatsRepository.countFarms())
                .totalFarmCrops(adminStatsRepository.countFarmCrops())
                .totalFarmSoils(adminStatsRepository.countFarmSoils())
                .totalVillages(adminStatsRepository.countVillages())
                .totalMarkets(adminStatsRepository.countMarkets())
                .totalMarketPrices(adminStatsRepository.countMarketPrices())
                .totalWeatherReports(adminStatsRepository.countWeatherReports())
                .totalCropRevenueHistory(adminStatsRepository.countCropRevenueHistory())
                .latestMarketPriceDate(adminStatsRepository.findLatestMarketPriceDate())
                .build();
    }

    @Override
    public List<AdminUserSummaryResponse> getUsers(String role, int limit, int offset) {
        String normalizedRole = normalizeRole(role);
        List<AdminUserSummaryResponse> users = new ArrayList<>();
        for (Object[] row : adminStatsRepository.findUsers(
                normalizedRole, normalizeLimit(limit), normalizeOffset(offset))) {
            users.add(AdminUserSummaryResponse.builder()
                    .id(longValue(row[0]))
                    .name(stringValue(row[1]))
                    .email(stringValue(row[2]))
                    .phoneNumber(stringValue(row[3]))
                    .role(stringValue(row[4]))
                    .status(stringValue(row[5]))
                    .createdAt(dateTimeValue(row[6]))
                    .build());
        }
        return users;
    }

    @Override
    public List<AdminFarmSummaryResponse> getFarms(int limit, int offset) {
        List<AdminFarmSummaryResponse> farms = new ArrayList<>();
        for (Object[] row : adminStatsRepository.findFarms(normalizeLimit(limit), normalizeOffset(offset))) {
            farms.add(AdminFarmSummaryResponse.builder()
                    .id(longValue(row[0]))
                    .farmName(stringValue(row[1]))
                    .villageName(stringValue(row[2]))
                    .district(stringValue(row[3]))
                    .state(stringValue(row[4]))
                    .areaAcres(stringValue(row[5]))
                    .ownerName(stringValue(row[6]))
                    .build());
        }
        return farms;
    }

    @Override
    public List<AdminVillageSummaryResponse> getVillages(int limit, int offset) {
        List<AdminVillageSummaryResponse> villages = new ArrayList<>();
        for (Object[] row : adminStatsRepository.findVillages(normalizeLimit(limit), normalizeOffset(offset))) {
            villages.add(AdminVillageSummaryResponse.builder()
                    .id(longValue(row[0]))
                    .villageName(stringValue(row[1]))
                    .taluka(stringValue(row[2]))
                    .district(stringValue(row[3]))
                    .state(stringValue(row[4]))
                    .build());
        }
        return villages;
    }

    @Override
    public List<AdminMarketSummaryResponse> getMarkets(int limit, int offset) {
        List<AdminMarketSummaryResponse> markets = new ArrayList<>();
        for (Object[] row : adminStatsRepository.findMarkets(normalizeLimit(limit), normalizeOffset(offset))) {
            markets.add(AdminMarketSummaryResponse.builder()
                    .id(longValue(row[0]))
                    .state(stringValue(row[1]))
                    .district(stringValue(row[2]))
                    .marketName(stringValue(row[3]))
                    .build());
        }
        return markets;
    }

    @Override
    public List<AdminFarmCropSummaryResponse> getFarmCrops(int limit, int offset) {
        List<AdminFarmCropSummaryResponse> crops = new ArrayList<>();
        for (Object[] row : adminStatsRepository.findFarmCrops(normalizeLimit(limit), normalizeOffset(offset))) {
            crops.add(AdminFarmCropSummaryResponse.builder()
                    .id(longValue(row[0]))
                    .farmId(longValue(row[1]))
                    .farmName(stringValue(row[2]))
                    .cropName(stringValue(row[3]))
                    .season(stringValue(row[4]))
                    .sowingMonth(stringValue(row[5]))
                    .waterSource(stringValue(row[6]))
                    .current(booleanValue(row[7]))
                    .build());
        }
        return crops;
    }

    @Override
    public List<AdminMarketPriceSummaryResponse> getMarketPrices(int limit, int offset) {
        List<AdminMarketPriceSummaryResponse> prices = new ArrayList<>();
        for (Object[] row : adminStatsRepository.findMarketPrices(normalizeLimit(limit), normalizeOffset(offset))) {
            prices.add(AdminMarketPriceSummaryResponse.builder()
                    .id(longValue(row[0]))
                    .state(stringValue(row[1]))
                    .district(stringValue(row[2]))
                    .marketName(stringValue(row[3]))
                    .commodity(stringValue(row[4]))
                    .variety(stringValue(row[5]))
                    .modalPrice(decimalValue(row[6]))
                    .priceDate(dateValue(row[7]))
                    .build());
        }
        return prices;
    }

    @Override
    public List<AdminWeatherReportSummaryResponse> getWeatherReports(int limit, int offset) {
        List<AdminWeatherReportSummaryResponse> reports = new ArrayList<>();
        for (Object[] row : adminStatsRepository.findWeatherReports(normalizeLimit(limit), normalizeOffset(offset))) {
            reports.add(AdminWeatherReportSummaryResponse.builder()
                    .id(longValue(row[0]))
                    .villageId(longValue(row[1]))
                    .villageName(stringValue(row[2]))
                    .district(stringValue(row[3]))
                    .state(stringValue(row[4]))
                    .reportDate(dateValue(row[5]))
                    .weatherDescription(stringValue(row[6]))
                    .temperatureMax(decimalValue(row[7]))
                    .temperatureMin(decimalValue(row[8]))
                    .precipitationSum(decimalValue(row[9]))
                    .build());
        }
        return reports;
    }

    @Override
    public List<AdminCropRevenueSummaryResponse> getCropRevenueHistory(int limit, int offset) {
        List<AdminCropRevenueSummaryResponse> rows = new ArrayList<>();
        for (Object[] row : adminStatsRepository.findCropRevenueHistory(
                normalizeLimit(limit), normalizeOffset(offset))) {
            rows.add(AdminCropRevenueSummaryResponse.builder()
                    .id(longValue(row[0]))
                    .farmId(longValue(row[1]))
                    .farmName(stringValue(row[2]))
                    .cropName(stringValue(row[3]))
                    .season(stringValue(row[4]))
                    .harvestMonth(stringValue(row[5]))
                    .revenue(doubleValue(row[6]))
                    .build());
        }
        return rows;
    }

    private String normalizeRole(String role) {
        if (!StringUtils.hasText(role)) {
            return null;
        }
        return role.trim();
    }

    private int normalizeLimit(int limit) {
        if (limit <= 0) {
            return DEFAULT_LIST_LIMIT;
        }
        return Math.min(limit, MAX_LIST_LIMIT);
    }

    private int normalizeOffset(int offset) {
        return Math.max(offset, 0);
    }

    private String stringValue(Object value) {
        return value == null ? null : value.toString();
    }

    private long longValue(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        return 0L;
    }

    private double doubleValue(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        return 0D;
    }

    private boolean booleanValue(Object value) {
        if (value instanceof Boolean bool) {
            return bool;
        }
        if (value instanceof Number number) {
            return number.intValue() != 0;
        }
        return false;
    }

    private BigDecimal decimalValue(Object value) {
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }
        return null;
    }

    private LocalDate dateValue(Object value) {
        if (value instanceof LocalDate date) {
            return date;
        }
        if (value instanceof java.sql.Date sqlDate) {
            return sqlDate.toLocalDate();
        }
        return null;
    }

    private LocalDateTime dateTimeValue(Object value) {
        if (value instanceof LocalDateTime dateTime) {
            return dateTime;
        }
        if (value instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime();
        }
        return null;
    }
}
