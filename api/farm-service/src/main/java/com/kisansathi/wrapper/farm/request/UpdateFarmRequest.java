package com.kisansathi.wrapper.farm.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateFarmRequest {

    @Size(max = 100, message = "Farm name must be at most 100 characters")
    private String farmName;

    @Size(max = 100, message = "Village name must be at most 100 characters")
    private String villageName;

    @Size(max = 100, message = "Taluka must be at most 100 characters")
    private String taluka;

    @Size(max = 100, message = "District must be at most 100 characters")
    private String district;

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

    @Pattern(
            regexp = "^(\\d+(\\.\\d{1,2})?)$",
            message = "Area must be a valid number in acres (e.g. 2 or 2.5)")
    private String areaAcres;

    @Size(max = 20, message = "Preferred language must be at most 20 characters")
    private String preferredLanguage;
}
