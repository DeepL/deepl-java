// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

import static com.github.tomakehurst.wiremock.client.WireMock.aMultipart;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.binaryEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.matching;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.tomakehurst.wiremock.client.MappingBuilder;
import com.github.tomakehurst.wiremock.http.Fault;
import com.github.tomakehurst.wiremock.http.Request;
import com.github.tomakehurst.wiremock.stubbing.Scenario;
import com.github.tomakehurst.wiremock.stubbing.ServeEvent;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.function.ThrowingConsumer;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@SuppressWarnings("deprecation") // also checks the deprecated text options
class TranslateDocumentTest {
  @RegisterExtension static OfflineServer wm = new OfflineServer();

  private static final String HANDLE = "{\"document_id\":\"D1\",\"document_key\":\"K1\"}";
  private static final String DONE =
      "{\"document_id\":\"D1\",\"status\":\"done\",\"billed_characters\":11}";
  private static final DocumentHandle HANDLE_OBJECT = new DocumentHandle("D1", "K1");

  @TempDir Path tempDir;

  private final DeepLClient client = OfflineClient.createClient(wm);

  /** Stubs a document upload that expects exactly the given file and form fields. */
  private void expectUpload(
      String path, String fileName, byte[] content, Map<String, String> fields) {
    MappingBuilder stub =
        post(path)
            .withHeader("Content-Type", matching("multipart/form-data; boundary=.+"))
            .withMultipartRequestBody(
                aMultipart()
                    .withName("file")
                    .withHeader("Content-Disposition", containing("filename=\"" + fileName + "\""))
                    .withBody(binaryEqualTo(content)));
    for (Map.Entry<String, String> field : fields.entrySet()) {
      stub.withMultipartRequestBody(
          aMultipart().withName(field.getKey()).withBody(equalTo(field.getValue())));
    }
    wm.stubFor(stub.willReturn(okJson(HANDLE)));
  }

  private static Map<String, String> fields(String... keysAndValues) {
    Map<String, String> fields = new LinkedHashMap<>();
    for (int i = 0; i < keysAndValues.length; i += 2) {
      fields.put(keysAndValues[i], keysAndValues[i + 1]);
    }
    return fields;
  }

  /** The parts of every request to {@code path}, in order: the stub only checks presence. */
  private void assertPartNames(String path, String... expected) {
    int uploads = 0;
    for (ServeEvent event : wm.getAllServeEvents()) {
      if (!event.getRequest().getUrl().equals(path)) {
        continue;
      }
      uploads++;
      List<String> names = new ArrayList<>();
      for (Request.Part part : event.getRequest().getParts()) {
        names.add(part.getName());
      }
      assertEquals(Arrays.asList(expected), names);
    }
    assertTrue(uploads > 0, "No request to " + path);
  }

  private File writeInput(String name, String content) throws IOException {
    return Fixtures.writeFile(tempDir.resolve(name).toFile(), content);
  }

  @Test
  void sendsTextFileAndLanguagesAsMultipartParts() throws Exception {
    File input = writeInput("example.txt", "proton beam");
    expectUpload(
        "/v2/document",
        "example.txt",
        "proton beam".getBytes(StandardCharsets.UTF_8),
        fields("source_lang", "en", "target_lang", "de"));
    client.translateDocumentUpload(input, "EN", "DE");
    assertPartNames("/v2/document", "file", "source_lang", "target_lang");
  }

  @Test
  void sendsBinaryFileBytesUnchanged() throws Exception {
    byte[] bytes = new byte[] {0x50, 0x4b, 0x03, 0x04, (byte) 0xff, 0x00, (byte) 0x80, 0x0d, 0x0a};
    File input = tempDir.resolve("example.docx").toFile();
    java.nio.file.Files.write(input.toPath(), bytes);
    expectUpload("/v2/document", "example.docx", bytes, fields("target_lang", "de"));
    client.translateDocumentUpload(input, null, "de");
    assertPartNames("/v2/document", "file", "target_lang");
  }

