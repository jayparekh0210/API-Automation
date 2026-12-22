package com.automation.helper;

import com.automation.enums.ContextKey;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ScenarioContext {

    private final Map<String, Object> contextMap = new ConcurrentHashMap<>();

    public void setContext(ContextKey key, Object value) {
        if (value == null) {
            contextMap.remove(key.name());
            return;
        }
        contextMap.put(key.name(), value);
    }

    public void setContext(String key, Object value) {
        if (value == null) {
            contextMap.remove(key);
            return;
        }
        contextMap.put(key, value);
    }

    public <T> T getContext(ContextKey key, Class<T> type) {
        return getContext(key.name(), type);
    }

    public <T> T getContext(String key, Class<T> type) {
        Object value = contextMap.get(key);
        return value == null ? null : type.cast(value);
    }

    public boolean contains(ContextKey key) {
        return contextMap.containsKey(key.name());
    }

    public void clear() {
        contextMap.clear();
    }
}