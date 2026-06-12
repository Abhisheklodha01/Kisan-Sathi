package com.kisansathi.entity;

import com.kisansathi.enums.SoilColor;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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
@Table(name = "farm_soil")
public class FarmSoil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "farm_id", nullable = false, unique = true)
    private Long farmId;

    @Enumerated(EnumType.STRING)
    @Column(name = "soil_color", nullable = false)
    private SoilColor soilColor;

    @Column(name = "soil_type_derived", nullable = false)
    private String soilTypeDerived;

    @Column(name = "gets_waterlogged", nullable = false)
    private boolean getsWaterlogged;

    @Column(name = "last_fertilizer_used")
    private String lastFertilizerUsed;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
