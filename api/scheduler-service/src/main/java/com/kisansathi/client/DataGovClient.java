package com.kisansathi.client;

import com.kisansathi.config.DataGovProperties;
import com.kisansathi.dto.DataGovApiResponse;
import com.kisansathi.dto.DataGovRecordDto;
import com.kisansathi.exception.DataGovApiException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.util.retry.Retry;

@Slf4j
@Component
public class DataGovClient {

    private final WebClient dataGovWebClient;
    private final DataGovProperties properties;

    public DataGovClient(WebClient dataGovWebClient, DataGovProperties properties) {
        this.dataGovWebClient = dataGovWebClient;
        this.properties = properties;
    }

    public void forEachPage(Consumer<List<DataGovRecordDto>> pageConsumer) {
        forEachPage(pageConsumer, () -> true);
    }

    public void forEachPage(
            Consumer<List<DataGovRecordDto>> pageConsumer,
            BooleanSupplier shouldContinue) {
        validateApiKey();

        List<DataGovRecordDto> allRecords = new ArrayList<>();
        int offset = 0;
        int pageLimit = properties.getPageLimit();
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
            allRecords.addAll(pageRecords);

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
                    allRecords.size(),
                    reportedTotal);

            offset += pageLimit;

            if (reportedTotal != null && allRecords.size() >= reportedTotal) {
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

        try {
            return dataGovWebClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .queryParam("api-key", properties.getApiKey())
                            .queryParam("format", "json")
                            .queryParam("limit", properties.getPageLimit())
                            .queryParam("offset", offset)
                            .build())
                    .retrieve()
                    .onStatus(
                            HttpStatusCode::isError,
                            clientResponse -> clientResponse
                                    .bodyToMono(String.class)
                                    .map(body -> new DataGovApiException(
                                            "Data.gov API error status="
                                                    + clientResponse.statusCode().value()
                                                    + " body="
                                                    + body)))
                    .bodyToMono(DataGovApiResponse.class)
                    .retryWhen(Retry.backoff(3, Duration.ofSeconds(2))
                            .filter(throwable -> throwable instanceof DataGovApiException
                                    || throwable instanceof WebClientResponseException))
                    .block(Duration.ofMinutes(2));
        } catch (WebClientResponseException ex) {
            throw new DataGovApiException(
                    "Data.gov API request failed status=" + ex.getStatusCode().value(),
                    ex);
        } catch (Exception ex) {
            throw new DataGovApiException("Data.gov API request failed", ex);
        }
    }

    private void validateApiKey() {
        if (!StringUtils.hasText(properties.getApiKey())) {
            throw new DataGovApiException("Data.gov API key is not configured");
        }
    }

    private void sleepBetweenRequests() {
        try {
            Thread.sleep(properties.getRequestDelayMs());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new DataGovApiException("Data.gov fetch interrupted", ex);
        }
    }
}
