// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.absent;
import static com.github.tomakehurst.wiremock.client.WireMock.anyRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.anyUrl;
import static com.github.tomakehurst.wiremock.client.WireMock.binaryEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.delete;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.matching;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.put;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.io.TempDir;

class ExampleDocumentsTest {
  @RegisterExtension static OfflineServer wm = new OfflineServer();

  private static final String DOCUMENT_ID = "32f1815a-be0b-4ed8-9e73-d375f0131295";
  private static final String DOCUMENT =
      "{\"example_document_id\":\""
          + DOCUMENT_ID
          + "\",\"name\":\"Member newsletter\",\"source_language\":\"de\","
          + "\"creation_time\":\"2026-11-19T09:38:46.107Z\"}";
  private static final String TEXT = "Liebe Mitglieder, willkommen zum Newsletter.";

  private static String job(String status, String extra) {
    return "{\"job_id\":\"j1\",\"product\":\"example_document\",\"operation\":\"import\","
        + "\"creation_time\":\"2026-11-19T09:37:09.355Z\","
        + "\"updated_time\":\"2026-11-19T09:38:46.107Z\","
        + "\"source_file\":{\"content_type\":\"text/plain\",\"content_length\":1070},"
        + "\"parameters\":{\"display_name\":\"Member newsletter\"},"
        + "\"results\":[{\"status\":\""
        + status
        + "\""
        + extra
        + "}]}";
  }

  @TempDir Path tempDir;

  private final DeepLClient client = OfflineClient.createClient(wm);

  private String storageUrl() {
    return wm.baseUrl() + "/storage";
  }

  private File textFile() throws IOException {
    return Fixtures.writeFile(tempDir.resolve("newsletter.txt").toFile(), TEXT);
  }

  @Test
  void sendsOnlyTheSourceFileWhenCreatingAnImportWithoutOptions() throws Exception {
    wm.stubFor(
        post("/v3/example_documents/import")
            .withHeader("Content-Type", equalTo("application/json"))
            .withRequestBody(
                equalToJson(
                    "{\"source_file\":{\"file_name\":\"newsletter.txt\",\"content_length\":1070}}"))
            .willReturn(
                aResponse()
                    .withStatus(202)
                    .withHeader("Content-Type", "application/json")
                    .withBody(
                        "{\"job_id\":\"31909c14-3f7e-4a1f-8b08-38f04ced7f45\","
                            + "\"upload_url\":\"https://assets.deepl.com/upload/31909c14\","
                            + "\"expires_at\":\"2026-11-19T09:52:09.410Z\"}")));
    ExampleDocumentImport created = client.createExampleDocumentImport("newsletter.txt", 1070);
    assertEquals("31909c14-3f7e-4a1f-8b08-38f04ced7f45", created.getJobId());
    assertEquals("https://assets.deepl.com/upload/31909c14", created.getUploadUrl());
    assertEquals(1795081929410L, created.getExpiresAt().getTime());
  }

  @Test
  void sendsTheContentTypeAndDisplayNameWhenCreatingAnImport() throws Exception {
    wm.stubFor(
        post("/v3/example_documents/import")
            .withRequestBody(
                equalToJson(
                    "{\"source_file\":{\"file_name\":\"newsletter.txt\",\"content_length\":1070,"
                        + "\"content_type\":\"text/plain\"},"
                        + "\"parameters\":{\"display_name\":\"Member newsletter\"}}"))
            .willReturn(okJson("{\"job_id\":\"j1\",\"upload_url\":\"u\"}")));
    client.createExampleDocumentImport(
        "newsletter.txt",
        1070,
        new CreateExampleDocumentImportOptions()
            .setContentType("text/plain")
            .setDisplayName("Member newsletter"));
  }

  @Test
  void throwsIllegalArgumentBeforeAnyRequestWhenAnArgumentIsInvalid() {
    List<Executable> calls =
        java.util.Arrays.asList(
            () -> client.createExampleDocumentImport("", 100),
            () -> client.createExampleDocumentImport("newsletter.txt", 0),
            () -> client.getExampleDocument(""),
            () -> client.deleteExampleDocument(""),
            () -> client.getExampleDocumentJob(""));
    for (Executable call : calls) {
      assertThrows(IllegalArgumentException.class, call);
    }
    wm.verify(0, anyRequestedFor(anyUrl()));
  }

