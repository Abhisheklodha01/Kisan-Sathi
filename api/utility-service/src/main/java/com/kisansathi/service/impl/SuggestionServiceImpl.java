package com.kisansathi.service.impl;

import com.kisansathi.exception.ApiErrorCode;
import com.kisansathi.exception.ApiException;
import com.kisansathi.repository.SuggestionRepository;
import com.kisansathi.service.SuggestionService;
import com.kisansathi.wrapper.suggestion.response.SuggestionItemResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class SuggestionServiceImpl implements SuggestionService {

    private static final int DEFAULT_LIMIT = 8;
    private static final int MAX_LIMIT = 20;

    @Autowired
    private SuggestionRepository suggestionRepository;

    @Override
    public List<SuggestionItemResponse> suggest(
            String type,
            String query,
            String state,
            String district,
            int limit) {
        if (!StringUtils.hasText(type)) {
            throw new ApiException(ApiErrorCode.BAD_REQUEST, "Suggestion type is required");
        }

        String normalizedQuery = StringUtils.hasText(query) ? query.trim() : "";
        if (normalizedQuery.length() < 1) {
            return List.of();
        }

        int effectiveLimit = limit > 0 ? Math.min(limit, MAX_LIMIT) : DEFAULT_LIMIT;
        String normalizedType = type.trim().toLowerCase(Locale.ROOT);
        String normalizedState = blankToNull(state);
        String normalizedDistrict = blankToNull(district);

        return switch (normalizedType) {
            case "state" -> mapValues(
                    suggestionRepository.suggestStates(normalizedQuery, effectiveLimit));
            case "district" -> mapValues(suggestionRepository.suggestDistricts(
                    normalizedQuery, normalizedState, effectiveLimit));
            case "taluka" -> mapValues(suggestionRepository.suggestTalukas(
                    normalizedQuery, normalizedState, normalizedDistrict, effectiveLimit));
            case "commodity", "crop" -> mapValues(suggestionRepository.suggestCommodities(
                    normalizedQuery, normalizedState, normalizedDistrict, effectiveLimit));
            case "market", "mandi" -> mapValues(suggestionRepository.suggestMarkets(
                    normalizedQuery, normalizedState, normalizedDistrict, effectiveLimit));
            case "village" -> mapVillages(suggestionRepository.suggestVillages(
                    normalizedQuery, normalizedState, normalizedDistrict, effectiveLimit));
            default -> throw new ApiException(ApiErrorCode.BAD_REQUEST, "Unsupported suggestion type: " + type);
        };
    }

    private List<SuggestionItemResponse> mapValues(List<String> values) {
        List<SuggestionItemResponse> items = new ArrayList<>();
        for (String value : values) {
            if (!StringUtils.hasText(value)) {
                continue;
            }
            items.add(SuggestionItemResponse.builder()
                    .value(value)
                    .label(value)
                    .build());
        }
        return items;
    }

    private List<SuggestionItemResponse> mapVillages(List<Object[]> rows) {
        List<SuggestionItemResponse> items = new ArrayList<>();
        for (Object[] row : rows) {
            String villageName = stringValue(row[0]);
            String district = stringValue(row[1]);
            String state = stringValue(row[2]);
            if (!StringUtils.hasText(villageName)) {
                continue;
            }
            items.add(SuggestionItemResponse.builder()
                    .value(villageName)
                    .label(villageName)
                    .subtitle(district + ", " + state)
                    .build());
        }
        return items;
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String stringValue(Object value) {
        return value == null ? null : value.toString();
    }
}
