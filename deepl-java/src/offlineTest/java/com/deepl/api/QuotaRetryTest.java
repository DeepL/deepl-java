// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Checks the real-API suite's retry on HTTP 456 without sending requests or waiting. */
class QuotaRetryTest {
  private final List<Long> delays = new ArrayList<>();
  private final AtomicInteger calls = new AtomicInteger();
  private final AtomicInteger cleanUps = new AtomicInteger();

  private <T> T retry(Callable<T> create) throws Exception {
    return QuotaRetry.retryWhileQuotaExceeded(create, cleanUps::incrementAndGet, delays::add);
  }

  @Test
  void retriesUntilTheQuotaIsAvailableAndCleansUpOnce() throws Exception {
    String result =
        retry(
            () -> {
              if (calls.incrementAndGet() < 3) {
                throw new ExampleDocumentJobException(
                    "import failed", new QuotaExceededException("Quota exceeded"), null, null);
              }
              return "created";
            });
    assertEquals("created", result);
    assertEquals(3, calls.get());
    assertEquals(1, cleanUps.get());
    assertEquals(2, delays.size());
    delays.forEach(delay -> assertTrue(delay >= 10_000 && delay <= 30_000, delay.toString()));
  }

  @Test
  void failsWithTheOriginalErrorWhenTheQuotaStaysExceeded() {
    QuotaExceededException quota = new QuotaExceededException("Quota exceeded");
    AssertionError error =
        assertThrows(
            AssertionError.class,
            () ->
                retry(
                    () -> {
                      calls.incrementAndGet();
                      throw quota;
                    }));
    assertSame(quota, error.getCause());
    assertTrue(error.getMessage().contains("quota as exceeded"), error.getMessage());
    assertEquals(calls.get() - 1, delays.size());
    long waited = delays.stream().mapToLong(Long::longValue).sum();
    assertTrue(waited <= TimeUnit.MINUTES.toMillis(3) && waited > TimeUnit.MINUTES.toMillis(2));
  }

  @Test
  void ignoresAFailedCleanUp() throws Exception {
    String result =
        QuotaRetry.retryWhileQuotaExceeded(
            () -> {
              if (calls.incrementAndGet() < 2) {
                throw new QuotaExceededException("Quota exceeded");
              }
              return "created";
            },
            () -> {
              throw new DeepLException("cleanup failed");
            },
            delays::add);
    assertEquals("created", result);
  }

  @Test
  void doesNotRetryOtherErrorsOrAnImportWhoseJobWasCreated() {
    assertThrows(
        AuthorizationException.class,
        () ->
            retry(
                () -> {
                  calls.incrementAndGet();
                  throw new AuthorizationException("Forbidden");
                }));
    assertThrows(
        TranslationMemoryJobException.class,
        () ->
            retry(
                () -> {
                  calls.incrementAndGet();
                  throw new TranslationMemoryJobException(
                      "import failed", new QuotaExceededException("Quota exceeded"), "job", null);
                }));
    assertEquals(2, calls.get());
    assertEquals(0, cleanUps.get());
    assertTrue(delays.isEmpty());
  }

  @ParameterizedTest
  @CsvSource({
    "sdktest-java-202612281054-abc123-example-document, 61, true",
    "sdktest-java-202612281054-abc123-example-document, 59, false",
    "sdktest-dotnet-202612281054-abc123-example-document, 600, false",
    "customer document, 600, false",
  })
  void countsOnlyOldResourcesOfThisSuiteAsStale(String name, int ageMinutes, boolean stale) {
    Date now = new Date();
    Date created = new Date(now.getTime() - TimeUnit.MINUTES.toMillis(ageMinutes));
    assertEquals(stale, QuotaRetry.isStale(name, created, now));
    assertFalse(QuotaRetry.isStale(name, null, now));
  }
}
