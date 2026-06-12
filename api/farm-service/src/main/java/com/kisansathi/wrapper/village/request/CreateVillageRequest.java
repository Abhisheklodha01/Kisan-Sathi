package com.kisansathi.wrapper.village.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import lombok.Data;

@Data
public class CreateVillageRequest {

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

    private BigDecimal latitude;

    private BigDecimal longitude;

    @NotEmpty(message = "At least one typical soil type is required")
    private List<@NotBlank(message = "Soil type cannot be blank") String> typicalSoilTypes;
}
