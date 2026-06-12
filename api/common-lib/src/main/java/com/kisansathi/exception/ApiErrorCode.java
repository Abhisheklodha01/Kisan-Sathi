package com.kisansathi.exception;

public final class ApiErrorCode {

    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int NOT_FOUND = 404;
    public static final int CONFLICT = 409;

    public static final String USER_NOT_FOUND = "User not found";
    public static final String EMAIL_ALREADY_EXISTS = "Email already exists";
    public static final String PHONE_ALREADY_EXISTS = "Phone number already exists";
    public static final String INVALID_PASSWORD = "Invalid password";
    public static final String INVALID_EMAIL_OR_PASSWORD = "Invalid email or password";
    public static final String FARM_NOT_FOUND = "Farm not found";
    public static final String FARM_ALREADY_EXISTS = "A farm with this name already exists for this user";
    public static final String FARM_CROP_NOT_FOUND = "Farm crop not found";
    public static final String FARM_SOIL_NOT_FOUND = "Farm soil not found";
    public static final String FARM_SOIL_ALREADY_EXISTS = "Farm soil already exists for this farm";
    public static final String VILLAGE_NOT_FOUND = "Village not found";
    public static final String VILLAGE_ALREADY_EXISTS = "Village already exists in this taluka and district";
    public static final String CROP_REVENUE_HISTORY_NOT_FOUND = "Crop revenue history not found";
    public static final String WEATHER_NOT_FOUND = "Weather forecast not found";
    public static final String WEATHER_REPORT_NOT_FOUND = "Weather report not found";
    public static final String WEATHER_REPORT_NOT_FOUND_BY_VILLAGE_ID = "Weather report not found for this village";
    public static final String WEATHER_REPORT_NOT_FOUND_BY_DISTRICT = "Weather report not found for this district";
    public static final String WEATHER_REPORT_NOT_FOUND_BY_TALUKA = "Weather report not found for this taluka";
    public static final String WEATHER_REPORT_NOT_FOUND_BY_STATE = "Weather report not found for this state";
    public static final String WEATHER_REPORT_NOT_FOUND_BY_DATE = "Weather report not found for this date";
    public static final String WEATHER_REPORT_NOT_FOUND_BY_VILLAGE_ID_AND_DATE = "Weather report not found for this village and date";
    public static final String INVALID_WEATHER_SEARCH = "Invalid weather search parameters";
    public static final String MARKET_NOT_FOUND = "Market not found";
    public static final String MARKETS_NOT_FOUND = "No markets found";
    public static final String MARKETS_NOT_FOUND_BY_STATE = "No markets found for this state";
    public static final String MARKETS_NOT_FOUND_BY_DISTRICT = "No markets found for this district";
    public static final String MARKET_PRICE_NOT_FOUND = "Market price not found";
    public static final String MARKET_PRICES_NOT_FOUND = "No market prices found";
    public static final String MARKET_PRICES_NOT_FOUND_BY_STATE = "No market prices found for this state";
    public static final String MARKET_PRICES_NOT_FOUND_BY_DISTRICT = "No market prices found for this district";
    public static final String MARKET_PRICES_NOT_FOUND_BY_COMMODITY = "No market prices found for this commodity";
    public static final String MARKET_PRICES_NOT_FOUND_LATEST = "No latest market prices found";
    public static final String INVALID_MARKET_SEARCH = "Invalid market search parameters";
    public static final String INVALID_MARKET_PRICE_SEARCH = "Invalid market price search parameters";

    private ApiErrorCode() {
    }
}
