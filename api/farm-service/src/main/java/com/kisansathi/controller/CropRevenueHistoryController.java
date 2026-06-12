package com.kisansathi.controller;

import com.kisansathi.entity.CropRevenueHistory;
import com.kisansathi.model.ResponseModel;
import com.kisansathi.service.CropRevenueHistoryService;
import com.kisansathi.wrapper.croprevenue.request.CreateCropRevenueHistoryRequest;
import com.kisansathi.wrapper.croprevenue.request.CropRevenueHistoryFilterRequest;
import com.kisansathi.wrapper.croprevenue.response.CropRevenueHistoryResponse;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/crop-revenue-history")
public class CropRevenueHistoryController {

    @Autowired
    private CropRevenueHistoryService cropRevenueHistoryService;

    /**
     * Dynamic filter search with operators.
     *
     * <p>Option 1 — field + operator params:
     * {@code ?farmId=1&farmIdOp=EQUAL&cropName=Gehu&cropNameOp=CONTAINS}
     *
     * <p>Option 2 — agent-friendly filter list:
     * {@code ?filter=farmId:EQUAL:1&filter=cropName:CONTAINS:Gehu}
     *
     * <p>Operators: EQUAL, NOT_EQUAL, CONTAINS, NOT_CONTAINS
     */
    @GetMapping("/search")
    public ResponseModel<List<CropRevenueHistoryResponse>> search(
            @ModelAttribute CropRevenueHistoryFilterRequest filter,
            @RequestParam(name = "filter", required = false) List<String> rawFilters) {
        List<CropRevenueHistoryResponse> results = cropRevenueHistoryService
                .searchCropRevenueHistory(filter, rawFilters)
                .stream()
                .map(CropRevenueHistoryResponse::from)
                .toList();
        return ResponseModel.success("Crop revenue history fetched successfully", results);
    }

    @GetMapping("/get-by-id/{id}")
    public ResponseModel<CropRevenueHistoryResponse> getCropRevenueHistory(
            @PathVariable Long id) {
        CropRevenueHistory cropRevenueHistory =
                cropRevenueHistoryService.getCropRevenueHistoryById(id);
        return ResponseModel.success(
                "Crop revenue history fetched successfully",
                CropRevenueHistoryResponse.from(cropRevenueHistory));
    }

    @GetMapping("/get-by-farm-id/{farmId}")
    public ResponseModel<List<CropRevenueHistoryResponse>> getCropRevenueHistoryByFarmId(
            @PathVariable Long farmId) {
        List<CropRevenueHistoryResponse> results = cropRevenueHistoryService
                .getCropRevenueHistoryByFarmId(farmId)
                .stream()
                .map(CropRevenueHistoryResponse::from)
                .toList();
        return ResponseModel.success("Crop revenue history fetched successfully", results);
    }

    @PostMapping("/create")
    public ResponseModel<CropRevenueHistoryResponse> createCropRevenueHistory(
            @Valid @RequestBody CreateCropRevenueHistoryRequest request) {
        CropRevenueHistory created = cropRevenueHistoryService.createCropRevenueHistory(request);
        return ResponseModel.created(
                "Crop revenue history created successfully",
                CropRevenueHistoryResponse.from(created));
    }

    @DeleteMapping("/delete-by-id/{id}")
    public ResponseModel<Void> deleteCropRevenueHistory(@PathVariable Long id) {
        cropRevenueHistoryService.deleteCropRevenueHistory(id);
        return ResponseModel.deleted("Crop revenue history deleted successfully");
    }
}
