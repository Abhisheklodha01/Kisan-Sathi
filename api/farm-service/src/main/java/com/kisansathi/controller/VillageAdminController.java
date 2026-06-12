package com.kisansathi.controller;

import com.kisansathi.entity.VillageMaster;
import com.kisansathi.mapper.VillageMapper;
import com.kisansathi.model.ResponseModel;
import com.kisansathi.service.VillageService;
import com.kisansathi.wrapper.village.request.CreateVillageRequest;
import com.kisansathi.wrapper.village.request.UpdateVillageRequest;
import com.kisansathi.wrapper.village.response.VillageResponse;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/villages")
public class VillageAdminController {

    @Autowired
    private VillageService villageService;

    @PostMapping("/create-village")
    public ResponseModel<VillageResponse> createVillage(@Valid @RequestBody CreateVillageRequest request) {
        VillageMaster village = villageService.createVillage(VillageMapper.toEntity(request));
        return ResponseModel.created("Village created successfully", VillageResponse.from(village));
    }

    @GetMapping("/get-village/{id}")
    public ResponseModel<VillageResponse> getVillageById(@PathVariable Long id) {
        VillageMaster village = villageService.getVillageById(id);
        return ResponseModel.success("Village fetched successfully", VillageResponse.from(village));
    }

    @GetMapping("/get-all-villages")
    public ResponseModel<List<VillageResponse>> getAllVillages() {
        List<VillageResponse> villages = villageService.getAllVillages().stream()
                .map(VillageResponse::from)
                .toList();
        return ResponseModel.success("Villages fetched successfully", villages);
    }

    @PutMapping("/update-village/{id}")
    public ResponseModel<VillageResponse> updateVillage(
            @PathVariable Long id,
            @Valid @RequestBody UpdateVillageRequest request) {
        VillageMaster village = villageService.getVillageById(id);
        VillageMapper.applyUpdate(village, request);
        VillageMaster updated = villageService.updateVillage(village);
        return ResponseModel.success("Village updated successfully", VillageResponse.from(updated));
    }

    @DeleteMapping("/delete-village/{id}")
    public ResponseModel<Void> deleteVillage(@PathVariable Long id) {
        villageService.deleteVillage(id);
        return ResponseModel.deleted("Village deleted successfully");
    }
}
