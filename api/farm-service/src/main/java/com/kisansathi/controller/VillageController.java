package com.kisansathi.controller;

import com.kisansathi.model.ResponseModel;
import com.kisansathi.service.VillageService;
import com.kisansathi.wrapper.village.request.VillageFilterRequest;
import com.kisansathi.wrapper.village.response.VillageResponse;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/villages")
public class VillageController {

    @Autowired
    private VillageService villageService;

    @GetMapping("/search")
    public ResponseModel<List<VillageResponse>> searchVillages(
            @ModelAttribute VillageFilterRequest filter,
            @RequestParam(name = "filter", required = false) List<String> rawFilters) {
        List<VillageResponse> villages = villageService.searchVillages(filter, rawFilters).stream()
                .map(VillageResponse::from)
                .toList();
        return ResponseModel.success("Villages fetched successfully", villages);
    }
}
