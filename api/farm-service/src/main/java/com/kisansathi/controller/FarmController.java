package com.kisansathi.controller;

import com.kisansathi.entity.Farm;
import com.kisansathi.mapper.FarmMapper;
import com.kisansathi.model.ResponseModel;
import com.kisansathi.service.FarmService;
import com.kisansathi.wrapper.farm.request.CreateFarmRequest;
import com.kisansathi.wrapper.farm.request.FarmFilterRequest;
import com.kisansathi.wrapper.farm.request.UpdateFarmRequest;
import com.kisansathi.wrapper.farm.response.FarmResponse;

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
@RequestMapping("/api/v1/farms")
public class FarmController {

    @Autowired
    private FarmService farmService;

    @GetMapping("/search")
    public ResponseModel<List<FarmResponse>> searchFarms(
            @ModelAttribute FarmFilterRequest filter,
            @RequestParam(name = "filter", required = false) List<String> rawFilters) {
        List<FarmResponse> farms = farmService.searchFarms(filter, rawFilters).stream()
                .map(FarmResponse::from)
                .toList();
        return ResponseModel.success("Farms fetched successfully", farms);
    }

    @GetMapping("/get-all-farms")
    public ResponseModel<List<FarmResponse>> getAllFarms() {
        List<FarmResponse> farms = farmService.getAllFarms().stream()
                .map(FarmResponse::from)
                .toList();
        return ResponseModel.success("Farms fetched successfully", farms);
    }

    @GetMapping("/get-farm/{id}")
    public ResponseModel<FarmResponse> getFarmById(@PathVariable Long id) {
        Farm farm = farmService.getFarmById(id);
        return ResponseModel.success("Farm fetched successfully", FarmResponse.from(farm));
    }

    @GetMapping("/get-farms-by-user/{userId}")
    public ResponseModel<List<FarmResponse>> getFarmsByUserId(@PathVariable Long userId) {
        List<FarmResponse> farms = farmService.getFarmsByUserId(userId).stream()
                .map(FarmResponse::from)
                .toList();
        return ResponseModel.success("Farms fetched successfully", farms);
    }

    @PostMapping("/create-farm")
    public ResponseModel<FarmResponse> createFarm(@Valid @RequestBody CreateFarmRequest request) {
        Farm farm = farmService.createFarm(FarmMapper.toEntity(request));
        return ResponseModel.created("Farm created successfully", FarmResponse.from(farm));
    }

    @PutMapping("/update-farm/{id}")
    public ResponseModel<FarmResponse> updateFarm(
            @PathVariable Long id,
            @Valid @RequestBody UpdateFarmRequest request) {
        Farm farm = farmService.getFarmById(id);
        FarmMapper.applyUpdate(farm, request);
        Farm updated = farmService.updateFarm(farm);
        return ResponseModel.success("Farm updated successfully", FarmResponse.from(updated));
    }

    @DeleteMapping("/delete-farm/{id}")
    public ResponseModel<Void> deleteFarm(@PathVariable Long id) {
        farmService.deleteFarm(id);
        return ResponseModel.deleted("Farm deleted successfully");
    }
}
