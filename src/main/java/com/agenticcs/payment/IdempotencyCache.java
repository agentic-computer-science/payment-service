package com.agenticcs.payment;

import java.util.function.Supplier;

import org.apache.commons.collections.map.LRUMap;
import org.springframework.stereotype.Component;

/**
 * Remembers the result for recent Idempotency-Key values, so a retried request
 * gets the same answer. Keeps the most recently used keys only.
 */
@Component
public class IdempotencyCache {

    static final int DEFAULT_CAPACITY = 1000;

    private final LRUMap entries;

    public IdempotencyCache() {
        this(DEFAULT_CAPACITY);
    }

    IdempotencyCache(int capacity) {
        this.entries = new LRUMap(capacity);
    }

    @SuppressWarnings("unchecked")
    public synchronized <T> T computeIfAbsent(String key, Supplier<T> compute) {
        Object cached = entries.get(key);
        if (cached != null) {
            return (T) cached;
        }
        T value = compute.get();
        entries.put(key, value);
        return value;
    }

    public synchronized int size() {
        return entries.size();
    }
}
