// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.tomakehurst.wiremock.matching.StringValuePattern;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.function.ThrowingConsumer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@SuppressWarnings("deprecation") // the flat text options stay tested until they are removed
class TranslateTextTest {
  @RegisterExtension static OfflineServer wm = new OfflineServer();

  private static final String REPLY =
      "{\"translations\":[{\"detected_source_language\":\"EN\",\"text\":\"x\","
          + "\"billed_characters\":5,\"model_type_used\":\"quality_optimized\"}]}";
  private static final String REPLY_TWO =
      "{\"translations\":[{\"detected_source_language\":\"EN\",\"text\":\"x\","
          + "\"billed_characters\":5},{\"detected_source_language\":\"FR\",\"text\":\"y\","
          + "\"billed_characters\":3}]}";

  private final DeepLClient client = OfflineClient.createClient(wm);

  private void expectBody(StringValuePattern body) {
    expectBody("/v2/translate", body);
  }

  private void expectBody(String path, StringValuePattern body) {
    wm.stubFor(
        post(path)
            .withHeader("Content-Type", equalTo("application/json"))
            .withRequestBody(body)
            .willReturn(okJson(REPLY)));
  }

  @Test
  void sendsTextAndTargetLanguage() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang", "de", "text", JsonBody.list("Hello"), "show_billed_characters", true));
    client.translateText("Hello", null, "de");
  }

  @Test
  void sendsEveryTextOfAList() throws Exception {
    wm.stubFor(
        post("/v2/translate")
            .withRequestBody(
                JsonBody.of(
                    "target_lang",
                    "de",
                    "text",
                    JsonBody.list("a b", "c&d=e"),
                    "show_billed_characters",
                    true))
            .willReturn(okJson(REPLY_TWO)));
    List<TextResult> results = client.translateText(Arrays.asList("a b", "c&d=e"), null, "de");
    assertEquals(2, results.size());
  }

  @Test
  void sendsLanguageCodesWithOnlyTheBaseSubtagLowerCased() throws Exception {
    expectBody(
        JsonBody.of(
            "source_lang",
            "en",
            "target_lang",
            "zh-Hans",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true));
    client.translateText("Hello", "EN", "ZH-Hans");
  }

  @ParameterizedTest
  @ValueSource(strings = {"en", "pt"})
  void sendsBareEnglishAndPortugueseTargetLanguages(String target) throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang", target, "text", JsonBody.list("Hallo"), "show_billed_characters", true));
    client.translateText("Hallo", null, target);
  }

  @Test
  void sendsTheCodesOfLanguageObjects() throws Exception {
    expectBody(
        JsonBody.of(
            "source_lang",
            "en",
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true));
    client.translateText(
        "Hello", new Language("English", "en", null), new Language("German", "de", true));
  }

  @ParameterizedTest
  @CsvSource({
    "Default,default",
    "More,more",
    "Less,less",
    "PreferMore,prefer_more",
    "PreferLess,prefer_less"
  })
  void sendsFormality(Formality formality, String expected) throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "formality",
            expected,
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true));
    client.translateText("Hello", null, "de", new TextTranslationOptions().setFormality(formality));
  }

  @ParameterizedTest
  @CsvSource({"Off,0", "All,1", "NoNewlines,nonewlines"})
  void sendsSentenceSplitting(SentenceSplittingMode mode, String expected) throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "split_sentences",
            expected));
    client.translateText(
        "Hello", null, "de", new TextTranslationOptions().setSentenceSplittingMode(mode));
  }

  @Test
  void sendsPreserveFormatting() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "preserve_formatting",
            true));
    client.translateText(
        "Hello", null, "de", new TextTranslationOptions().setPreserveFormatting(true));
  }

  @Test
  void sendsContextAndModelType() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Das ist scharf!"),
            "show_billed_characters",
            true,
            "context",
            "Das ist ein Messer.",
            "model_type",
            "latency_optimized"));
    client.translateText(
        "Das ist scharf!",
        null,
        "de",
        new TextTranslationOptions()
            .setContext("Das ist ein Messer.")
            .setModelType("latency_optimized"));
  }

  @Test
  void sendsTagHandlingOptions() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("<p>Hi</p>"),
            "show_billed_characters",
            true,
            "tag_handling",
            "xml",
            "tag_handling_version",
            "v2",
            "outline_detection",
            false,
            "splitting_tags",
            JsonBody.list("title", "par"),
            "non_splitting_tags",
            JsonBody.list("span"),
            "ignore_tags",
            JsonBody.list("raw", "x")));
    client.translateText(
        "<p>Hi</p>",
        null,
        "de",
        new TextTranslationOptions()
            .setTagHandling("xml")
            .setTagHandlingVersion("v2")
            .setOutlineDetection(false)
            .setSplittingTags(Arrays.asList("title", "par"))
            .setNonSplittingTags(Collections.singletonList("span"))
            .setIgnoreTags(Arrays.asList("raw", "x")));
  }

  @Test
  void sendsNoOutlineDetectionByDefault() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("<p>Hi</p>"),
            "show_billed_characters",
            true,
            "tag_handling",
            "html"));
    client.translateText(
        "<p>Hi</p>", null, "de", new TextTranslationOptions().setTagHandling("html"));
  }

  @Test
  void sendsTheIdOfAStyleRule() throws Exception {
    StyleRuleInfo rule = new StyleRuleInfo("s2", "n", new Date(), new Date(), "de", 1, null, null);
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "style_id",
            "s2"));
    client.translateText("Hello", null, "de", new TextTranslationOptions().setStyleRule(rule));
  }

  @Test
  void sendsStyleProfileIdWithoutSourceLanguage() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "style_profile_id",
            "sp1"));
    client.translateText("Hello", null, "de", new TextTranslationOptions().setStyleProfile("sp1"));
  }

  @Test
  void sendsTheIdOfAStyleProfile() throws Exception {
    StyleProfile profile =
        new StyleProfile("sp2", "n", null, null, null, null, null, false, null, null);
    expectBody(
        JsonBody.of(
            "source_lang",
            "en",
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "style_id",
            "s1",
            "style_profile_id",
            "sp2"));
    client.translateText(
        "Hello",
        "en",
        "de",
        new TextTranslationOptions().setStyleRule("s1").setStyleProfile(profile));
  }

  @Test
  void omitsStyleProfileIdWhenUnset() throws Exception {
    TextTranslationOptions options = new TextTranslationOptions().setStyleRule("s1");
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "style_id",
            "s1"));
    client.translateText("Hello", null, "de", options);
    assertNull(options.getStyleProfileId());
  }

  @Test
  void sendsTranslationMemoryAndThreshold() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "translation_memory_id",
            "tm1",
            "translation_memory_threshold",
            80));
    client.translateText(
        "Hello",
        null,
        "de",
        new TextTranslationOptions().setTranslationMemory("tm1").setTranslationMemoryThreshold(80));
  }

  @Test
  void sendsTheIdOfATranslationMemory() throws Exception {
    TranslationMemoryInfo memory =
        new TranslationMemoryInfo("tm2", "n", "en", Collections.singletonList("de"), 1);
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "translation_memory_id",
            "tm2"));
    client.translateText(
        "Hello", null, "de", new TextTranslationOptions().setTranslationMemory(memory));
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  void sendsShowTranslationMemoryMatches(boolean show) throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "translation_memory_id",
            "tm1",
            "show_translation_memory_matches",
            show));
    client.translateText(
        "Hello",
        null,
        "de",
        new TextTranslationOptions()
            .setTranslationMemory("tm1")
            .setShowTranslationMemoryMatches(show));
  }

  @Test
  void omitsShowTranslationMemoryMatchesWhenUnset() throws Exception {
    TextTranslationOptions options =
        new TextTranslationOptions()
            .setShowTranslationMemoryMatches(true)
            .setShowTranslationMemoryMatches(null);
    expectBody(
        JsonBody.of(
            "target_lang", "de", "text", JsonBody.list("Hello"), "show_billed_characters", true));
    client.translateText("Hello", null, "de", options);
  }

  @Test
  void sendsShowTranslationMemoryMatchesWithCustomizations() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "show_translation_memory_matches",
            true,
            "customizations",
            JsonBody.object("translation_memories", JsonBody.list(JsonBody.object("id", "t1")))));
    client.translateText(
        "Hello",
        null,
        "de",
        new TextTranslationOptions()
            .setShowTranslationMemoryMatches(true)
            .setCustomizations(
                new TranslationCustomizations()
                    .setTranslationMemories(
                        Collections.singletonList(new TranslationMemoryCustomization("t1")))));
  }

  @Test
  void sendsShowTranslationMemoryMatchesWithAStyleProfile() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "style_profile_id",
            "sp1",
            "show_translation_memory_matches",
            true));
    client.translateText(
        "Hello",
        null,
        "de",
        new TextTranslationOptions().setStyleProfile("sp1").setShowTranslationMemoryMatches(true));
  }

  @Test
  void sendsEachCustomInstruction() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "custom_instructions",
            JsonBody.list("Be brief", "Use ALL CAPS")));
    client.translateText(
        "Hello",
        null,
        "de",
        new TextTranslationOptions()
            .setCustomInstructions(Arrays.asList("Be brief", "Use ALL CAPS")));
  }

  @Test
  void sendsGlossaryId() throws Exception {
    expectBody(
        JsonBody.of(
            "source_lang",
            "en",
            "target_lang",
            "de",
            "glossary_id",
            "g1",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true));
    client.translateText("Hello", "en", "de", new TextTranslationOptions().setGlossary("g1"));
  }

  @Test
  void sendsTheIdOfAGlossary() throws Exception {
    GlossaryInfo glossary = new GlossaryInfo("g2", "n", true, "en", "de", new Date(), 1);
    expectBody(
        JsonBody.of(
            "source_lang",
            "en",
            "target_lang",
            "de",
            "glossary_id",
            "g2",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true));
    client.translateText("Hello", "en", "de", new TextTranslationOptions().setGlossary(glossary));
  }

  @Test
  void sendsGlossaryIdsAsAList() throws Exception {
    expectBody(
        JsonBody.of(
            "source_lang",
            "en",
            "target_lang",
            "de",
            "glossary_ids",
            JsonBody.list("g1", "g2"),
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true));
    client.translateText(
        "Hello", "en", "de", new TextTranslationOptions().setGlossaryIds("g1", "g2"));
  }

  @Test
  void sendsFormalityStringAsGiven() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "formality",
            "prefer_less",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true));
    client.translateText(
        "Hello", null, "de", new TextTranslationOptions().setFormality("prefer_less"));
  }

  @Test
  void sendsSentenceSplittingStringAsGiven() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "split_sentences",
            "nonewlines"));
    client.translateText(
        "Hello", null, "de", new TextTranslationOptions().setSentenceSplittingMode("nonewlines"));
  }

  @Test
  void sendsTagHandlingEnums() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "tag_handling",
            "html",
            "tag_handling_version",
            "v1"));
    client.translateText(
        "Hello",
        null,
        "de",
        new TextTranslationOptions()
            .setTagHandling(TagHandlingMode.Html)
            .setTagHandlingVersion(TagHandlingVersion.V1));
  }

  @ParameterizedTest
  @CsvSource({
    "QualityOptimized,quality_optimized",
    "PreferQualityOptimized,prefer_quality_optimized",
    "LatencyOptimized,latency_optimized"
  })
  void sendsModelTypeEnum(ModelType modelType, String expected) throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "model_type",
            expected));
    client.translateText("Hello", null, "de", new TextTranslationOptions().setModelType(modelType));
  }

  @Test
  void sendsCommaSeparatedTagStringsAsListsOfTags() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "splitting_tags",
            JsonBody.list("title", "par"),
            "non_splitting_tags",
            JsonBody.list("span", "b"),
            "ignore_tags",
            JsonBody.list("raw")));
    client.translateText(
        "Hello",
        null,
        "de",
        new TextTranslationOptions()
            .setSplittingTags("title,par")
            .setNonSplittingTags("span,b")
            .setIgnoreTags("raw"));
  }

  @Test
  void sendsStyleRuleId() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "style_id",
            "s3"));
    client.translateText("Hello", null, "de", new TextTranslationOptions().setStyleRule("s3"));
  }

  @Test
  void sendsTranslationMemoryId() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "translation_memory_id",
            "tm3"));
    client.translateText(
        "Hello", null, "de", new TextTranslationOptions().setTranslationMemory("tm3"));
  }

  @Test
  void sendsTheIdsOfGlossaryObjects() throws Exception {
    GlossaryInfo glossary = new GlossaryInfo("g1", "n", true, "en", "de", new Date(), 1);
    MultilingualGlossaryInfo multilingual =
        new MultilingualGlossaryInfo("g2", "n", new Date(), Collections.emptyList());
    expectBody(
        JsonBody.of(
            "source_lang",
            "en",
            "target_lang",
            "de",
            "glossary_ids",
            JsonBody.list("g1", "g2"),
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true));
    client.translateText(
        "Hello", "en", "de", new TextTranslationOptions().setGlossaryIds(glossary, multilingual));
  }

  @Test
  void resolvesTheZeroArgumentSetGlossaryIdsToTheIdOverloadAndSendsNoGlossaries() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang", "de", "text", JsonBody.list("Hello"), "show_billed_characters", true));
    client.translateText("Hello", null, "de", new TextTranslationOptions().setGlossaryIds());
  }

  @Test
  void sendsExtraBodyParametersLastAndLetsThemOverrideOptions() throws Exception {
    Map<String, String> extra = new LinkedHashMap<>();
    extra.put("target_lang", "fr");
    extra.put("debug", "1");
    TextTranslationOptions options =
        new TextTranslationOptions().setExtraBodyParameters(extra).setFormality(Formality.Less);
    expectBody(
        JsonBody.of(
            "source_lang",
            "en",
            "formality",
            "less",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "target_lang",
            "fr",
            "debug",
            "1"));
    client.translateText("Hello", "en", "de", options);
  }

  @Test
  void sendsExtraBodyParametersAsJsonValuesAndNullAsJsonNull() throws Exception {
    Map<String, Object> extra = new LinkedHashMap<>();
    extra.put("show_billed_characters", false);
    extra.put("translation_memory_threshold", 75);
    extra.put("beta_tags", Arrays.asList("a", "b"));
    extra.put("beta_settings", Collections.singletonMap("mode", "x"));
    extra.put("context", null);
    // Written out because JsonBody (WireMock's Json.write) drops null values.
    expectBody(
        equalToJson(
            "{\"target_lang\":\"de\",\"text\":[\"Hello\"],\"show_billed_characters\":false,"
                + "\"translation_memory_threshold\":75,\"beta_tags\":[\"a\",\"b\"],"
                + "\"beta_settings\":{\"mode\":\"x\"},\"context\":null}"));
    client.translateText(
        "Hello",
        null,
        "de",
        new TextTranslationOptions().setContext("c").setExtraBodyParameters(extra));
  }

  @Test
  void parsesDetectedLanguageBilledCharactersAndModelType() throws Exception {
    wm.stubFor(post("/v2/translate").willReturn(okJson(REPLY)));
    TextResult result = client.translateText("Hello", null, "de");
    assertEquals("en", result.getDetectedSourceLanguage());
    assertEquals(5, result.getBilledCharacters());
    assertEquals("quality_optimized", result.getModelTypeUsed());
  }

  @Test
  void parsesBilledCharactersBeyondTheIntRange() throws Exception {
    wm.stubFor(
        post("/v2/translate")
            .willReturn(
                okJson(
                    "{\"translations\":[{\"detected_source_language\":\"EN\",\"text\":\"x\","
                        + "\"billed_characters\":3000000000}]}")));
    assertEquals(3000000000L, client.translateText("Hello", null, "de").getBilledCharacters());
  }

  @Test
  void parsesAMissingModelTypeAsNull() throws Exception {
    wm.stubFor(post("/v2/translate").willReturn(okJson(REPLY_TWO)));
    List<TextResult> results = client.translateText(Arrays.asList("a", "b"), null, "de");
    assertEquals(null, results.get(0).getModelTypeUsed());
    assertEquals("fr", results.get(1).getDetectedSourceLanguage());
  }

  @Test
  void parsesAMissingBilledCharactersAndANullModelType() throws Exception {
    wm.stubFor(
        post("/v2/translate")
            .willReturn(
                okJson(
                    "{\"translations\":[{\"detected_source_language\":\"EN\",\"text\":\"x\","
                        + "\"model_type_used\":null}]}")));
    TextResult result = client.translateText("Hello", null, "de");
    assertEquals(0, result.getBilledCharacters());
    assertNull(result.getModelTypeUsed());
    assertEquals("x", result.getText());
  }

  @Test
  void parsesTagHandlingVersion() throws Exception {
    wm.stubFor(
        post("/v2/translate")
            .willReturn(
                okJson(
                    "{\"translations\":[{\"detected_source_language\":\"EN\",\"text\":\"x\","
                        + "\"billed_characters\":5,\"tag_handling_version\":\"v2\"}]}")));
    TextResult result = client.translateText("Hello", null, "de");
    assertEquals("v2", result.getTagHandlingVersion());
  }

  @Test
  void parsesAMissingOrMalformedTagHandlingVersionAsNull() throws Exception {
    wm.stubFor(
        post("/v2/translate")
            .willReturn(
                okJson(
                    "{\"translations\":[{\"detected_source_language\":\"EN\",\"text\":\"x\","
                        + "\"billed_characters\":5,\"tag_handling_version\":{\"v\":2}},"
                        + "{\"detected_source_language\":\"EN\",\"text\":\"y\","
                        + "\"billed_characters\":3}]}")));
    List<TextResult> results = client.translateText(Arrays.asList("a", "b"), null, "de");
    assertNull(results.get(0).getTagHandlingVersion());
    assertEquals("x", results.get(0).getText());
    assertEquals(5, results.get(0).getBilledCharacters());
    assertNull(results.get(1).getTagHandlingVersion());
  }

  @Test
  void throwsIllegalArgumentWhenTextIsEmpty() {
    assertThrows(IllegalArgumentException.class, () -> client.translateText("", null, "de"));
    assertThrows(
        IllegalArgumentException.class,
        () -> client.translateText(Arrays.asList("a", ""), null, "de"));
  }

  @Test
  void throwsIllegalArgumentWhenLanguagesAreEmpty() {
    assertThrows(IllegalArgumentException.class, () -> client.translateText("Hello", null, ""));
    assertThrows(IllegalArgumentException.class, () -> client.translateText("Hello", "", "de"));
  }

  private static Arguments nullRow(String name, ThrowingConsumer<DeepLClient> call) {
    return Arguments.of(name, call);
  }

  static Stream<Arguments> nullTextsAndTargetLanguages() {
    return Stream.of(
        nullRow("targetLang", c -> c.translateText("Hello", null, (String) null)),
        nullRow("targetLang", c -> c.translateText(Arrays.asList("Hello"), null, (String) null)),
        nullRow("targetLang", c -> c.translateText("Hello", null, (Language) null)),
        nullRow("targetLang", c -> c.translateText(Arrays.asList("Hello"), null, (Language) null)),
        nullRow("targetLang", c -> c.translateText("Hello", null, (Language) null, null)),
        nullRow("text", c -> c.translateText((String) null, null, "de")),
        nullRow("text", c -> c.translateText(Arrays.asList("a", null), null, "de")),
        nullRow("texts", c -> c.translateText((List<String>) null, null, "de")),
        nullRow("text", c -> c.rephraseText((String) null, null, null)),
        nullRow("texts", c -> c.correctText((List<String>) null, null, null)));
  }

  @ParameterizedTest(name = "{index}: {0}")
  @MethodSource("nullTextsAndTargetLanguages")
  void throwsNullPointerExceptionNamingANullTextOrTargetLanguage(
      String name, ThrowingConsumer<DeepLClient> call) {
    NullPointerException thrown =
        assertThrows(NullPointerException.class, () -> call.accept(client));
    assertEquals(name, thrown.getMessage());
    assertTrue(wm.getAllServeEvents().isEmpty());
  }

  static Stream<Arguments> nullListOptionEntries() {
    List<String> withNull = Arrays.asList("a", null);
    return Stream.of(
        nullRow(
            "customInstructions",
            c ->
                c.translateText(
                    "Hello",
                    null,
                    "de",
                    new TextTranslationOptions().setCustomInstructions(withNull))),
        nullRow(
            "splittingTags",
            c ->
                c.translateText(
                    "Hello", null, "de", new TextTranslationOptions().setSplittingTags(withNull))),
        nullRow(
            "nonSplittingTags",
            c ->
                c.translateText(
                    "Hello",
                    null,
                    "de",
                    new TextTranslationOptions().setNonSplittingTags(withNull))),
        nullRow(
            "ignoreTags",
            c ->
                c.translateText(
                    "Hello", null, "de", new TextTranslationOptions().setIgnoreTags(withNull))));
  }

  @ParameterizedTest(name = "{index}: {0}")
  @MethodSource("nullListOptionEntries")
  void throwsNullPointerExceptionNamingANullListOptionEntry(
      String name, ThrowingConsumer<DeepLClient> call) {
    NullPointerException thrown =
        assertThrows(NullPointerException.class, () -> call.accept(client));
    assertEquals(name, thrown.getMessage());
    assertTrue(wm.getAllServeEvents().isEmpty());
  }

  @Test
  void throwsIllegalArgumentWhenThresholdHasNoTranslationMemory() {
    IllegalArgumentException thrown =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                client.translateText(
                    "Hello",
                    null,
                    "de",
                    new TextTranslationOptions().setTranslationMemoryThreshold(80)));
    assertTrue(thrown.getMessage().contains("requires translationMemoryId"));
  }

  @Test
  void sendsGlossaryWithoutSourceLanguage() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "glossary_id",
            "g1",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true));
    client.translateText("Hello", null, "de", new TextTranslationOptions().setGlossary("g1"));
  }

  @Test
  void sendsGlossaryIdsWithoutSourceLanguage() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "glossary_ids",
            JsonBody.list("g1", "g2"),
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true));
    client.translateText(
        "Hello", null, "de", new TextTranslationOptions().setGlossaryIds("g1", "g2"));
  }

  @Test
  void throwsIllegalArgumentWhenGlossaryIdAndGlossaryIdsAreBothSet() {
    IllegalArgumentException thrown =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                client.translateText(
                    "Hello",
                    "en",
                    "de",
                    new TextTranslationOptions().setGlossary("g1").setGlossaryIds("g2")));
    assertTrue(thrown.getMessage().contains("cannot be used together with glossaryId"));
  }

  @Test
  void throwsIllegalArgumentWhenMoreThanFiveGlossaryIdsAreSet() {
    IllegalArgumentException thrown =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                client.translateText(
                    "Hello",
                    "en",
                    "de",
                    new TextTranslationOptions().setGlossaryIds("1", "2", "3", "4", "5", "6")));
    assertTrue(thrown.getMessage().contains("more than 5"));
  }

  static Stream<Arguments> customizationsWithAllFields() {
    TranslationCustomizations ids =
        new TranslationCustomizations()
            .setGlossaryIds("g1", "g2")
            .setStyleRule("s1")
            .setCustomInstructions(Arrays.asList("Be brief", "Use du"))
            .setTranslationMemories(
                Arrays.asList(
                    new TranslationMemoryCustomization("t1").setThreshold(80),
                    new TranslationMemoryCustomization("t2")))
            .setExampleDocumentIds(Arrays.asList("e1", "e2"))
            .setOnNoMatch(OnNoMatch.SKIP);
    TranslationCustomizations objects =
        new TranslationCustomizations()
            .setGlossaryIds(
                new GlossaryInfo("g1", "n", true, "en", "de", new Date(), 1),
                new MultilingualGlossaryInfo("g2", "n", new Date(), Collections.emptyList()))
            .setStyleRule(new StyleRuleInfo("s1", "n", new Date(), new Date(), "de", 1, null, null))
            .setCustomInstructions(Arrays.asList("Be brief", "Use du"))
            .setTranslationMemories(
                Arrays.asList(
                    new TranslationMemoryCustomization(
                            new TranslationMemoryInfo(
                                "t1", "n", "en", Collections.singletonList("de"), 1))
                        .setThreshold(80),
                    new TranslationMemoryCustomization(
                        new TranslationMemoryInfo(
                            "t2", "n", "en", Collections.singletonList("de"), 1))))
            .setExampleDocumentIds(
                new ExampleDocumentInfo("e1", "n", "de", new Date()),
                new ExampleDocumentInfo("e2", "n", "de", new Date()))
            .setOnNoMatch(OnNoMatch.SKIP);
    return Stream.of(Arguments.of("ids", ids), Arguments.of("objects", objects));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("customizationsWithAllFields")
  void sendsEveryFieldOfCustomizations(String name, TranslationCustomizations customizations)
      throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "customizations",
            JsonBody.object(
                "glossary_ids",
                JsonBody.list("g1", "g2"),
                "style_rule_id",
                "s1",
                "custom_instructions",
                JsonBody.list("Be brief", "Use du"),
                "translation_memories",
                JsonBody.list(
                    JsonBody.object("id", "t1", "threshold", 80), JsonBody.object("id", "t2")),
                "example_document_ids",
                JsonBody.list("e1", "e2"),
                "on_no_match",
                "skip")));
    client.translateText(
        "Hello", null, "de", new TextTranslationOptions().setCustomizations(customizations));
  }

  @Test
  void sendsOnlyTheSetFieldsOfCustomizations() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "customizations",
            JsonBody.object("custom_instructions", JsonBody.list("Be brief"))));
    client.translateText(
        "Hello",
        null,
        "de",
        new TextTranslationOptions()
            .setCustomizations(
                new TranslationCustomizations()
                    .setCustomInstructions(Collections.singletonList("Be brief"))));
  }

  @Test
  void sendsEmptyCustomizationsAsAnEmptyObject() throws Exception {
    expectBody(
        JsonBody.of(
            "target_lang",
            "de",
            "text",
            JsonBody.list("Hello"),
            "show_billed_characters",
            true,
            "customizations",
            JsonBody.object()));
    client.translateText(
        "Hello",
        null,
        "de",
        new TextTranslationOptions().setCustomizations(new TranslationCustomizations()));
  }

  static Stream<Arguments> optionsConflictingWithCustomizations() {
    return Stream.of(
        Arguments.of("glossary", new TextTranslationOptions().setGlossary("g1")),
        Arguments.of("glossaryIds", new TextTranslationOptions().setGlossaryIds("g1")),
        Arguments.of("styleRule", new TextTranslationOptions().setStyleRule("s1")),
        Arguments.of("styleProfile", new TextTranslationOptions().setStyleProfile("p1")),
        Arguments.of("translationMemory", new TextTranslationOptions().setTranslationMemory("t1")),
        Arguments.of(
            "translationMemoryThreshold",
            new TextTranslationOptions().setTranslationMemoryThreshold(80)),
        Arguments.of(
            "customInstructions",
            new TextTranslationOptions().setCustomInstructions(Collections.singletonList("x"))));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("optionsConflictingWithCustomizations")
  void throwsCustomizationsConflictNamingTheOptionSetWithCustomizations(
      String name, TextTranslationOptions options) {
    options.setCustomizations(new TranslationCustomizations());
    CustomizationsConflictException thrown =
        assertThrows(
            CustomizationsConflictException.class,
            () -> client.translateText("Hello", "en", "de", options));
    assertInstanceOf(IllegalArgumentException.class, thrown);
    assertEquals("Specify either " + name + " or customizations, not both.", thrown.getMessage());
    assertTrue(wm.getAllServeEvents().isEmpty());
  }

  @Test
  void parsesTheCustomizationsOfEachText() throws Exception {
    wm.stubFor(
        post("/v2/translate")
            .willReturn(
                okJson(
                    "{\"translations\":[{\"detected_source_language\":\"EN\",\"text\":\"x\","
                        + "\"billed_characters\":5,\"customizations\":{\"glossary_ids\":[\"g1\"],"
                        + "\"skipped_translation_memories\":[{\"translation_memory_id\":\"t2\","
                        + "\"reason\":\"language_pair_not_supported\"}],"
                        + "\"translation_memory_search_capped\":true}},"
                        + "{\"detected_source_language\":\"EN\",\"text\":\"y\","
                        + "\"billed_characters\":3,\"customizations\":{\"glossary_ids\":[]}}]}")));
    List<TextResult> results = client.translateText(Arrays.asList("a", "b"), null, "de");

    TextResultCustomizations first = results.get(0).getCustomizations();
    assertEquals(Collections.singletonList("g1"), first.getGlossaryIds());
    assertEquals(1, first.getSkippedTranslationMemories().size());
    SkippedTranslationMemory skipped = first.getSkippedTranslationMemories().get(0);
    assertEquals("t2", skipped.getTranslationMemoryId());
    assertEquals("language_pair_not_supported", skipped.getReason());
    assertSame(Boolean.TRUE, first.getTranslationMemorySearchCapped());

    TextResultCustomizations second = results.get(1).getCustomizations();
    assertEquals(Collections.emptyList(), second.getGlossaryIds());
    assertNull(second.getSkippedTranslationMemories());
    assertNull(second.getTranslationMemorySearchCapped());
  }

  @Test
  void parsesMissingCustomizationsFieldsAsNull() throws Exception {
    wm.stubFor(
        post("/v2/translate")
            .willReturn(
                okJson(
                    "{\"translations\":[{\"detected_source_language\":\"EN\",\"text\":\"x\","
                        + "\"billed_characters\":5},"
                        + "{\"detected_source_language\":\"FR\",\"text\":\"y\","
                        + "\"billed_characters\":3,\"customizations\":{}},"
                        + "{\"detected_source_language\":\"DE\",\"text\":\"z\","
                        + "\"billed_characters\":1,"
                        + "\"customizations\":{\"skipped_translation_memories\":[{}]}}]}")));
    List<TextResult> results = client.translateText(Arrays.asList("a", "b", "c"), null, "de");

    assertNull(results.get(0).getCustomizations());

    TextResultCustomizations empty = results.get(1).getCustomizations();
    assertNull(empty.getGlossaryIds());
    assertNull(empty.getSkippedTranslationMemories());
    assertNull(empty.getTranslationMemorySearchCapped());
    assertNull(empty.getTranslationMemoryMatches());

    SkippedTranslationMemory skipped =
        results.get(2).getCustomizations().getSkippedTranslationMemories().get(0);
    assertNull(skipped.getTranslationMemoryId());
    assertNull(skipped.getReason());

    String[] texts = {"x", "y", "z"};
    String[] languages = {"en", "fr", "de"};
    long[] billed = {5, 3, 1};
    for (int i = 0; i < 3; i++) {
      assertEquals(texts[i], results.get(i).getText());
      assertEquals(languages[i], results.get(i).getDetectedSourceLanguage());
      assertEquals(billed[i], results.get(i).getBilledCharacters());
    }
  }

  @Test
  void parsesTranslationMemoryMatches() throws Exception {
    wm.stubFor(
        post("/v2/translate")
            .willReturn(
                okJson(
                    "{\"translations\":[{\"detected_source_language\":\"EN\",\"text\":\"x\","
                        + "\"billed_characters\":5,\"customizations\":{"
                        + "\"translation_memory_matches\":[{\"translation_memory_id\":\"t1\","
                        + "\"segment_id\":\"s1\",\"match_score\":87.5,\"unknown\":1,"
                        + "\"text_ranges\":[{\"start\":0,\"end\":5},{\"start\":7,\"end\":12}]},"
                        + "{\"translation_memory_id\":\"t2\",\"segment_id\":\"s2\","
                        + "\"match_score\":100}]}},"
                        + "{\"detected_source_language\":\"EN\",\"text\":\"y\","
                        + "\"billed_characters\":3,"
                        + "\"customizations\":{\"translation_memory_matches\":[]}}]}")));
    List<TextResult> results = client.translateText(Arrays.asList("a", "b"), null, "de");

    List<TranslationMemoryMatch> matches =
        results.get(0).getCustomizations().getTranslationMemoryMatches();
    assertEquals(2, matches.size());
    TranslationMemoryMatch full = matches.get(0);
    assertEquals("t1", full.getTranslationMemoryId());
    assertEquals("s1", full.getSegmentId());
    assertEquals(Double.valueOf(87.5), full.getMatchScore());
    assertEquals(2, full.getTextRanges().size());
    assertEquals(0, full.getTextRanges().get(0).getStart());
    assertEquals(5, full.getTextRanges().get(0).getEnd());
    assertEquals(7, full.getTextRanges().get(1).getStart());
    assertEquals(12, full.getTextRanges().get(1).getEnd());
    TranslationMemoryMatch withoutRanges = matches.get(1);
    assertEquals("t2", withoutRanges.getTranslationMemoryId());
    assertEquals(Double.valueOf(100), withoutRanges.getMatchScore());
    assertNull(withoutRanges.getTextRanges());

    assertEquals(
        Collections.emptyList(), results.get(1).getCustomizations().getTranslationMemoryMatches());
  }
}