  @Test
  void sendsNoQueryWhenListingWithoutParameters() throws Exception {
    wm.stubFor(
        get(urlEqualTo("/v3/example_documents"))
            .withHeader("Content-Type", absent())
            .willReturn(okJson("{\"example_documents\":[],\"total_count\":0}")));
    assertTrue(client.listExampleDocuments().isEmpty());
  }

  @Test
  void sendsPageParametersWhenListing() throws Exception {
    wm.stubFor(
        get(urlEqualTo("/v3/example_documents?page=2&page_size=25"))
            .willReturn(okJson("{\"example_documents\":[]}")));
    client.listExampleDocuments(2, 25);
  }

  @Test
  void parsesTheListOfExampleDocuments() throws Exception {
    wm.stubFor(
        get(urlEqualTo("/v3/example_documents"))
            .willReturn(
                okJson(
                    "{\"example_documents\":["
                        + DOCUMENT
                        + ",{\"example_document_id\":\"2c4f8a16-7d3b-4e59-a1c0-6b9d5e8f3a72\","
                        + "\"name\":\"Annual report 2025\",\"source_language\":\"en\","
                        + "\"creation_time\":\"2026-10-15T09:40:40.922Z\",\"unknown\":1}],"
                        + "\"total_count\":2}")));
    List<ExampleDocumentInfo> documents = client.listExampleDocuments();
    assertEquals(2, documents.size());
    ExampleDocumentInfo first = documents.get(0);
    assertEquals(DOCUMENT_ID, first.getExampleDocumentId());
    assertEquals("Member newsletter", first.getName());
    assertEquals("de", first.getSourceLanguage());
    assertEquals(1795081126107L, first.getCreationTime().getTime());
    assertEquals("Annual report 2025", documents.get(1).getName());
  }

  @Test
  void getsAndDeletesByIdOrObject() throws Exception {
    wm.stubFor(get("/v3/example_documents/" + DOCUMENT_ID).willReturn(okJson(DOCUMENT)));
    wm.stubFor(
        delete("/v3/example_documents/" + DOCUMENT_ID).willReturn(aResponse().withStatus(204)));
    ExampleDocumentInfo fetched = client.getExampleDocument(DOCUMENT_ID);
    assertEquals("Member newsletter", fetched.getName());
    assertEquals(DOCUMENT_ID, client.getExampleDocument(fetched).getExampleDocumentId());
    client.deleteExampleDocument(DOCUMENT_ID);
    client.deleteExampleDocument(fetched);
    wm.verify(2, com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor(anyUrl()));
    wm.verify(2, com.github.tomakehurst.wiremock.client.WireMock.deleteRequestedFor(anyUrl()));
  }

  @Test
  void throwsNotFoundWhenTheExampleDocumentIsUnknown() {
    wm.stubFor(get("/v3/example_documents/" + DOCUMENT_ID).willReturn(aResponse().withStatus(404)));
    assertThrows(NotFoundException.class, () -> client.getExampleDocument(DOCUMENT_ID));
  }

  @Test
  void parsesACompletedJob() throws Exception {
    wm.stubFor(
        get("/v3/example_documents/jobs/j1")
            .withHeader("Content-Type", absent())
            .willReturn(
                okJson(
                    job(
                        "completed",
                        ",\"example_document_id\":\""
                            + DOCUMENT_ID
                            + "\",\"skipped_chunk_count\":3000000000"))));
    ExampleDocumentJob job = client.getExampleDocumentJob("j1");
    assertEquals("j1", job.getJobId());
    assertEquals("example_document", job.getProduct());
    assertEquals("import", job.getOperation());
    assertEquals("Member newsletter", job.getDisplayName());
    assertEquals("text/plain", job.getSourceContentType());
    assertEquals(1070L, job.getSourceContentLength());
    assertEquals(ExampleDocumentJobResult.Status.Completed, job.getStatus());
    assertEquals(DOCUMENT_ID, job.getExampleDocumentId());
    assertEquals(Long.valueOf(3000000000L), job.getResult().getSkippedChunkCount());
    assertTrue(job.done());
    assertTrue(job.ok());
  }

  @Test
  void parsesAFailedJobWithItsErrorMessage() throws Exception {
    wm.stubFor(
        get("/v3/example_documents/jobs/j1")
            .willReturn(
                okJson(
                    job(
                        "failed",
                        ",\"error\":{\"message\":\"The uploaded document could not be read.\"}"))));
    ExampleDocumentJob job = client.getExampleDocumentJob("j1");
    assertEquals(ExampleDocumentJobResult.Status.Failed, job.getStatus());
    assertEquals("The uploaded document could not be read.", job.getResult().getErrorMessage());
    assertNull(job.getExampleDocumentId());
    assertFalse(job.done());
    assertFalse(job.ok());
  }

