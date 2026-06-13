package com.kisansathi.service.impl;

import com.kisansathi.exception.ApiErrorCode;
import com.kisansathi.exception.ApiException;
import com.kisansathi.repository.AnalyticsRepository;
import com.kisansathi.service.AnalyticsService;
import com.kisansathi.wrapper.analytics.request.AnalyticsDashboardRequest;
import com.kisansathi.wrapper.analytics.response.AnalyticsDashboardResponse;
import com.kisansathi.wrapper.analytics.response.PriceTrendPointResponse;
import com.kisansathi.wrapper.analytics.response.TopCropResponse;
import com.kisansathi.wrapper.analytics.response.TopMandiResponse;
import com.kisansathi.wrapper.analytics.response.WeatherSummaryResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AnalyticsServiceImpl implements AnalyticsService {

    private static final int DEFAULT_TOP_LIMIT = 5;
    private static final int DEFAULT_TREND_DAYS = 14;

    @Autowired
    private AnalyticsRepository analyticsRepository;

    @Override
    public AnalyticsDashboardResponse getPublicDashboard(AnalyticsDashboardRequest request) {
        return buildDashboard(request);
    }

    @Override
    public AnalyticsDashboardResponse getUserDashboard(AnalyticsDashboardRequest request) {
        if (!StringUtils.hasText(request.getDistrict()) && !StringUtils.hasText(request.getState())) {
            throw new ApiException(ApiErrorCode.BAD_REQUEST, "district or state is required for user dashboard");
        }
        return buildDashboard(request);
    }

    private AnalyticsDashboardResponse buildDashboard(AnalyticsDashboardRequest request) {
        String state = blankToNull(request.getState());
        String district = blankToNull(request.getDistrict());
        int trendDays = request.getTrendDays() != null && request.getTrendDays() > 0
                ? request.getTrendDays()
                : DEFAULT_TREND_DAYS;
        Set<String> cropFilter = normalizeCropFilter(request.getCrops());

        LocalDate latestPriceDate = analyticsRepository.findLatestPriceDate(state, district);
        if (latestPriceDate == null) {
            return AnalyticsDashboardResponse.builder()
                    .state(request.getState())
                    .district(request.getDistrict())
                    .topMandis(List.of())
                    .topCrops(List.of())
                    .weatherSummary(buildWeatherSummary(state, district))
                    .build();
        }

        LocalDate trendStart = latestPriceDate.minusDays(trendDays);
        List<TopMandiResponse> topMandis = buildTopMandis(
                latestPriceDate, state, district, trendStart, DEFAULT_TOP_LIMIT);
        List<TopCropResponse> topCrops = buildTopCrops(
                latestPriceDate, state, district, cropFilter, trendStart, DEFAULT_TOP_LIMIT);

        return AnalyticsDashboardResponse.builder()
                .latestPriceDate(latestPriceDate)
                .state(request.getState())
                .district(request.getDistrict())
                .topMandis(topMandis)
                .topCrops(topCrops)
                .weatherSummary(buildWeatherSummary(state, district))
                .build();
    }

    private List<TopMandiResponse> buildTopMandis(
            LocalDate latestPriceDate,
            String state,
            String district,
            LocalDate trendStart,
            int limit) {
        List<Object[]> rows = analyticsRepository.findTopMandis(latestPriceDate, state, district, limit);
        List<TopMandiResponse> mandis = new ArrayList<>();

        for (Object[] row : rows) {
            String marketName = stringValue(row[0]);
            String mandiDistrict = stringValue(row[1]);
            BigDecimal avgPrice = decimalValue(row[2]);
            long count = longValue(row[3]);

            mandis.add(TopMandiResponse.builder()
                    .marketName(marketName)
                    .district(mandiDistrict)
                    .avgModalPrice(avgPrice)
                    .recordCount(count)
                    .trend(buildMandiTrend(marketName, mandiDistrict, trendStart))
                    .build());
        }
        return mandis;
    }

    private List<TopCropResponse> buildTopCrops(
            LocalDate latestPriceDate,
            String state,
            String district,
            Set<String> cropFilter,
            LocalDate trendStart,
            int limit) {
        List<Object[]> rows = analyticsRepository.findTopCrops(
                latestPriceDate, state, district, null, limit * 3);
        List<TopCropResponse> crops = new ArrayList<>();

        for (Object[] row : rows) {
            if (crops.size() >= limit) {
                break;
            }
            String commodity = stringValue(row[0]);
            if (!cropFilter.isEmpty() && !cropFilter.contains(commodity.toLowerCase(Locale.ROOT))) {
                continue;
            }

            crops.add(TopCropResponse.builder()
                    .commodity(commodity)
                    .avgModalPrice(decimalValue(row[1]))
                    .recordCount(longValue(row[2]))
                    .trend(buildCropTrend(commodity, state, district, trendStart))
                    .build());
        }
        return crops;
    }

    private List<PriceTrendPointResponse> buildCropTrend(
            String commodity, String state, String district, LocalDate trendStart) {
        return mapTrendPoints(analyticsRepository.findCropPriceTrend(commodity, state, district, trendStart));
    }

    private List<PriceTrendPointResponse> buildMandiTrend(
            String marketName, String district, LocalDate trendStart) {
        return mapTrendPoints(analyticsRepository.findMandiPriceTrend(marketName, district, trendStart));
    }

    private List<PriceTrendPointResponse> mapTrendPoints(List<Object[]> rows) {
        List<PriceTrendPointResponse> points = new ArrayList<>();
        for (Object[] row : rows) {
            LocalDate date = row[0] instanceof Date sqlDate
                    ? sqlDate.toLocalDate()
                    : (LocalDate) row[0];
            points.add(PriceTrendPointResponse.builder()
                    .date(date)
                    .avgModalPrice(decimalValue(row[1]))
                    .build());
        }
        return points;
    }

    private WeatherSummaryResponse buildWeatherSummary(String state, String district) {
        LocalDate today = LocalDate.now();
        List<Object[]> rows = analyticsRepository.findWeatherSummary(today, state, district);
        if (rows.isEmpty() || rows.get(0) == null) {
            return WeatherSummaryResponse.builder()
                    .reportDate(today)
                    .state(state)
                    .district(district)
                    .villageReportCount(0)
                    .build();
        }

        Object[] row = rows.get(0);
        return WeatherSummaryResponse.builder()
                .reportDate(today)
                .state(state)
                .district(district)
                .avgTemperatureMax(scale(decimalValue(row[0])))
                .avgTemperatureMin(scale(decimalValue(row[1])))
                .avgPrecipitation(scale(decimalValue(row[2])))
                .villageReportCount(longValue(row[3]))
                .build();
    }

    private Set<String> normalizeCropFilter(List<String> crops) {
        Set<String> normalized = new HashSet<>();
        if (crops == null) {
            return normalized;
        }
        for (String crop : crops) {
            if (StringUtils.hasText(crop)) {
                normalized.add(crop.trim().toLowerCase(Locale.ROOT));
            }
        }
        return normalized;
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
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

    private BigDecimal decimalValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal decimal) {
            return scale(decimal);
        }
        if (value instanceof Number number) {
            return scale(BigDecimal.valueOf(number.doubleValue()));
        }
        return scale(new BigDecimal(value.toString()));
    }

    private BigDecimal scale(BigDecimal value) {
        if (value == null) {
            return null;
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