  @Test
  void sendsAllDocumentOptionsInOrder() throws Exception {
    File input = writeInput("example.txt", "a");
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields(
            "source_lang", "en",
            "target_lang", "de",
            "formality", "prefer_more",
            "glossary_id", "g1",
            "style_id", "s1",
            "style_profile_id", "sp1",
            "translation_memory_id", "tm1",
            "translation_memory_threshold", "80",
            "output_format", "pdf"));
    client.translateDocumentUpload(
        input,
        "en",
        "de",
        new DocumentTranslationOptions()
            .setFormality(Formality.PreferMore)
            .setGlossary("g1")
            .setStyleRule("s1")
            .setStyleProfile("sp1")
            .setTranslationMemory("tm1")
            .setTranslationMemoryThreshold(80)
            .setOutputFormat("pdf"));
    assertPartNames(
        "/v2/document",
        "file",
        "source_lang",
        "target_lang",
        "formality",
        "glossary_id",
        "style_id",
        "style_profile_id",
        "translation_memory_id",
        "translation_memory_threshold",
        "output_format");
  }

  @Test
  void sendsEnableWatermarkWithOutputFormat() throws Exception {
    File input = writeInput("example.txt", "a");
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields("target_lang", "de", "output_format", "docx", "enable_watermark", "true"));
    client.translateDocumentUpload(
        input,
        null,
        "de",
        new DocumentTranslationOptions().setOutputFormat("docx").setEnableWatermark(true));
    assertPartNames("/v2/document", "file", "target_lang", "output_format", "enable_watermark");
  }

  @Test
  void sendsEnableWatermarkFalseWhenExplicitlyDisabled() throws Exception {
    File input = writeInput("example.txt", "a");
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields("target_lang", "de", "enable_watermark", "false"));
    client.translateDocumentUpload(
        input, null, "de", new DocumentTranslationOptions().setEnableWatermark(false));
    assertPartNames("/v2/document", "file", "target_lang", "enable_watermark");
  }

  @Test
  void omitsEnableWatermarkWhenUnset() throws Exception {
    File input = writeInput("example.txt", "a");
    DocumentTranslationOptions options = new DocumentTranslationOptions().setOutputFormat("docx");
    assertNull(options.getEnableWatermark());
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields("target_lang", "de", "output_format", "docx"));
    client.translateDocumentUpload(input, null, "de", options);
    assertPartNames("/v2/document", "file", "target_lang", "output_format");
  }

  @Test
  void sendsGlossaryIdsJoinedByCommaAndExtraBodyParametersLast() throws Exception {
    File input = writeInput("example.txt", "a");
    Map<String, String> extra = new LinkedHashMap<>();
    extra.put("target_lang", "fr");
    extra.put("debug", "1");
    DocumentTranslationOptions options =
        new DocumentTranslationOptions().setExtraBodyParameters(extra).setGlossaryIds("g1", "g2");
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields("source_lang", "en", "glossary_ids", "g1,g2", "target_lang", "fr", "debug", "1"));
    client.translateDocumentUpload(input, "en", "de", options);
    assertPartNames("/v2/document", "file", "source_lang", "glossary_ids", "target_lang", "debug");
  }

  @Test
  void sendsExtraBodyParametersAsStringsWithCollectionsCommaJoined() throws Exception {
    File input = writeInput("example.txt", "a");
    Map<String, Object> extra = new LinkedHashMap<>();
    extra.put("enable_watermark", true);
    extra.put("beta_ids", Arrays.asList("x", "y"));
    extra.put("output_format", null);
    DocumentTranslationOptions options =
        new DocumentTranslationOptions().setOutputFormat("docx").setExtraBodyParameters(extra);
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields("target_lang", "de", "enable_watermark", "true", "beta_ids", "x,y"));
    client.translateDocumentUpload(input, null, "de", options);
    assertPartNames("/v2/document", "file", "target_lang", "enable_watermark", "beta_ids");
  }

  @Test
  void sendsTheIdsOfAStyleRuleAndATranslationMemory() throws Exception {
    File input = writeInput("example.txt", "a");
    StyleRuleInfo rule =
        new StyleRuleInfo(
            "s2", "n", new java.util.Date(), new java.util.Date(), "de", 1, null, null);
    TranslationMemoryInfo memory =
        new TranslationMemoryInfo("tm2", "n", "en", Arrays.asList("de"), 1);
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields("target_lang", "de", "style_id", "s2", "translation_memory_id", "tm2"));
    client.translateDocumentUpload(
        input,
        null,
        "de",
        new DocumentTranslationOptions().setStyleRule(rule).setTranslationMemory(memory));
    assertPartNames("/v2/document", "file", "target_lang", "style_id", "translation_memory_id");
  }

  @Test
  void sendsStyleProfileIdAsOneField() throws Exception {
    File input = writeInput("example.txt", "a");
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields("target_lang", "de", "style_profile_id", "sp1"));
    client.translateDocumentUpload(
        input, null, "de", new DocumentTranslationOptions().setStyleProfile("sp1"));
    assertPartNames("/v2/document", "file", "target_lang", "style_profile_id");
  }

  @Test
  void sendsTheIdOfAStyleProfile() throws Exception {
    File input = writeInput("example.txt", "a");
    StyleProfile profile =
        new StyleProfile("sp2", "n", null, null, null, null, null, false, null, null);
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields("target_lang", "de", "style_profile_id", "sp2"));
    client.translateDocumentUpload(
        input, null, "de", new DocumentTranslationOptions().setStyleProfile(profile));
    assertPartNames("/v2/document", "file", "target_lang", "style_profile_id");
  }

  @Test
  void omitsStyleProfileIdWhenUnset() throws Exception {
    File input = writeInput("example.txt", "a");
    DocumentTranslationOptions options = new DocumentTranslationOptions().setStyleRule("s1");
    assertNull(options.getStyleProfileId());
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields("target_lang", "de", "style_id", "s1"));
    client.translateDocumentUpload(input, null, "de", options);
    assertPartNames("/v2/document", "file", "target_lang", "style_id");
  }

  @Test
  void throwsIllegalArgumentWhenDocumentGlossaryHasNoSourceLanguage() throws Exception {
    File input = writeInput("in.txt", "Hello");
    IllegalArgumentException thrown =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                client.translateDocumentUpload(
                    input, null, "de", new DocumentTranslationOptions().setGlossary("g1")));
    assertEquals("sourceLang is required if using a glossary", thrown.getMessage());
    thrown =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                client.translateDocumentUpload(
                    input, null, "de", new DocumentTranslationOptions().setGlossaryIds("g1")));
    assertEquals("sourceLang is required if using glossaries", thrown.getMessage());
    assertTrue(wm.getAllServeEvents().isEmpty());
  }

  @Test
  void unsetsAResourceOptionGivenNull() {
    DocumentTranslationOptions document =
        new DocumentTranslationOptions()
            .setGlossary("g1")
            .setGlossary((IGlossary) null)
            .setStyleRule("s1")
            .setStyleRule((StyleRuleInfo) null)
            .setStyleProfile("p1")
            .setStyleProfile((StyleProfile) null)
            .setTranslationMemory("t1")
            .setTranslationMemory((TranslationMemoryInfo) null)
            .setGlossaryIds("g1")
            .setGlossaryIds((String[]) null);
    TextTranslationOptions text =
        new TextTranslationOptions()
            .setGlossary("g1")
            .setGlossary((IGlossary) null)
            .setStyleRule("s1")
            .setStyleRule((StyleRuleInfo) null)
            .setStyleProfile("p1")
            .setStyleProfile((StyleProfile) null)
            .setTranslationMemory("t1")
            .setTranslationMemory((TranslationMemoryInfo) null)
            .setGlossaryIds("g1")
            .setGlossaryIds((String[]) null);
    for (String id :
        Arrays.asList(
            document.getGlossaryId(),
            document.getStyleId(),
            document.getStyleProfileId(),
            document.getTranslationMemoryId(),
            text.getGlossaryId(),
            text.getStyleId(),
            text.getStyleProfileId(),
            text.getTranslationMemoryId())) {
      assertNull(id);
    }
    assertNull(document.getGlossaryIds());
    assertNull(text.getGlossaryIds());
  }

  @Test
  void rejectsAnEmptyIdAnObjectWithoutIdAndAnEmptyGlossaryIdsEntry() {
    DocumentTranslationOptions document = new DocumentTranslationOptions();
    TextTranslationOptions text = new TextTranslationOptions();
    GlossaryInfo glossary = new GlossaryInfo(null, "n", true, "en", "de", new java.util.Date(), 1);
    StyleRuleInfo rule =
        new StyleRuleInfo(
            null, "n", new java.util.Date(), new java.util.Date(), "de", 1, null, null);
    StyleProfile profile =
        new StyleProfile("", "n", null, null, null, null, null, false, null, null);
    TranslationMemoryInfo memory =
        new TranslationMemoryInfo(null, "n", "en", Arrays.asList("de"), 1);
    for (Executable call :
        Arrays.<Executable>asList(
            () -> document.setGlossary(""),
            () -> document.setGlossary(glossary),
            () -> document.setStyleRule(""),
            () -> document.setStyleRule(rule),
            () -> document.setStyleProfile(""),
            () -> document.setStyleProfile(profile),
            () -> document.setTranslationMemory(""),
            () -> document.setTranslationMemory(memory),
            () -> document.setGlossaryIds(Arrays.asList("g1", "")),
            () -> document.setGlossaryIds("g1", ""),
            () -> document.setGlossaryIds(glossary),
            () -> text.setGlossaryIds(Arrays.asList("g1", "")),
            () -> text.setGlossaryIds("g1", ""),
            () -> text.setGlossaryIds(glossary))) {
      assertThrows(IllegalArgumentException.class, call);
    }
  }

  static Stream<Arguments> glossaryIdsWithANullEntry() {
    GlossaryInfo glossary = new GlossaryInfo("g1", "n", true, "en", "de", new java.util.Date(), 1);
    return Stream.<Executable>of(
            () -> new DocumentTranslationOptions().setGlossaryIds(Arrays.asList("g1", null)),
            () -> new DocumentTranslationOptions().setGlossaryIds("g1", null),
            () -> new DocumentTranslationOptions().setGlossaryIds(glossary, (IGlossary) null),
            () -> new DocumentTranslationOptions().setGlossaryIds(glossary, (IGlossary[]) null),
            () -> new TextTranslationOptions().setGlossaryIds(Arrays.asList("g1", null)),
            () -> new TextTranslationOptions().setGlossaryIds("g1", null),
            () -> new TextTranslationOptions().setGlossaryIds((IGlossary) null),
            () -> new TextTranslationOptions().setGlossaryIds(glossary, (IGlossary[]) null))
        .map(Arguments::of);
  }

  @ParameterizedTest
  @MethodSource("glossaryIdsWithANullEntry")
  void throwsNullPointerExceptionForANullGlossaryIdsEntry(Executable call) {
    assertEquals("glossaryIds", assertThrows(NullPointerException.class, call).getMessage());
  }

  @Test
  void sendsStreamUploadsToThePathWithoutATrailingSlash() throws Exception {
    expectUpload(
        "/v2/document",
        "stream.txt",
        "abc".getBytes(StandardCharsets.UTF_8),
        fields("target_lang", "de"));
    DocumentHandle handle =
        client.translateDocumentUpload(
            new ByteArrayInputStream("abc".getBytes(StandardCharsets.UTF_8)),
            "stream.txt",
            null,
            "de");
    assertPartNames("/v2/document", "file", "target_lang");
    assertEquals("D1", handle.getDocumentId());
    assertEquals("K1", handle.getDocumentKey());
  }

  @Test
  void sendsTheDocumentKeyWhenAskingForTheStatus() throws Exception {
    wm.stubFor(
        post("/v2/document/D1")
            .withHeader("Content-Type", equalTo("application/x-www-form-urlencoded"))
            .withRequestBody(FormBody.of("document_key", "K1"))
            .willReturn(
                okJson(
                    "{\"document_id\":\"D1\",\"status\":\"translating\","
                        + "\"seconds_remaining\":7,\"billed_characters\":3}")));
    DocumentStatus status = client.translateDocumentGetStatus(HANDLE_OBJECT);
    assertEquals(DocumentStatus.StatusCode.Translating, status.getStatus());
    assertTrue(status.ok());
    assertFalse(status.done());
    assertEquals(7L, status.getSecondsRemaining());
    assertEquals(3L, status.getBilledCharacters());
  }

  @Test
  void parsesErrorStatusAsNotOk() throws Exception {
    wm.stubFor(
        post("/v2/document/D1")
            .willReturn(
                okJson(
                    "{\"document_id\":\"D1\",\"status\":\"error\",\"error_message\":\"boom\"}")));
    DocumentStatus status = client.translateDocumentGetStatus(HANDLE_OBJECT);
    assertFalse(status.ok());
    assertFalse(status.done());
    assertEquals("boom", status.getErrorMessage());
  }

  @Test
  void pollsTheStatusUntilTheDocumentIsDone() throws Exception {
    wm.stubFor(
        post("/v2/document/D1")
            .inScenario("poll")
            .whenScenarioStateIs(Scenario.STARTED)
            .willSetStateTo("translating")
            .willReturn(okJson("{\"document_id\":\"D1\",\"status\":\"queued\"}")));
    wm.stubFor(
        post("/v2/document/D1")
            .inScenario("poll")
            .whenScenarioStateIs("translating")
            .willReturn(okJson(DONE)));
    DocumentStatus status = client.translateDocumentWaitUntilDone(HANDLE_OBJECT);
    assertTrue(status.done());
    assertEquals(11L, status.getBilledCharacters());
  }

  @Test
  void throwsDeepLExceptionWithTheErrorMessageWhenWaitingForAFailedDocument() {
    wm.stubFor(
        post("/v2/document/D1")
            .willReturn(
                okJson(
                    "{\"document_id\":\"D1\",\"status\":\"error\",\"error_message\":\"boom\"}")));
    DeepLException thrown =
        assertThrows(
            DeepLException.class, () -> client.translateDocumentWaitUntilDone(HANDLE_OBJECT));
    assertEquals("boom", thrown.getMessage());
  }

  @Test
  void throwsDeepLExceptionWithAGenericMessageWhenAFailedDocumentHasNoErrorMessage() {
    wm.stubFor(
        post("/v2/document/D1")
            .willReturn(okJson("{\"document_id\":\"D1\",\"status\":\"error\"}")));
    DeepLException thrown =
        assertThrows(
            DeepLException.class, () -> client.translateDocumentWaitUntilDone(HANDLE_OBJECT));
    assertEquals("Unknown error", thrown.getMessage());
  }

  @Test
  void sendsTheDocumentKeyWhenDownloadingTheResultToAStream() throws Exception {
    byte[] bytes = new byte[] {0x00, (byte) 0xff, 0x7f, (byte) 0x80, 0x0a};
    wm.stubFor(
        post("/v2/document/D1/result")
            .withHeader("Content-Type", equalTo("application/x-www-form-urlencoded"))
            .withRequestBody(FormBody.of("document_key", "K1"))
            .willReturn(aResponse().withStatus(200).withBody(bytes)));
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    client.translateDocumentDownload(HANDLE_OBJECT, output);
    assertArrayEquals(bytes, output.toByteArray());
  }

  @Test
  void sendsTheDocumentKeyWhenDownloadingTheResultToAFile() throws Exception {
    wm.stubFor(
        post("/v2/document/D1/result")
            .withRequestBody(FormBody.of("document_key", "K1"))
            .willReturn(aResponse().withStatus(200).withBody("Protonenstrahl")));
    File output = tempDir.resolve("out.txt").toFile();
    client.translateDocumentDownload(HANDLE_OBJECT, output);
    assertEquals("Protonenstrahl", Fixtures.readFile(output));
  }

  @Test
  void retriesADownloadWhoseBodyIsCutOffBeforeAnyByteIsWritten() throws Exception {
    wm.stubFor(
        post("/v2/document/D1/result")
            .inScenario("cut off")
            .whenScenarioStateIs(Scenario.STARTED)
            .willSetStateTo("recovered")
            .willReturn(aResponse().withFault(Fault.MALFORMED_RESPONSE_CHUNK)));
    wm.stubFor(
        post("/v2/document/D1/result")
            .inScenario("cut off")
            .whenScenarioStateIs("recovered")
            .willReturn(aResponse().withStatus(200).withBody("Protonenstrahl")));
    DeepLClient retryingClient =
        OfflineClient.createClient(wm, new DeepLClientOptions().setMaxRetries(1));
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    retryingClient.translateDocumentDownload(HANDLE_OBJECT, output);
    assertEquals("Protonenstrahl", output.toString("UTF-8"));
    wm.verify(2, postRequestedFor(urlEqualTo("/v2/document/D1/result")));
  }

  @Test
  void throwsConnectionExceptionWhenTheDownloadedDocumentIsCutOff() {
    wm.stubFor(
        post("/v2/document/D1/result")
            .willReturn(aResponse().withFault(Fault.MALFORMED_RESPONSE_CHUNK)));
    DeepLClient noRetryClient =
        OfflineClient.createClient(wm, new DeepLClientOptions().setMaxRetries(0));
    ConnectionException thrown =
        assertThrows(
            ConnectionException.class,
            () ->
                noRetryClient.translateDocumentDownload(
                    HANDLE_OBJECT, new ByteArrayOutputStream()));
    assertTrue(thrown.getShouldRetry());
  }

  @Test
  void throwsDocumentNotReadyWhenTheResultIsNotAvailableYet() {
    wm.stubFor(post("/v2/document/D1/result").willReturn(aResponse().withStatus(503)));
    assertThrows(
        DocumentNotReadyException.class,
        () -> client.translateDocumentDownload(HANDLE_OBJECT, new ByteArrayOutputStream()));
  }

  @Test
  void throwsDeepLExceptionWithTheStatusWhenTheDownloadIsAnUnfollowedRedirect() {
    wm.stubFor(
        post("/v2/document/D1/result").willReturn(aResponse().withStatus(300).withBody("menu")));
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    DeepLException thrown =
        assertThrows(
            DeepLException.class, () -> client.translateDocumentDownload(HANDLE_OBJECT, output));
    assertEquals(300, thrown.getHttpStatusCode());
    assertEquals(0, output.size());
  }

  @Test
  void mapsTheStatusOfADownloadErrorWithoutBody() {
    wm.stubFor(
        post("/v2/document/D1/result")
            .willReturn(aResponse().withStatus(456).withHeader("Content-Length", "0")));
    QuotaExceededException thrown =
        assertThrows(
            QuotaExceededException.class,
            () -> client.translateDocumentDownload(HANDLE_OBJECT, new ByteArrayOutputStream()));
    assertEquals(456, thrown.getHttpStatusCode());
  }

  @Test
  void throwsNotFoundWhenTheHandleIsUnknown() {
    wm.stubFor(post("/v2/document/D1").willReturn(aResponse().withStatus(404)));
    assertThrows(NotFoundException.class, () -> client.translateDocumentGetStatus(HANDLE_OBJECT));
  }

  @Test
  void uploadsPollsAndDownloadsWhenTranslatingAFile() throws Exception {
    File input = writeInput("example.txt", "proton beam");
    File output = tempDir.resolve("out.txt").toFile();
    expectUpload(
        "/v2/document",
        "example.txt",
        "proton beam".getBytes(StandardCharsets.UTF_8),
        fields("source_lang", "en", "target_lang", "de"));
    wm.stubFor(
        post("/v2/document/D1")
            .withRequestBody(FormBody.of("document_key", "K1"))
            .willReturn(okJson(DONE)));
    wm.stubFor(
        post("/v2/document/D1/result")
            .withRequestBody(FormBody.of("document_key", "K1"))
            .willReturn(aResponse().withStatus(200).withBody("Protonenstrahl")));
    DocumentStatus status = client.translateDocument(input, output, "en", "de");
    assertPartNames("/v2/document", "file", "source_lang", "target_lang");
    assertTrue(status.done());
    assertEquals("Protonenstrahl", Fixtures.readFile(output));
  }

  @Test
  void sendsEnableWatermarkWhenTranslatingAFile() throws Exception {
    File input = writeInput("example.txt", "a");
    File output = tempDir.resolve("out.txt").toFile();
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields("target_lang", "de", "enable_watermark", "true"));
    wm.stubFor(post("/v2/document/D1").willReturn(okJson(DONE)));
    wm.stubFor(
        post("/v2/document/D1/result").willReturn(aResponse().withStatus(200).withBody("b")));
    client.translateDocument(
        input, output, null, "de", new DocumentTranslationOptions().setEnableWatermark(true));
    assertPartNames("/v2/document", "file", "target_lang", "enable_watermark");
  }

  @Test
  void uploadsStreamsToThePathWithoutATrailingSlashWhenTranslatingStreams() throws Exception {
    expectUpload(
        "/v2/document",
        "stream.txt",
        "abc".getBytes(StandardCharsets.UTF_8),
        fields("target_lang", "de"));
    wm.stubFor(post("/v2/document/D1").willReturn(okJson(DONE)));
    wm.stubFor(
        post("/v2/document/D1/result").willReturn(aResponse().withStatus(200).withBody("xyz")));
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    client.translateDocument(
        new ByteArrayInputStream("abc".getBytes(StandardCharsets.UTF_8)),
        "stream.txt",
        output,
        null,
        "de",
        null);
    assertPartNames("/v2/document", "file", "target_lang");
    assertEquals("xyz", new String(output.toByteArray(), StandardCharsets.UTF_8));
  }

  @Test
  void throwsDocumentTranslationExceptionWithTheHandleWhenTheTranslationFails() throws Exception {
    File input = writeInput("example.txt", "a");
    File output = tempDir.resolve("out.txt").toFile();
    wm.stubFor(post("/v2/document").willReturn(okJson(HANDLE)));
    wm.stubFor(
        post("/v2/document/D1")
            .willReturn(
                okJson(
                    "{\"document_id\":\"D1\",\"status\":\"error\","
                        + "\"error_message\":\"Source and target language are equal\"}")));
    DocumentTranslationException thrown =
        assertThrows(
            DocumentTranslationException.class,
            () -> client.translateDocument(input, output, null, "de"));
    assertTrue(thrown.getMessage().contains("Source and target language are equal"));
    assertEquals("D1", thrown.getHandle().getDocumentId());
    assertFalse(output.exists());
  }

  @Test
  void throwsDocumentTranslationExceptionWithoutHandleWhenTheUploadFails() throws Exception {
    File input = writeInput("example.xyz", "a");
    File output = tempDir.resolve("out.xyz").toFile();
    wm.stubFor(
        post("/v2/document")
            .willReturn(aResponse().withStatus(400).withBody("{\"message\":\"Invalid file\"}")));
    DocumentTranslationException thrown =
        assertThrows(
            DocumentTranslationException.class,
            () -> client.translateDocument(input, output, "en", "de"));
    assertNull(thrown.getHandle());
    assertTrue(thrown.getMessage().contains("Invalid file"));
    assertEquals(400, thrown.getHttpStatusCode());
    assertFalse(thrown.getShouldRetry());
  }

  @Test
  void keepsAnExistingOutputFileAndWrapsTheIOExceptionWhenTranslatingAFile() throws Exception {
    File input = writeInput("example.txt", "a");
    File output = writeInput("out.txt", "already here");
    DocumentTranslationException thrown =
        assertThrows(
            DocumentTranslationException.class,
            () -> client.translateDocument(input, output, "en", "de"));
    assertTrue(thrown.getCause() instanceof IOException);
    assertEquals("File already exists at output path", thrown.getCause().getMessage());
    assertNull(thrown.getHandle());
    assertEquals("already here", Fixtures.readFile(output));
    assertTrue(wm.getAllServeEvents().isEmpty());
  }

  @Test
  void wrapsTheFileNotFoundExceptionWhenTheOutputFileCannotBeOpened() throws Exception {
    File input = writeInput("example.txt", "a");
    File output = tempDir.resolve("missing-dir").resolve("out.txt").toFile();
    DocumentTranslationException thrown =
        assertThrows(
            DocumentTranslationException.class,
            () -> client.translateDocument(input, output, "en", "de"));
    assertTrue(thrown.getCause() instanceof FileNotFoundException);
    assertTrue(wm.getAllServeEvents().isEmpty());
  }

  @Test
  void throwsIllegalArgumentBeforeAnyRequestWhenTheInputFileIsMissing() {
    File input = tempDir.resolve("missing.txt").toFile();
    File output = tempDir.resolve("out.txt").toFile();
    assertThrows(
        IllegalArgumentException.class, () -> client.translateDocument(input, output, "en", "de"));
    assertFalse(output.exists());
    assertTrue(wm.getAllServeEvents().isEmpty());
  }

  @Test
  void throwsIllegalArgumentBeforeAnyRequestWhenTheUploadInputFileIsMissing() {
    File input = tempDir.resolve("missing.txt").toFile();
    assertThrows(
        IllegalArgumentException.class, () -> client.translateDocumentUpload(input, "en", "de"));
    assertTrue(wm.getAllServeEvents().isEmpty());
  }

  private static Arguments nullRow(String name, ThrowingConsumer<DeepLClient> call) {
    return Arguments.of(name, call);
  }

  static Stream<Arguments> nullDocumentArguments() {
    File input = new File("missing-input.txt");
    File output = new File("missing-output.txt");
    DocumentHandle handle = new DocumentHandle("d1", "k1");
    InputStream in = new ByteArrayInputStream(new byte[] {'a'});
    OutputStream out = new ByteArrayOutputStream();
    return Stream.of(
        nullRow("inputFile", c -> c.translateDocument((File) null, output, "en", "de")),
        nullRow("outputFile", c -> c.translateDocument(input, (File) null, "en", "de")),
        nullRow(
            "inputStream", c -> c.translateDocument((InputStream) null, "a.txt", out, "en", "de")),
        nullRow("fileName", c -> c.translateDocument(in, null, out, "en", "de")),
        nullRow(
            "outputStream", c -> c.translateDocument(in, "a.txt", (OutputStream) null, "en", "de")),
        nullRow("inputFile", c -> c.translateDocumentUpload((File) null, "en", "de")),
        nullRow(
            "inputStream", c -> c.translateDocumentUpload((InputStream) null, "a.txt", "en", "de")),
        nullRow("fileName", c -> c.translateDocumentUpload(in, null, "en", "de")),
        nullRow("handle", c -> c.translateDocumentGetStatus(null)),
        nullRow("handle", c -> c.translateDocumentWaitUntilDone(null, null)),
        nullRow("handle", c -> c.translateDocumentDownload(null, out)),
        nullRow("outputStream", c -> c.translateDocumentDownload(handle, (OutputStream) null)),
        nullRow("handle", c -> c.translateDocumentDownload(null, output)),
        nullRow("outputFile", c -> c.translateDocumentDownload(handle, (File) null)));
  }

  @ParameterizedTest(name = "{index}: {0}")
  @MethodSource("nullDocumentArguments")
  void throwsNullPointerExceptionNamingANullDocumentArgumentBeforeAnyRequest(
      String name, ThrowingConsumer<DeepLClient> call) {
    NullPointerException thrown =
        assertThrows(NullPointerException.class, () -> call.accept(client));
    assertEquals(name, thrown.getMessage());
    assertFalse(new File("missing-output.txt").exists());
    assertTrue(wm.getAllServeEvents().isEmpty());
  }

  @Test
  void documentHandleThrowsNullPointerExceptionNamingANullIdOrKey() {
    assertEquals(
        "documentId",
        assertThrows(NullPointerException.class, () -> new DocumentHandle(null, "k1"))
            .getMessage());
    assertEquals(
        "documentKey",
        assertThrows(NullPointerException.class, () -> new DocumentHandle("d1", null))
            .getMessage());
  }

  @Test
  void throwsNullPointerExceptionBeforeAnyRequestWhenTheTargetLanguageIsNull() throws Exception {
    File input = writeInput("example.txt", "a");
    File output = tempDir.resolve("out.txt").toFile();
    String none = null;
    for (Executable call :
        Arrays.<Executable>asList(
            () -> client.translateDocumentUpload(input, "en", none),
            () -> client.translateDocument(input, output, "en", none),
            () ->
                client.translateDocument(
                    new ByteArrayInputStream(new byte[] {'a'}),
                    "example.txt",
                    new ByteArrayOutputStream(),
                    "en",
                    none))) {
      assertEquals("targetLang", assertThrows(NullPointerException.class, call).getMessage());
    }
    assertFalse(output.exists());
    assertTrue(wm.getAllServeEvents().isEmpty());
  }

  @Test
  void wrapsEmptyLanguageCodesOfTranslateDocumentBeforeAnyRequest() throws Exception {
    File input = writeInput("example.txt", "a");
    File output = tempDir.resolve("out.txt").toFile();
    ByteArrayOutputStream stream = new ByteArrayOutputStream();
    for (String[] languages : new String[][] {{"en", ""}, {"", "de"}}) {
      for (Executable call :
          Arrays.<Executable>asList(
              () -> client.translateDocument(input, output, languages[0], languages[1]),
              () ->
                  client.translateDocument(
                      new ByteArrayInputStream(new byte[] {'a'}),
                      "example.txt",
                      stream,
                      languages[0],
                      languages[1]))) {
        DocumentTranslationException thrown =
            assertThrows(DocumentTranslationException.class, call);
        assertTrue(thrown.getCause() instanceof IllegalArgumentException, thrown.toString());
        assertNull(thrown.getHandle());
      }
    }
    assertFalse(output.exists());
    assertTrue(wm.getAllServeEvents().isEmpty());
  }

  @Test
  void rethrowsTheInterruptionUnwrappedWhenTranslatingADocument() throws Exception {
    wm.stubFor(post("/v2/document").willReturn(okJson(HANDLE)));
    wm.stubFor(
        post("/v2/document/D1")
            .willReturn(okJson("{\"document_id\":\"D1\",\"status\":\"queued\"}")));
    File input = writeInput("example.txt", "a");
    File output = tempDir.resolve("out.txt").toFile();
    Thread.currentThread().interrupt();
    try {
      assertThrows(
          InterruptedException.class, () -> client.translateDocument(input, output, "en", "de"));
    } finally {
      Thread.interrupted();
    }
    assertFalse(output.exists());
  }

  @Test
  void keepsAnExistingOutputFileWhenDownloadingAResultToAFile() throws Exception {
    File output = writeInput("out.txt", "already here");
    assertThrows(IOException.class, () -> client.translateDocumentDownload(HANDLE_OBJECT, output));
    assertEquals("already here", Fixtures.readFile(output));
  }

  @Test
  void retriesTheUploadWithTheSameBodyAfterTooManyRequests() throws Exception {
    File input = writeInput("example.txt", "retry me");
    wm.stubFor(
        post("/v2/document")
            .inScenario("upload")
            .whenScenarioStateIs(Scenario.STARTED)
            .willSetStateTo("second")
            .willReturn(aResponse().withStatus(429)));
    wm.stubFor(
        post("/v2/document")
            .inScenario("upload")
            .whenScenarioStateIs("second")
            .withMultipartRequestBody(
                aMultipart()
                    .withName("file")
                    .withBody(binaryEqualTo("retry me".getBytes(StandardCharsets.UTF_8))))
            .withMultipartRequestBody(aMultipart().withName("target_lang").withBody(equalTo("de")))
            .willReturn(okJson(HANDLE)));
    DocumentHandle handle = client.translateDocumentUpload(input, null, "de");
    assertNotNull(handle);
    assertEquals(2, wm.getAllServeEvents().size());
    assertPartNames("/v2/document", "file", "target_lang");
  }

  @Test
  void sendsAFormalityStringAsGiven() throws Exception {
    File input = writeInput("example.txt", "a");
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields("target_lang", "de", "formality", "prefer_less_new"));
    client.translateDocumentUpload(
        input, null, "de", new DocumentTranslationOptions().setFormality("prefer_less_new"));
    assertPartNames("/v2/document", "file", "target_lang", "formality");
  }

  @Test
  void sendsTheIdsGivenToSetStyleRuleAndSetTranslationMemory() throws Exception {
    File input = writeInput("example.txt", "a");
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields("target_lang", "de", "style_id", "s3", "translation_memory_id", "tm3"));
    client.translateDocumentUpload(
        input,
        null,
        "de",
        new DocumentTranslationOptions().setStyleRule("s3").setTranslationMemory("tm3"));
    assertPartNames("/v2/document", "file", "target_lang", "style_id", "translation_memory_id");
  }

  @Test
  void sendsTheIdsOfGlossaryObjectsGivenToSetGlossaryIds() throws Exception {
    File input = writeInput("example.txt", "a");
    GlossaryInfo glossary = new GlossaryInfo("g1", "n", true, "en", "de", new java.util.Date(), 1);
    MultilingualGlossaryInfo multilingual =
        new MultilingualGlossaryInfo("g2", "n", new java.util.Date(), new ArrayList<>());
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields("source_lang", "en", "target_lang", "de", "glossary_ids", "g1,g2"));
    client.translateDocumentUpload(
        input, "en", "de", new DocumentTranslationOptions().setGlossaryIds(glossary, multilingual));
    assertPartNames("/v2/document", "file", "source_lang", "target_lang", "glossary_ids");
  }

  @Test
  void resolvesTheZeroArgumentSetGlossaryIdsToTheIdOverloadAndSendsNoGlossaries() throws Exception {
    File input = writeInput("example.txt", "a");
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields("target_lang", "de"));
    client.translateDocumentUpload(
        input, null, "de", new DocumentTranslationOptions().setGlossaryIds());
    assertPartNames("/v2/document", "file", "target_lang");
  }

  @Test
  void sendsLanguageCodesWithOnlyTheBaseSubtagLowerCased() throws Exception {
    File input = writeInput("example.txt", "a");
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields("source_lang", "en", "target_lang", "zh-Hans"));
    client.translateDocumentUpload(input, "EN", "ZH-Hans");
    assertPartNames("/v2/document", "file", "source_lang", "target_lang");
  }

  @Test
  void sendsTheFilenameOptionInPlaceOfTheFileName() throws Exception {
    File input = writeInput("example.txt", "a");
    expectUpload(
        "/v2/document",
        "renamed.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields("target_lang", "de"));
    client.translateDocumentUpload(
        input, null, "de", new DocumentTranslationOptions().setFilename("renamed.txt"));
    assertPartNames("/v2/document", "file", "target_lang");
  }

  @Test
  void sendsTheFilenameOptionInPlaceOfTheFileNameArgumentOfAStreamUpload() throws Exception {
    expectUpload(
        "/v2/document",
        "renamed.txt",
        "abc".getBytes(StandardCharsets.UTF_8),
        fields("target_lang", "de"));
    client.translateDocumentUpload(
        new ByteArrayInputStream("abc".getBytes(StandardCharsets.UTF_8)),
        "stream.txt",
        null,
        "de",
        new DocumentTranslationOptions().setFilename("renamed.txt"));
    assertPartNames("/v2/document", "file", "target_lang");
  }

  @Test
  void urlEncodesTheDocumentIdInTheStatusPath() throws Exception {
    wm.stubFor(
        post("/v2/document/D%201%2Fx")
            .withRequestBody(FormBody.of("document_key", "K1"))
            .willReturn(okJson(DONE)));
    DocumentStatus status = client.translateDocumentGetStatus(new DocumentHandle("D 1/x", "K1"));
    assertTrue(status.done());
  }

  @Test
  void urlEncodesTheDocumentIdInTheDownloadPath() throws Exception {
    wm.stubFor(
        post("/v2/document/D%201%2Fx/result")
            .withRequestBody(FormBody.of("document_key", "K1"))
            .willReturn(aResponse().withStatus(200).withBody("b")));
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    client.translateDocumentDownload(new DocumentHandle("D 1/x", "K1"), output);
    assertEquals("b", new String(output.toByteArray(), StandardCharsets.UTF_8));
  }

  @Test
  void keepsAnUnknownStatusAsOkAndNotDone() throws Exception {
    wm.stubFor(
        post("/v2/document/D1")
            .willReturn(okJson("{\"document_id\":\"D1\",\"status\":\"paused\"}")));
    DocumentStatus status = client.translateDocumentGetStatus(HANDLE_OBJECT);
    assertEquals("paused", status.getStatusString());
    assertNull(status.getStatus());
    assertTrue(status.ok());
    assertFalse(status.done());
  }

  @Test
  void keepsPollingAfterAnUnknownStatus() throws Exception {
    client.documentPollIntervalMillis = 10;
    wm.stubFor(
        post("/v2/document/D1")
            .inScenario("unknown")
            .whenScenarioStateIs(Scenario.STARTED)
            .willSetStateTo("done")
            .willReturn(okJson("{\"document_id\":\"D1\",\"status\":\"paused\"}")));
    wm.stubFor(
        post("/v2/document/D1")
            .inScenario("unknown")
            .whenScenarioStateIs("done")
            .willReturn(okJson(DONE)));
    DocumentStatus status = client.translateDocumentWaitUntilDone(HANDLE_OBJECT);
    assertTrue(status.done());
    assertEquals("done", status.getStatusString());
  }

  @Test
  void treatsATimeoutTooLongForNanosecondsAsNoLimit() throws Exception {
    wm.stubFor(
        post("/v2/document/D1")
            .inScenario("long")
            .whenScenarioStateIs(Scenario.STARTED)
            .willSetStateTo("done")
            .willReturn(okJson("{\"document_id\":\"D1\",\"status\":\"queued\"}")));
    wm.stubFor(
        post("/v2/document/D1")
            .inScenario("long")
            .whenScenarioStateIs("done")
            .willReturn(okJson(DONE)));
    client.documentPollIntervalMillis = 10;
    DocumentStatus status =
        client.translateDocumentWaitUntilDone(HANDLE_OBJECT, Duration.ofSeconds(Long.MAX_VALUE));
    assertTrue(status.done());
  }

  @Test
  @Timeout(30)
  void throwsDeepLExceptionWhenTheWaitTimeoutExpires() {
    wm.stubFor(
        post("/v2/document/D1")
            .willReturn(okJson("{\"document_id\":\"D1\",\"status\":\"queued\"}")));
    DeepLException thrown =
        assertThrows(
            DeepLException.class,
            () -> client.translateDocumentWaitUntilDone(HANDLE_OBJECT, Duration.ofMillis(50)));
    assertTrue(thrown.getMessage().contains("Timed out"));
  }

  @Test
  @Timeout(30)
  void throwsDocumentTranslationExceptionWithTheHandleWhenTheTimeoutOptionExpires()
      throws Exception {
    File input = writeInput("example.txt", "a");
    File output = tempDir.resolve("out.txt").toFile();
    wm.stubFor(post("/v2/document").willReturn(okJson(HANDLE)));
    wm.stubFor(
        post("/v2/document/D1")
            .willReturn(okJson("{\"document_id\":\"D1\",\"status\":\"queued\"}")));
    DocumentTranslationException thrown =
        assertThrows(
            DocumentTranslationException.class,
            () ->
                client.translateDocument(
                    input,
                    output,
                    null,
                    "de",
                    new DocumentTranslationOptions().setTimeout(Duration.ofMillis(50))));
    assertTrue(thrown.getMessage().contains("Timed out"));
    assertEquals("D1", thrown.getHandle().getDocumentId());
    assertFalse(output.exists());
  }

  @Test
  void doesNotRetryAnUploadAfterAServerError() {
    wm.stubFor(post("/v2/document").willReturn(aResponse().withStatus(503)));
    DeepLException thrown =
        assertThrows(
            DeepLException.class,
            () ->
                client.translateDocumentUpload(
                    new ByteArrayInputStream("Hello".getBytes(StandardCharsets.UTF_8)),
                    "a.txt",
                    null,
                    "de",
                    null));
    assertFalse(thrown.getShouldRetry());
    wm.verify(1, postRequestedFor(urlEqualTo("/v2/document")));
  }

  private static final List<String> INSTRUCTIONS =
      Arrays.asList("Use a friendly, diplomatic tone", "Schreibe \"förmlich\", bitte");

  private String singlePartValue(String path, String name) {
    List<String> values = new ArrayList<>();
    for (ServeEvent event : wm.getAllServeEvents()) {
      if (!event.getRequest().getUrl().equals(path)) {
        continue;
      }
      for (Request.Part part : event.getRequest().getParts()) {
        if (part.getName().equals(name)) {
          values.add(new String(part.getBody().asBytes(), StandardCharsets.UTF_8));
        }
      }
    }
    assertEquals(1, values.size(), "Parts named " + name);
    return values.get(0);
  }

  private void assertSentInstructions(List<String> expected) {
    String json = singlePartValue("/v2/document", "custom_instructions");
    assertEquals(expected, com.github.tomakehurst.wiremock.common.Json.read(json, List.class));
  }

  @Test
  void sendsTranslationMemoryIdsAndCustomInstructions() throws Exception {
    File input = writeInput("example.txt", "a");
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields("target_lang", "de", "translation_memory_ids", "tm1,tm2"));
    DocumentTranslationOptions options =
        new DocumentTranslationOptions()
            .setTranslationMemoryIds(Arrays.asList("tm1", "tm2"))
            .setCustomInstructions(INSTRUCTIONS);
    client.translateDocumentUpload(input, null, "de", options);
    assertPartNames(
        "/v2/document", "file", "target_lang", "translation_memory_ids", "custom_instructions");
    assertEquals("tm1,tm2", singlePartValue("/v2/document", "translation_memory_ids"));
    assertSentInstructions(INSTRUCTIONS);
  }

  @Test
  void sendsTranslationMemoryIdsAndCustomInstructionsWhenTranslatingAFile() throws Exception {
    File input = writeInput("example.txt", "a");
    File output = tempDir.resolve("out.txt").toFile();
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields("target_lang", "de", "translation_memory_ids", "tm1,tm2"));
    wm.stubFor(post("/v2/document/D1").willReturn(okJson(DONE)));
    wm.stubFor(
        post("/v2/document/D1/result").willReturn(aResponse().withStatus(200).withBody("b")));
    client.translateDocument(
        input,
        output,
        null,
        "de",
        new DocumentTranslationOptions()
            .setTranslationMemoryIds("tm1", "tm2")
            .setCustomInstructions(INSTRUCTIONS));
    assertPartNames(
        "/v2/document", "file", "target_lang", "translation_memory_ids", "custom_instructions");
    assertSentInstructions(INSTRUCTIONS);
  }

  @Test
  void sendsTheIdsOfTranslationMemoryObjectsGivenToSetTranslationMemoryIds() throws Exception {
    File input = writeInput("example.txt", "a");
    TranslationMemoryInfo first =
        new TranslationMemoryInfo("tm1", "n", "en", Arrays.asList("de"), 1);
    TranslationMemoryInfo second =
        new TranslationMemoryInfo("tm2", "n", "en", Arrays.asList("de"), 1);
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields("target_lang", "de", "translation_memory_ids", "tm1,tm2"));
    client.translateDocumentUpload(
        input, null, "de", new DocumentTranslationOptions().setTranslationMemoryIds(first, second));
    assertPartNames("/v2/document", "file", "target_lang", "translation_memory_ids");
    assertEquals("tm1,tm2", singlePartValue("/v2/document", "translation_memory_ids"));
  }

  @Test
  void sendsTheThresholdWithOnlyTranslationMemoryIds() throws Exception {
    File input = writeInput("example.txt", "a");
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields(
            "target_lang",
            "de",
            "translation_memory_ids",
            "tm1,tm2",
            "translation_memory_threshold",
            "90"));
    client.translateDocumentUpload(
        input,
        null,
        "de",
        new DocumentTranslationOptions()
            .setTranslationMemoryIds("tm1", "tm2")
            .setTranslationMemoryThreshold(90));
    assertPartNames(
        "/v2/document",
        "file",
        "target_lang",
        "translation_memory_ids",
        "translation_memory_threshold");
  }

  @Test
  void omitsEmptyTranslationMemoryIdsAndCustomInstructions() throws Exception {
    File input = writeInput("example.txt", "a");
    expectUpload(
        "/v2/document",
        "example.txt",
        "a".getBytes(StandardCharsets.UTF_8),
        fields("target_lang", "de"));
    client.translateDocumentUpload(
        input,
        null,
        "de",
        new DocumentTranslationOptions()
            .setTranslationMemoryIds(new ArrayList<>())
            .setCustomInstructions(new ArrayList<>()));
    assertPartNames("/v2/document", "file", "target_lang");
  }

  @Test
  void rejectsAThresholdWithEmptyTranslationMemoryIds() throws Exception {
    File input = writeInput("example.txt", "a");
    DocumentTranslationOptions options =
        new DocumentTranslationOptions()
            .setTranslationMemoryIds(new ArrayList<>())
            .setTranslationMemoryThreshold(90);
    assertThrows(
        IllegalArgumentException.class,
        () -> client.translateDocumentUpload(input, null, "de", options));
    assertTrue(wm.getAllServeEvents().isEmpty());
  }

  @Test
  void throwsNullPointerExceptionForANullTranslationMemoryIdsOrCustomInstructionsEntry()
      throws Exception {
    File input = writeInput("example.txt", "a");
    assertThrows(
        NullPointerException.class,
        () -> new DocumentTranslationOptions().setTranslationMemoryIds(Arrays.asList("tm1", null)));
    assertThrows(
        NullPointerException.class,
        () -> new DocumentTranslationOptions().setTranslationMemoryIds("tm1", null));
    DocumentTranslationOptions options =
        new DocumentTranslationOptions().setCustomInstructions(Arrays.asList("a", null));
    assertThrows(
        NullPointerException.class,
        () -> client.translateDocumentUpload(input, null, "de", options));
    assertTrue(wm.getAllServeEvents().isEmpty());
  }
}
