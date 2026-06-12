package com.kisansathi.controller;

import com.kisansathi.entity.FarmSoil;
import com.kisansathi.mapper.FarmSoilMapper;
import com.kisansathi.model.ResponseModel;
import com.kisansathi.service.FarmSoilService;
import com.kisansathi.wrapper.farmsoil.request.CreateFarmSoilRequest;
import com.kisansathi.wrapper.farmsoil.request.FarmSoilFilterRequest;
import com.kisansathi.wrapper.farmsoil.request.UpdateFarmSoilRequest;
import com.kisansathi.wrapper.farmsoil.response.FarmSoilResponse;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/farm-soil")
public class FarmSoilController {

    @Autowired
    private FarmSoilService farmSoilService;

    @GetMapping("/search")
    public ResponseModel<List<FarmSoilResponse>> searchFarmSoil(
            @ModelAttribute FarmSoilFilterRequest filter,
            @RequestParam(name = "filter", required = false) List<String> rawFilters) {
        List<FarmSoilResponse> results = farmSoilService.searchFarmSoil(filter, rawFilters).stream()
                .map(FarmSoilResponse::from)
                .toList();
        return ResponseModel.success("Farm soil fetched successfully", results);
    }

    @PostMapping("/create-farm-soil")
    public ResponseModel<FarmSoilResponse> createFarmSoil(@Valid @RequestBody CreateFarmSoilRequest request) {
        FarmSoil soil = farmSoilService.createFarmSoil(FarmSoilMapper.toEntity(request));
        return ResponseModel.created("Farm soil created successfully", FarmSoilResponse.from(soil));
    }

    @GetMapping("/get-soil/{id}")
    public ResponseModel<FarmSoilResponse> getFarmSoilById(@PathVariable Long id) {
        FarmSoil soil = farmSoilService.getFarmSoilById(id);
        return ResponseModel.success("Farm soil fetched successfully", FarmSoilResponse.from(soil));
    }

    @GetMapping("/get-soil-by-farm/{farmId}")
    public ResponseModel<FarmSoilResponse> getFarmSoilByFarmId(@PathVariable Long farmId) {
        FarmSoil soil = farmSoilService.getFarmSoilByFarmId(farmId);
        return ResponseModel.success("Farm soil fetched successfully", FarmSoilResponse.from(soil));
    }

    @PutMapping("/update-soil/{id}")
    public ResponseModel<FarmSoilResponse> updateFarmSoil(
            @PathVariable Long id,
            @Valid @RequestBody UpdateFarmSoilRequest request) {
        FarmSoil soil = farmSoilService.getFarmSoilById(id);
        FarmSoilMapper.applyUpdate(soil, request);
        FarmSoil updated = farmSoilService.updateFarmSoil(soil);
        return ResponseModel.success("Farm soil updated successfully", FarmSoilResponse.from(updated));
    }

    @DeleteMapping("/delete-soil/{id}")
    public ResponseModel<Void> deleteFarmSoil(@PathVariable Long id) {
        farmSoilService.deleteFarmSoil(id);
        return ResponseModel.deleted("Farm soil deleted successfully");
    }
}
