package com.kisansathi.filter.village;

import com.kisansathi.enums.FilterOperator;
import com.kisansathi.filter.EntityFilterRegistry;

public final class VillageFilterRegistry {

    public static final EntityFilterRegistry INSTANCE = EntityFilterRegistry.builder()
            .string("villageName", FilterOperator.CONTAINS)
            .string("taluka", FilterOperator.CONTAINS)
            .string("district", FilterOperator.CONTAINS)
            .string("state", FilterOperator.CONTAINS)
            .build();

    private VillageFilterRegistry() {
    }
}
