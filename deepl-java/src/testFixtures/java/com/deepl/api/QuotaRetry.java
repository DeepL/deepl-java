// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * Retries the creation of an example document or translation memory in the real-API tests while the
 * API answers HTTP 456. The client library pipelines share one test account, which has a limit on
 * the number of stored items, so overlapping runs can reach it briefly. A quota error that lasts
 * longer still fails the test.
 */
final class QuotaRetry {
  /** Prefix of the names of all resources the real-API suite creates. */
  static final String NAME_PREFIX = "sdktest-java-";

  /** Age after which a resource of this suite is no longer in use by any test run. */
  static final long STALE_AGE_MILLIS = TimeUnit.HOURS.toMillis(1);

  /** Longest total time to wait between attempts. */
  static final long MAX_WAIT_MILLIS = TimeUnit.MINUTES.toMillis(3);

  interface Action {
    void run() throws Exception;
  }

  interface Sleeper {
    void sleep(long millis) throws InterruptedException;
  }

  interface Lister<T> {
    List<T> list(int page) throws Exception;
  }

  interface Deleter {
    void delete(String id) throws Exception;
  }

  private QuotaRetry() {}

  static <T> T retryWhileQuotaExceeded(Callable<T> create, Action cleanUp) throws Exception {
    return retryWhileQuotaExceeded(create, cleanUp, Thread::sleep);
  }

  /**
   * Calls {@code create}, retrying after a random delay of 10 to 30 seconds while it fails with
   * HTTP 456 before creating anything, for at most {@link #MAX_WAIT_MILLIS} of waiting in total.
   * {@code cleanUp} runs once before the first retry; its failure is only logged.
   */
  static <T> T retryWhileQuotaExceeded(Callable<T> create, Action cleanUp, Sleeper sleeper)
      throws Exception {
    long waited = 0;
    for (int attempt = 1; ; attempt++) {
      try {
        return create.call();
      } catch (Exception exception) {
        if (!isQuotaExceeded(exception)) {
          throw exception;
        }
        long next = ThreadLocalRandom.current().nextLong(10_000, 30_001);
        if (waited + next > MAX_WAIT_MILLIS) {
          throw new AssertionError(
              String.format(
                  "The API still reported the quota as exceeded after %d attempts and %d s of"
                      + " waiting: %s",
                  attempt, waited / 1000, exception.getMessage()),
              exception);
        }
        if (attempt == 1) {
          try {
            cleanUp.run();
          } catch (InterruptedException interrupted) {
            throw interrupted;
          } catch (Exception cleanUpError) {
            System.err.println("Ignoring failed cleanup of stale test resources: " + cleanUpError);
          }
        }
        sleeper.sleep(next);
        waited += next;
      }
    }
  }

  /** Whether the error is HTTP 456 from a create request, so that nothing was created. */
  static boolean isQuotaExceeded(Exception exception) {
    if (exception instanceof QuotaExceededException) {
      return true;
    }
    String jobId = null;
    if (exception instanceof ExampleDocumentJobException) {
      jobId = ((ExampleDocumentJobException) exception).getJobId();
    } else if (exception instanceof TranslationMemoryJobException) {
      jobId = ((TranslationMemoryJobException) exception).getJobId();
    } else {
      return false;
    }
    return jobId == null && exception.getCause() instanceof QuotaExceededException;
  }

  /** Whether this suite left the resource behind: it has our prefix and is older than an hour. */
  static boolean isStale(String name, Date creationTime, Date now) {
    return name != null
        && name.startsWith(NAME_PREFIX)
        && creationTime != null
        && now.getTime() - creationTime.getTime() > STALE_AGE_MILLIS;
  }

  static void deleteStaleExampleDocuments(DeepLClient client) throws Exception {
    deleteStale(
        page -> client.listExampleDocuments(page, 100),
        ExampleDocumentInfo::getName,
        ExampleDocumentInfo::getCreationTime,
        ExampleDocumentInfo::getExampleDocumentId,
        client::deleteExampleDocument);
  }

  static void deleteStaleTranslationMemories(DeepLClient client) throws Exception {
    deleteStale(
        page -> client.listTranslationMemories(page, 100),
        TranslationMemoryInfo::getName,
        TranslationMemoryInfo::getCreationTime,
        TranslationMemoryInfo::getTranslationMemoryId,
        client::deleteTranslationMemory);
  }

  private static <T> void deleteStale(
      Lister<T> lister,
      Function<T, String> name,
      Function<T, Date> creationTime,
      Function<T, String> id,
      Deleter deleter)
      throws Exception {
    Date now = new Date();
    List<String> stale = new ArrayList<>();
    for (int page = 0; page < 20; page++) {
      List<T> items = lister.list(page);
      if (items.isEmpty()) {
        break;
      }
      for (T item : items) {
        if (isStale(name.apply(item), creationTime.apply(item), now)) {
          stale.add(id.apply(item));
        }
      }
    }
    for (String staleId : stale) {
      try {
        deleter.delete(staleId);
      } catch (NotFoundException ignored) {
        // Another run deleted it first.
      }
    }
  }
}
