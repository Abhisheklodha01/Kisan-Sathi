package com.kisansathi.client;

import com.kisansathi.config.DataGovProperties;
import com.kisansathi.dto.DataGovApiResponse;
import com.kisansathi.dto.DataGovRecordDto;
import com.kisansathi.exception.DataGovApiException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
@Component
public class DataGovClient {

    private final RestTemplate dataGovRestTemplate;
    private final DataGovProperties properties;

    public DataGovClient(
            @Qualifier("dataGovRestTemplate") RestTemplate dataGovRestTemplate,
            DataGovProperties properties) {
        this.dataGovRestTemplate = dataGovRestTemplate;
        this.properties = properties;
    }

    public void forEachPage(Consumer<List<DataGovRecordDto>> pageConsumer) {
        forEachPage(pageConsumer, () -> true);
    }

    public void forEachPage(
            Consumer<List<DataGovRecordDto>> pageConsumer,
            BooleanSupplier shouldContinue) {
        validateApiKey();

        int offset = 0;
        int pageLimit = properties.getPageLimit();
        long accumulatedCount = 0;
        Integer reportedTotal = null;

        while (shouldContinue.getAsBoolean()) {
            DataGovApiResponse response = fetchPage(offset);
            List<DataGovRecordDto> pageRecords = response.getRecords() == null
                    ? List.of()
                    : response.getRecords();

            if (pageRecords.isEmpty()) {
                log.info("Data.gov pagination complete at offset={}, reason=empty_page", offset);
                break;
            }

            pageConsumer.accept(pageRecords);
            accumulatedCount += pageRecords.size();

            if (!shouldContinue.getAsBoolean()) {
                log.info("Data.gov pagination stopped at offset={}", offset);
                break;
            }

            if (response.getTotal() != null && response.getTotal() > 0) {
                reportedTotal = response.getTotal();
            }

            log.info(
                    "Data.gov page fetched offset={} pageSize={} accumulated={} reportedTotal={}",
                    offset,
                    pageRecords.size(),
                    accumulatedCount,
                    reportedTotal);

            offset += pageLimit;

            if (reportedTotal != null && accumulatedCount >= reportedTotal) {
                log.info("Data.gov pagination complete at offset={}, reason=total_reached", offset);
                break;
            }

            sleepBetweenRequests();
        }
    }

    public List<DataGovRecordDto> fetchAllRecords() {
        return fetchAllRecords(() -> true);
    }

    public List<DataGovRecordDto> fetchAllRecords(BooleanSupplier shouldContinue) {
        List<DataGovRecordDto> allRecords = new ArrayList<>();
        forEachPage(allRecords::addAll, shouldContinue);
        return allRecords;
    }

    public DataGovApiResponse fetchPage(int offset) {
        validateApiKey();

        URI uri = UriComponentsBuilder
                .fromHttpUrl(properties.getBaseUrl())
                .queryParam("api-key", properties.getApiKey())
                .queryParam("format", "json")
                .queryParam("limit", properties.getPageLimit())
                .queryParam("offset", offset)
                .build()
                .encode()
                .toUri();

        int maxAttempts = properties.getMaxRetries() + 1;
        Exception lastError = null;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                ResponseEntity<DataGovApiResponse> response = dataGovRestTemplate.exchange(
                        uri, HttpMethod.GET, HttpEntity.EMPTY, DataGovApiResponse.class);
                DataGovApiResponse body = response.getBody();
                if (body == null) {
                    throw new DataGovApiException("Empty response from Data.gov API at offset=" + offset);
                }
                return body;
            } catch (HttpStatusCodeException ex) {
                lastError = ex;
                int status = ex.getStatusCode().value();
                log.warn(
                        "Data.gov API HTTP {} at offset={} attempt={}/{} body={}",
                        status,
                        offset,
                        attempt,
                        maxAttempts,
                        truncate(ex.getResponseBodyAsString()));
                if (isRetryableHttpStatus(status) && attempt < maxAttempts) {
                    sleep(retryDelayMs(attempt));
                    continue;
                }
                throw new DataGovApiException(
                        "Data.gov API error status=" + status + " at offset=" + offset, ex);
            } catch (ResourceAccessException ex) {
                lastError = ex;
                log.warn(
                        "Data.gov API connection error at offset={} attempt={}/{}: {}",
                        offset,
                        attempt,
                        maxAttempts,
                        ex.getMessage());
                if (attempt < maxAttempts) {
                    sleep(retryDelayMs(attempt));
                    continue;
                }
                throw new DataGovApiException(
                        "Data.gov API connection failed at offset=" + offset, ex);
            } catch (RestClientException ex) {
                throw new DataGovApiException("Data.gov API request failed at offset=" + offset, ex);
            }
        }

        throw new DataGovApiException(
                "Data.gov API request failed at offset=" + offset,
                lastError);
    }

    private boolean isRetryableHttpStatus(int status) {
        return status == 429 || status == 502 || status == 503 || status == 504;
    }

    private long retryDelayMs(int attempt) {
        return properties.getRetryBackoffMs() * attempt;
    }

    private String truncate(String value) {
        if (value == null) {
            return "";
        }
        return value.length() <= 300 ? value : value.substring(0, 300) + "...";
    }

    private void validateApiKey() {
        if (!StringUtils.hasText(properties.getApiKey())) {
            throw new DataGovApiException("Data.gov API key is not configured");
        }
    }

    private void sleepBetweenRequests() {
        sleep(properties.getRequestDelayMs());
    }

    private void sleep(long delayMs) {
        if (delayMs <= 0) {
            return;
        }
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new DataGovApiException("Data.gov fetch interrupted", ex);
        }
    }
}
