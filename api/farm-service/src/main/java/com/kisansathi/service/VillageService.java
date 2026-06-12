package com.kisansathi.service;

import com.kisansathi.entity.VillageMaster;
import com.kisansathi.wrapper.village.request.VillageFilterRequest;
import java.util.List;

public interface VillageService {

    VillageMaster createVillage(VillageMaster village);

    VillageMaster getVillageById(Long id);

    List<VillageMaster> getAllVillages();

    List<VillageMaster> searchVillages(VillageFilterRequest filter, List<String> rawFilters);

    VillageMaster updateVillage(VillageMaster village);

    void deleteVillage(Long id);
}
