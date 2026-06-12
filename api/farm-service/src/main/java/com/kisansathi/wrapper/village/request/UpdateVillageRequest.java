package com.kisansathi.wrapper.village.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import lombok.Data;

@Data
public class UpdateVillageRequest {

    @Size(max = 100, message = "Village name must be at most 100 characters")
    private String villageName;

    @Size(max = 100, message = "Taluka must be at most 100 characters")
    private String taluka;

    @Size(max = 100, message = "District must be at most 100 characters")
    private String district;

    @Size(max = 100, message = "State must be at most 100 characters")
    private String state;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private List<@NotBlank(message = "Soil type cannot be blank") String> typicalSoilTypes;
}
