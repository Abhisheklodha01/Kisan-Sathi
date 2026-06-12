package com.kisansathi.dto;

import java.util.Locale;
import java.util.Objects;

public final class MarketKey {

    private final String state;
    private final String district;
    private final String marketName;

    public MarketKey(String state, String district, String marketName) {
        this.state = state;
        this.district = district;
        this.marketName = marketName;
    }

    public static MarketKey fromRecord(DataGovRecordDto record) {
        return new MarketKey(
                normalize(record.getState()),
                normalize(record.getDistrict()),
                normalize(record.getMarket()));
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    public String state() {
        return state;
    }

    public String district() {
        return district;
    }

    public String marketName() {
        return marketName;
    }

    public boolean isValid() {
        return !state.isBlank() && !district.isBlank() && !marketName.isBlank();
    }

    /**
     * Matches DB unique constraint on (district, market_name).
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof MarketKey)) {
            return false;
        }
        MarketKey that = (MarketKey) other;
        return district.equalsIgnoreCase(that.district)
                && marketName.equalsIgnoreCase(that.marketName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                district.toLowerCase(Locale.ROOT),
                marketName.toLowerCase(Locale.ROOT));
    }
}
