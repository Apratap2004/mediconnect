package com.example.mediconnect;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/** Remembers failed logins and blocks an email for 15 minutes after 5 wrong passwords. */
@Component
public class LoginThrottle {
    static final int MAX_FAILURES = 5;
    static final long WINDOW_MS = 15 * 60 * 1000L;
    private static final int MAX_TRACKED = 10_000;

    // value = { number of failures, time of the first failure }
    private final Map<String, long[]> failures = new ConcurrentHashMap<>();

    public boolean isBlocked(String key) {
        long[] entry = failures.get(key);
        if (entry == null) return false;
        if (System.currentTimeMillis() - entry[1] > WINDOW_MS) {
            failures.remove(key);
            return false;
        }
        return entry[0] >= MAX_FAILURES;
    }

    public void recordFailure(String key) {
        if (failures.size() > MAX_TRACKED) failures.clear();
        long now = System.currentTimeMillis();
        failures.compute(key, (k, entry) -> {
            if (entry == null || now - entry[1] > WINDOW_MS) return new long[] {1, now};
            entry[0]++;
            return entry;
        });
    }

    public void reset(String key) {
        failures.remove(key);
    }
}