  @Test
  void keepsAnUnknownJobStatusAsAString() throws Exception {
    wm.stubFor(get("/v3/example_documents/jobs/j1").willReturn(okJson(job("queued", ""))));
    ExampleDocumentJob job = client.getExampleDocumentJob("j1");
    assertNull(job.getStatus());
    assertEquals("queued", job.getStatusString());
    assertFalse(job.done());
    assertTrue(job.ok());
  }

  @Test
  void readsAJobByIdOrObject() throws Exception {
    wm.stubFor(get("/v3/example_documents/jobs/j1").willReturn(okJson(job("completed", ""))));
    ExampleDocumentJob job = client.getExampleDocumentJob("j1");
    assertEquals("j1", client.getExampleDocumentJob(job).getJobId());
    assertTrue(client.waitUntilExampleDocumentJobDone(job).done());
    assertTrue(client.waitUntilExampleDocumentJobDone(job, Duration.ofSeconds(1)).done());
  }

  @Test
  void uploadsTheFileWithTheDefaultContentTypeAndWithoutAuthorization() throws Exception {
    byte[] content = TEXT.getBytes(StandardCharsets.UTF_8);
    wm.stubFor(
        put("/storage")
            .withHeader("Content-Type", equalTo("application/octet-stream"))
            .withHeader("Authorization", absent())
            .withHeader("User-Agent", matching("deepl-java/.*"))
            .withRequestBody(binaryEqualTo(content))
            .willReturn(aResponse().withStatus(200)));
    client.uploadExampleDocumentFile(new ExampleDocumentImport("j1", storageUrl(), null), content);
  }

  @Test
  void importsAFileByCreatingUploadingAndWaiting() throws Exception {
    File file = textFile();
    int length = TEXT.getBytes(StandardCharsets.UTF_8).length;
    wm.stubFor(
        post("/v3/example_documents/import")
            .withRequestBody(
                equalToJson(
                    "{\"source_file\":{\"file_name\":\"newsletter.txt\",\"content_length\":"
                        + length
                        + ",\"content_type\":\"text/plain\"},"
                        + "\"parameters\":{\"display_name\":\"Member newsletter\"},"
                        + "\"extra\":\"value\"}"))
            .willReturn(okJson("{\"job_id\":\"j1\",\"upload_url\":\"" + storageUrl() + "\"}")));
    wm.stubFor(
        put("/storage")
            .withHeader("Content-Type", equalTo("text/plain"))
            .withRequestBody(binaryEqualTo(TEXT.getBytes(StandardCharsets.UTF_8)))
            .willReturn(aResponse().withStatus(200)));
    wm.stubFor(
        get("/v3/example_documents/jobs/j1")
            .willReturn(
                okJson(job("completed", ",\"example_document_id\":\"" + DOCUMENT_ID + "\""))));
    ExampleDocumentJob finished =
        client.importExampleDocumentFromFilepath(
            file,
            new ImportExampleDocumentOptions()
                .setDisplayName("Member newsletter")
                .setContentType("text/plain")
                .setExtraBodyParameters(Collections.singletonMap("extra", "value")));
    assertEquals(DOCUMENT_ID, finished.getExampleDocumentId());
  }

  @Test
  void wrapsAFailedImportJobWithItsId() throws Exception {
    File file = textFile();
    wm.stubFor(
        post("/v3/example_documents/import")
            .willReturn(okJson("{\"job_id\":\"j1\",\"upload_url\":\"" + storageUrl() + "\"}")));
    wm.stubFor(put("/storage").willReturn(aResponse().withStatus(200)));
    wm.stubFor(
        get("/v3/example_documents/jobs/j1")
            .willReturn(okJson(job("failed", ",\"error\":{\"message\":\"unreadable\"}"))));
    ExampleDocumentJobException thrown =
        assertThrows(
            ExampleDocumentJobException.class,
            () -> client.importExampleDocumentFromFilepath(file));
    assertEquals("j1", thrown.getJobId());
    assertEquals(ExampleDocumentJobResult.Status.Failed, thrown.getJob().getStatus());
    assertEquals("unreadable", thrown.getMessage());
    assertEquals(DeepLException.class, thrown.getCause().getClass());
  }

