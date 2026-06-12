package com.kisansathi.service;

import com.kisansathi.wrapper.suggestion.response.SuggestionItemResponse;
import java.util.List;

public interface SuggestionService {

    List<SuggestionItemResponse> suggest(
            String type,
            String query,
            String state,
            String district,
            int limit);
}
