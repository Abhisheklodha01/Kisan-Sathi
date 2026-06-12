package com.kisansathi.wrapper.croprevenue.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import com.kisansathi.enums.Season;
import com.kisansathi.enums.WaterSource;

@Data
public class CreateCropRevenueHistoryRequest {
    
    @NotNull(message = "Farm ID is required")
    private Long farmId;

    @NotBlank(message = "Crop name is required")
    @Size(max = 100, message = "Crop name must be at most 100 characters")
    private String cropName;

    @NotNull(message = "Season is required")
    private Season season;

    @NotNull(message = "Water source is required")
    private WaterSource waterSource;

    @NotBlank(message = "Sowing month is required")
    @Size(max = 30, message = "Sowing month must be at most 30 characters")
    private String sowingMonth;

    @NotBlank(message = "Harvest month is required")
    @Size(max = 30, message = "Harvest month must be at most 30 characters")
    private String harvestMonth;

    @NotNull(message = "Quantity is required")
    private Double quantity;

    @NotNull(message = "Price per unit is required")
    private Double pricePerUnit;

    @NotNull(message = "Revenue is required")
    private Double revenue;

    @NotNull(message = "Area acres is required")
    private String areaAcres;
}