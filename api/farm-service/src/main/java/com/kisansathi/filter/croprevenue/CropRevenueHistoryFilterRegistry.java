package com.kisansathi.filter.croprevenue;

import com.kisansathi.enums.FilterOperator;
import com.kisansathi.enums.Season;
import com.kisansathi.enums.WaterSource;
import com.kisansathi.filter.EntityFilterRegistry;

public final class CropRevenueHistoryFilterRegistry {

    public static final EntityFilterRegistry INSTANCE = EntityFilterRegistry.builder()
            .longField("farmId", FilterOperator.EQUAL)
            .string("cropName", FilterOperator.CONTAINS)
            .enumField("season", Season.class, FilterOperator.EQUAL)
            .enumField("waterSource", WaterSource.class, FilterOperator.EQUAL)
            .string("sowingMonth", FilterOperator.CONTAINS)
            .string("harvestMonth", FilterOperator.CONTAINS)
            .string("areaAcres", FilterOperator.EQUAL)
            .doubleField("quantity", FilterOperator.EQUAL)
            .doubleField("pricePerUnit", FilterOperator.EQUAL)
            .doubleField("revenue", FilterOperator.EQUAL)
            .build();

    private CropRevenueHistoryFilterRegistry() {
    }
}
