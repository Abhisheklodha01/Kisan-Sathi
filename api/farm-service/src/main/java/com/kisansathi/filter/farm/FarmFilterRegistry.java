package com.kisansathi.filter.farm;

import com.kisansathi.enums.FilterOperator;
import com.kisansathi.filter.EntityFilterRegistry;

public final class FarmFilterRegistry {

    public static final EntityFilterRegistry INSTANCE = EntityFilterRegistry.builder()
            .longField("userId", FilterOperator.EQUAL)
            .string("farmName", FilterOperator.CONTAINS)
            .string("villageName", FilterOperator.CONTAINS)
            .string("taluka", FilterOperator.CONTAINS)
            .string("district", FilterOperator.CONTAINS)
            .string("state", FilterOperator.CONTAINS)
            .string("latitude", FilterOperator.EQUAL)
            .string("longitude", FilterOperator.EQUAL)
            .string("areaAcres", FilterOperator.EQUAL)
            .string("preferredLanguage", FilterOperator.EQUAL)
            .build();

    private FarmFilterRegistry() {
    }
}
