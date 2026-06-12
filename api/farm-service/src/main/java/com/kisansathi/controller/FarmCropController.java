package com.kisansathi.controller;

import com.kisansathi.entity.FarmCrop;
import com.kisansathi.mapper.FarmCropMapper;
import com.kisansathi.model.ResponseModel;
import com.kisansathi.service.FarmCropService;
import com.kisansathi.wrapper.farmcrop.request.CreateFarmCropRequest;
import com.kisansathi.wrapper.farmcrop.request.FarmCropFilterRequest;
import com.kisansathi.wrapper.farmcrop.request.UpdateFarmCropRequest;
import com.kisansathi.wrapper.farmcrop.response.FarmCropResponse;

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
@RequestMapping("/api/v1/farm-crops")
public class FarmCropController {

    @Autowired
    private FarmCropService farmCropService;

    @GetMapping("/search")
    public ResponseModel<List<FarmCropResponse>> searchFarmCrops(
            @ModelAttribute FarmCropFilterRequest filter,
            @RequestParam(name = "filter", required = false) List<String> rawFilters) {
        List<FarmCropResponse> crops = farmCropService.searchFarmCrops(filter, rawFilters).stream()
                .map(FarmCropResponse::from)
                .toList();
        return ResponseModel.success("Farm crops fetched successfully", crops);
    }

    @PostMapping("/create-farm-crop")
    public ResponseModel<FarmCropResponse> createFarmCrop(@Valid @RequestBody CreateFarmCropRequest request) {
        FarmCrop crop = farmCropService.createFarmCrop(FarmCropMapper.toEntity(request));
        return ResponseModel.created("Farm crop created successfully", FarmCropResponse.from(crop));
    }

    @GetMapping("/get-crop/{id}")
    public ResponseModel<FarmCropResponse> getFarmCropById(@PathVariable Long id) {
        FarmCrop crop = farmCropService.getFarmCropById(id);
        return ResponseModel.success("Farm crop fetched successfully", FarmCropResponse.from(crop));
    }

    @GetMapping("/get-crops-by-farm/{farmId}")
    public ResponseModel<List<FarmCropResponse>> getFarmCropsByFarmId(@PathVariable Long farmId) {
        List<FarmCropResponse> crops = farmCropService.getFarmCropsByFarmId(farmId).stream()
                .map(FarmCropResponse::from)
                .toList();
        return ResponseModel.success("Farm crops fetched successfully", crops);
    }

    @GetMapping("/get-current-crop-by-farm/{farmId}")
    public ResponseModel<FarmCropResponse> getCurrentFarmCropByFarmId(@PathVariable Long farmId) {
        FarmCrop crop = farmCropService.getCurrentFarmCropByFarmId(farmId);
        return ResponseModel.success("Current farm crop fetched successfully", FarmCropResponse.from(crop));
    }

    @PutMapping("/update-crop/{id}")
    public ResponseModel<FarmCropResponse> updateFarmCrop(
            @PathVariable Long id,
            @Valid @RequestBody UpdateFarmCropRequest request) {
        FarmCrop crop = farmCropService.getFarmCropById(id);
        FarmCropMapper.applyUpdate(crop, request);
        FarmCrop updated = farmCropService.updateFarmCrop(crop);
        return ResponseModel.success("Farm crop updated successfully", FarmCropResponse.from(updated));
    }

    @DeleteMapping("/delete-crop/{id}")
    public ResponseModel<Void> deleteFarmCrop(@PathVariable Long id) {
        farmCropService.deleteFarmCrop(id);
        return ResponseModel.deleted("Farm crop deleted successfully");
    }
}
