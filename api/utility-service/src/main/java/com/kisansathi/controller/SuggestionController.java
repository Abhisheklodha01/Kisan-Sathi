package com.kisansathi.controller;

import com.kisansathi.model.ResponseModel;
import com.kisansathi.service.SuggestionService;
import com.kisansathi.wrapper.suggestion.response.SuggestionItemResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/suggestions")
public class SuggestionController {

    private final SuggestionService suggestionService;

    public SuggestionController(SuggestionService suggestionService) {
        this.suggestionService = suggestionService;
    }

    @GetMapping
    public ResponseModel<List<SuggestionItemResponse>> suggest(
            @RequestParam String type,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String district,
            @RequestParam(required = false, defaultValue = "8") int limit) {
        List<SuggestionItemResponse> suggestions =
                suggestionService.suggest(type, q, state, district, limit);
        return ResponseModel.success("Suggestions fetched successfully", suggestions);
    }
}