  @Test
  void wrapsAFailedUploadWithTheJobIdButNoJob() throws Exception {
    File file = textFile();
    wm.stubFor(
        post("/v3/example_documents/import")
            .willReturn(okJson("{\"job_id\":\"j1\",\"upload_url\":\"" + storageUrl() + "\"}")));
    wm.stubFor(put("/storage").willReturn(aResponse().withStatus(403)));
    ExampleDocumentJobException thrown =
        assertThrows(
            ExampleDocumentJobException.class,
            () -> client.importExampleDocumentFromFilepath(file));
    assertEquals("j1", thrown.getJobId());
    assertNull(thrown.getJob());
    assertEquals(403, thrown.getHttpStatusCode());
  }

  @Test
  void wrapsAFailedImportCreateWithoutJobIdAndCopiesItsStatus() throws Exception {
    File file = textFile();
    wm.stubFor(post("/v3/example_documents/import").willReturn(aResponse().withStatus(403)));
    ExampleDocumentJobException thrown =
        assertThrows(
            ExampleDocumentJobException.class,
            () -> client.importExampleDocumentFromFilepath(file));
    assertNull(thrown.getJobId());
    assertNull(thrown.getJob());
    assertTrue(thrown.getCause() instanceof AuthorizationException);
    assertEquals(403, thrown.getHttpStatusCode());
    assertFalse(thrown.getShouldRetry());
  }

  @Test
  void wrapsATimeoutWithTheLastFetchedJob() throws Exception {
    File file = textFile();
    wm.stubFor(
        post("/v3/example_documents/import")
            .willReturn(okJson("{\"job_id\":\"j1\",\"upload_url\":\"" + storageUrl() + "\"}")));
    wm.stubFor(put("/storage").willReturn(aResponse().withStatus(200)));
    wm.stubFor(get("/v3/example_documents/jobs/j1").willReturn(okJson(job("awaiting_input", ""))));
    ExampleDocumentJobException thrown =
        assertThrows(
            ExampleDocumentJobException.class,
            () ->
                client.importExampleDocumentFromFilepath(
                    file, new ImportExampleDocumentOptions().setTimeout(Duration.ofSeconds(1))));
    assertTrue(thrown.getMessage().contains("Manual timeout of 1s exceeded"));
    assertEquals("j1", thrown.getJobId());
    assertEquals("awaiting_input", thrown.getJob().getStatusString());
  }

  @Test
  void wrapsAnEmptyFileBeforeAnyRequest() throws Exception {
    File file = Fixtures.writeFile(tempDir.resolve("empty.txt").toFile(), "");
    ExampleDocumentJobException thrown =
        assertThrows(
            ExampleDocumentJobException.class,
            () -> client.importExampleDocumentFromFilepath(file));
    assertNull(thrown.getJobId());
    assertTrue(thrown.getCause() instanceof IllegalArgumentException);
    wm.verify(0, anyRequestedFor(anyUrl()));
  }

  @Test
  void wrapsTheIOExceptionWhenTheImportFileCannotBeRead() {
    ExampleDocumentJobException thrown =
        assertThrows(
            ExampleDocumentJobException.class,
            () -> client.importExampleDocumentFromFilepath(tempDir.toFile()));
    assertTrue(thrown.getCause() instanceof IOException);
    assertNull(thrown.getJobId());
    wm.verify(0, anyRequestedFor(anyUrl()));
  }

  @Test
  void throwsIllegalArgumentUnwrappedWhenTheImportFileDoesNotExist() {
    assertThrows(
        IllegalArgumentException.class,
        () -> client.importExampleDocumentFromFilepath(tempDir.resolve("missing.txt").toFile()));
    wm.verify(0, anyRequestedFor(anyUrl()));
  }

  @Test
  void throwsIllegalArgumentForAnObjectWithoutId() {
    ExampleDocumentInfo noId = new ExampleDocumentInfo(null, "n", "de", new Date());
    assertThrows(IllegalArgumentException.class, () -> client.getExampleDocument(noId));
    assertThrows(IllegalArgumentException.class, () -> client.deleteExampleDocument(noId));
    assertThrows(
        IllegalArgumentException.class,
        () -> new TranslationCustomizations().setExampleDocumentIds(noId));
    wm.verify(0, anyRequestedFor(anyUrl()));
  }
}
