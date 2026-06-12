package com.kisansathi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import com.kisansathi.enums.Season;
import com.kisansathi.enums.WaterSource;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "crop_revenue_history")
public class CropRevenueHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "farm_id", nullable = false)
    private Long farmId;

    @Column(name = "crop_name", nullable = false)
    private String cropName;

    @Enumerated(EnumType.STRING)
    @Column(name = "season", nullable = false)
    private Season season;

    @Enumerated(EnumType.STRING)
    @Column(name = "water_source", nullable = false)
    private WaterSource waterSource;

    @Column(name = "sowing_month", nullable = false)
    private String sowingMonth;

    @Column(name = "area_acres", nullable = false)
    private String areaAcres;

    @Column(name = "harvest_month", nullable = false)
    private String harvestMonth;

    @Column(name = "quantity", nullable = false)
    private Double quantity;

    @Column(name = "price_per_unit", nullable = false)
    private Double pricePerUnit;

    @Column(name = "revenue", nullable = false)
    private Double revenue;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
