package com.kisansathi.util;

import com.kisansathi.config.GeocodingProperties;
import org.springframework.stereotype.Component;

@Component
public class NominatimRateLimiter {

    private final GeocodingProperties properties;
    private final Object lock = new Object();
    private long lastRequestAtMs;

    public NominatimRateLimiter(GeocodingProperties properties) {
        this.properties = properties;
    }

    public void acquire() {
        synchronized (lock) {
            long now = System.currentTimeMillis();
            long waitMs = properties.getRequestDelayMs() - (now - lastRequestAtMs);
            if (waitMs > 0) {
                sleep(waitMs);
            }
            lastRequestAtMs = System.currentTimeMillis();
        }
    }

    private void sleep(long delayMs) {
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Geocoding rate limiter interrupted", ex);
        }
    }
}
