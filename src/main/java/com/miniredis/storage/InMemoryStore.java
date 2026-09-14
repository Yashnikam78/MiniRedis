package com.miniredis.storage;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;import java.util.Map;

public class InMemoryStore {

    private final Map<String, String> data = new ConcurrentHashMap<>();

    private final Map<String, Long> expiryTimes = new ConcurrentHashMap<>();

    public void set(String key, String value) {
        data.put(key, value);
    }

    public String get(String key) {

        if (isExpired(key)) {
            delete(key);
            return null;
        }

        return data.get(key);
    }

    public void delete(String key) {
        data.remove(key);
        expiryTimes.remove(key);
    }

    public boolean exists(String key) {

        if (isExpired(key)) {
            delete(key);
            return false;
        }

        return data.containsKey(key);
    }

    public boolean expire(String key, long seconds) {

        if (!data.containsKey(key)) {
            return false;
        }

        long expiryTime =
                System.currentTimeMillis() + (seconds * 1000);

        expiryTimes.put(key, expiryTime);

        return true;
    }

    private boolean isExpired(String key) {

        Long expiryTime = expiryTimes.get(key);

        if (expiryTime == null) {
            return false;
        }

        return System.currentTimeMillis() >= expiryTime;
    }
}