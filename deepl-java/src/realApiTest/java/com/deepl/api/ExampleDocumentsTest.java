// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

class ExampleDocumentsTest {
  private static final Duration JOB_TIMEOUT = Duration.ofSeconds(120);

  @TempDir Path tempDir;

  @Test
  @Timeout(value = 600, unit = TimeUnit.SECONDS)
  void sendsTheExampleDocumentRequestsImportGetListAndDelete() throws Exception {
    DeepLClient client = RealApiClient.createClient();
    String name = RealApiNames.getUniqueName("example-document");
    File file =
        Fixtures.writeFile(
            tempDir.resolve("newsletter.txt").toFile(),
            "Liebe Mitglieder, herzlich willkommen zu unserem monatlichen Newsletter. "
                + "In dieser Ausgabe berichten wir über die Jahresversammlung.");
    String exampleDocumentId = null;
    try {
      ExampleDocumentJob job =
          QuotaRetry.retryWhileQuotaExceeded(
              () ->
                  client.importExampleDocumentFromFilepath(
                      file,
                      new ImportExampleDocumentOptions()
                          .setDisplayName(name)
                          .setTimeout(JOB_TIMEOUT)),
              () -> QuotaRetry.deleteStaleExampleDocuments(client));
      exampleDocumentId = job.getExampleDocumentId();
      assertEquals(ExampleDocumentJobResult.Status.Completed, job.getStatus());
      assertNotNull(exampleDocumentId);
      String id = exampleDocumentId;

      ExampleDocumentInfo fetched = client.getExampleDocument(id);
      assertEquals(id, fetched.getExampleDocumentId());
      assertEquals(name, fetched.getName());

      boolean listed = false;
      for (int page = 0; !listed && page < 20; page++) {
        List<ExampleDocumentInfo> documents = client.listExampleDocuments(page, 100);
        if (documents.isEmpty()) {
          break;
        }
        listed =
            documents.stream().anyMatch(document -> document.getExampleDocumentId().equals(id));
      }
      assertTrue(listed);

      client.deleteExampleDocument(fetched);
      exampleDocumentId = null;
    } finally {
      if (exampleDocumentId != null) {
        try {
          client.deleteExampleDocument(exampleDocumentId);
        } catch (NotFoundException ignored) {
          // Already gone
        }
      }
    }
  }
}
