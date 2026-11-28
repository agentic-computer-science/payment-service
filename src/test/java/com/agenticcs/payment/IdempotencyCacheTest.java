package com.agenticcs.payment;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

/** Exercises commons-collections (LRUMap). */
class IdempotencyCacheTest {

    @Test
    void sameKeyComputesOnce() {
        IdempotencyCache cache = new IdempotencyCache();
        AtomicInteger calls = new AtomicInteger();
        String first = cache.computeIfAbsent("k1", () -> "quote-" + calls.incrementAndGet());
        String second = cache.computeIfAbsent("k1", () -> "quote-" + calls.incrementAndGet());
        assertThat(first).isEqualTo("quote-1");
        assertThat(second).isEqualTo("quote-1");
        assertThat(calls).hasValue(1);
    }

    @Test
    void evictsLeastRecentlyUsedKey() {
        IdempotencyCache cache = new IdempotencyCache(2);
        cache.computeIfAbsent("a", () -> "A");
        cache.computeIfAbsent("b", () -> "B");
        cache.computeIfAbsent("a", () -> "unused"); // a is now the most recently used
        cache.computeIfAbsent("c", () -> "C");      // evicts b
        assertThat(cache.size()).isEqualTo(2);
        assertThat(cache.computeIfAbsent("a", () -> "new A")).isEqualTo("A");
        assertThat(cache.computeIfAbsent("b", () -> "new B")).isEqualTo("new B");
    }
}
