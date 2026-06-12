package com.kisansathi.filter.farmsoil;

import com.kisansathi.enums.FilterOperator;
import com.kisansathi.enums.SoilColor;
import com.kisansathi.filter.EntityFilterRegistry;

public final class FarmSoilFilterRegistry {

    public static final EntityFilterRegistry INSTANCE = EntityFilterRegistry.builder()
            .longField("farmId", FilterOperator.EQUAL)
            .enumField("soilColor", SoilColor.class, FilterOperator.EQUAL)
            .string("soilTypeDerived", FilterOperator.CONTAINS)
            .bool("getsWaterlogged", FilterOperator.EQUAL)
            .string("lastFertilizerUsed", FilterOperator.CONTAINS)
            .build();

    private FarmSoilFilterRegistry() {
    }
}
