package com.kisansathi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "weather_report",
        uniqueConstraints = @UniqueConstraint(columnNames = {"village_id", "report_date"}))
public class WeatherReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "village_id", nullable = false)
    private Long villageId;

    @Column(name = "report_date", nullable = false)
    private LocalDate reportDate;

    @Column(name = "weather_code", nullable = false)
    private Integer weatherCode;

    @Column(name = "weather_description", nullable = false)
    private String weatherDescription;

    @Column(name = "temperature_max", precision = 4, scale = 1)
    private BigDecimal temperatureMax;

    @Column(name = "temperature_min", precision = 4, scale = 1)
    private BigDecimal temperatureMin;

    @Column(name = "precipitation_sum", precision = 6, scale = 2)
    private BigDecimal precipitationSum;

    @Column(name = "precipitation_probability_max")
    private Integer precipitationProbabilityMax;

    @Column(name = "current_temperature", precision = 4, scale = 1)
    private BigDecimal currentTemperature;

    @Column(name = "current_humidity")
    private Integer currentHumidity;

    @Column(name = "current_wind_speed", precision = 5, scale = 1)
    private BigDecimal currentWindSpeed;

    @Column(name = "current_precipitation", precision = 6, scale = 2)
    private BigDecimal currentPrecipitation;

    @Column(name = "fetched_at", nullable = false)
    private LocalDateTime fetchedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
