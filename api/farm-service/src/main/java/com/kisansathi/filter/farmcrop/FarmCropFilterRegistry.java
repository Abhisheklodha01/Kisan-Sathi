package com.kisansathi.filter.farmcrop;

import com.kisansathi.enums.FilterOperator;
import com.kisansathi.enums.Season;
import com.kisansathi.enums.WaterSource;
import com.kisansathi.filter.EntityFilterRegistry;

public final class FarmCropFilterRegistry {

    public static final EntityFilterRegistry INSTANCE = EntityFilterRegistry.builder()
            .longField("farmId", FilterOperator.EQUAL)
            .string("cropName", FilterOperator.CONTAINS)
            .enumField("season", Season.class, FilterOperator.EQUAL)
            .string("sowingMonth", FilterOperator.CONTAINS)
            .enumField("waterSource", WaterSource.class, FilterOperator.EQUAL)
            .bool("isCurrent", FilterOperator.EQUAL)
            .build();

    private FarmCropFilterRegistry() {
    }
}
