package com.kisansathi.wrapper.farm.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateFarmRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotBlank(message = "Farm name is required")
    @Size(max = 100, message = "Farm name must be at most 100 characters")
    private String farmName;

    @NotBlank(message = "Village name is required")
    @Size(max = 100, message = "Village name must be at most 100 characters")
    private String villageName;

    @NotBlank(message = "Taluka is required")
    @Size(max = 100, message = "Taluka must be at most 100 characters")
    private String taluka;

    @NotBlank(message = "District is required")
    @Size(max = 100, message = "District must be at most 100 characters")
    private String district;

    @NotBlank(message = "State is required")
    @Size(max = 100, message = "State must be at most 100 characters")
    private String state;

    @Pattern(
            regexp = "^$|^-?\\d+(\\.\\d+)?$",
            message = "Latitude must be a valid number")
    private String latitude;

    @Pattern(
            regexp = "^$|^-?\\d+(\\.\\d+)?$",
            message = "Longitude must be a valid number")
    private String longitude;

    @NotBlank(message = "Farm area is required")
    @Pattern(
            regexp = "^(\\d+(\\.\\d{1,2})?)$",
            message = "Area must be a valid number in acres (e.g. 2 or 2.5)")
    private String areaAcres;

    @NotBlank(message = "Preferred language is required")
    @Size(max = 20, message = "Preferred language must be at most 20 characters")
    private String preferredLanguage;
}
