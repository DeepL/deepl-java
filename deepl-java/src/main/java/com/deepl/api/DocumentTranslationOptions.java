// Copyright 2022 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.jetbrains.annotations.Nullable;

/**
 * Options to control document translation behaviour. These options may be provided to {@link
 * DeepLClient#translateDocument} overloads.
 *
 * <p>All properties have corresponding setters in fluent-style, so the following is possible:
 * <code>
 *      DocumentTranslationOptions options = new DocumentTranslationOptions()
 *          .setFormality(Formality.Less).setGlossary("f63c02c5-f056-..");
 * </code>
 */
public class DocumentTranslationOptions extends BaseRequestOptions {
  private Formality formality;
  private String formalityString;
  private String glossaryId;
  private List<String> glossaryIds;
  private String styleId;
  private String styleProfileId;
  private String translationMemoryId;
  private @Nullable List<String> translationMemoryIds;
  private Integer translationMemoryThreshold;
  private @Nullable List<String> customInstructions;
  private String outputFormat;
  private @Nullable Boolean enableWatermark;
  private @Nullable String filename;
  private @Nullable Duration timeout;

  /**
   * Sets whether translations should lean toward formal or informal language. This option is only
   * applicable for target languages that support the formality option. By default, this value is
   * <code>null</code> and translations use the default formality.
   *
   * @see Language#getSupportsFormality()
   * @see Formality
   */
  public DocumentTranslationOptions setFormality(Formality formality) {
    this.formality = formality;
    this.formalityString = null;
    return this;
  }

  /**
   * Sets the formality as a string, which is sent to the API as given, for example <code>"less"
   * </code>. Use this for values not yet in {@link Formality}. By default, this value is <code>null
   * </code> and translations use the default formality.
   *
   * @see #setFormality(Formality)
   */
  public DocumentTranslationOptions setFormality(String formality) {
    this.formalityString = formality;
    this.formality = null;
    return this;
  }

  /**
   * Sets the glossary to use with the translation. By default, this value is <code>null</code> and
   * no glossary is used. <code>null</code> leaves the option unset.
   *
   * @throws IllegalArgumentException If <code>glossary</code> has no ID.
   */
  public DocumentTranslationOptions setGlossary(@Nullable IGlossary glossary) {
    return setGlossary(
        glossary == null ? null : ResourceIds.ofObject("glossary", glossary.getGlossaryId()));
  }

  /**
   * Sets the glossary to use with the translation. By default, this value is <code>null</code> and
   * no glossary is used.
   *
   * @throws IllegalArgumentException If <code>glossaryId</code> is empty; <code>null</code> leaves
   *     the option unset.
   */
  public DocumentTranslationOptions setGlossary(String glossaryId) {
    this.glossaryId = ResourceIds.optional("glossaryId", glossaryId);
    return this;
  }

  /**
   * Sets the list of glossary IDs to use with the translation, up to a maximum of 5. Glossaries are
   * applied in the order provided (first match wins). By default, this value is <code>null</code>
   * and no glossaries are used. This option requires a source language to be set and cannot be
   * combined with {@link #setGlossary}.
   *
   * @throws IllegalArgumentException If an entry is empty, or a glossary has no ID.
   * @throws NullPointerException If an entry is <code>null</code>.
   */
  public DocumentTranslationOptions setGlossaryIds(List<String> glossaryIds) {
    this.glossaryIds = ResourceIds.list(glossaryIds);
    return this;
  }

  /**
   * Sets the list of glossary IDs to use with the translation, up to a maximum of 5. Glossaries are
   * applied in the order provided (first match wins). By default, this value is <code>null</code>
   * and no glossaries are used. This option requires a source language to be set and cannot be
   * combined with {@link #setGlossary}.
   *
   * @throws IllegalArgumentException If an entry is empty, or a glossary has no ID.
   * @throws NullPointerException If an entry is <code>null</code>.
   */
  public DocumentTranslationOptions setGlossaryIds(String... glossaryIds) {
    this.glossaryIds = ResourceIds.list(glossaryIds == null ? null : Arrays.asList(glossaryIds));
    return this;
  }

  /**
   * Sets the list of glossaries to use with the translation, up to a maximum of 5. Glossaries are
   * applied in the order provided (first match wins). By default, this value is <code>null</code>
   * and no glossaries are used. This option requires a source language to be set and cannot be
   * combined with {@link #setGlossary}.
   *
   * @throws IllegalArgumentException If an entry is empty, or a glossary has no ID.
   * @throws NullPointerException If an entry or the array of further entries is <code>null</code>.
   */
  public DocumentTranslationOptions setGlossaryIds(IGlossary first, IGlossary... more) {
    Objects.requireNonNull(more, "glossaryIds");
    // The separate first parameter keeps the zero-argument call setGlossaryIds() on String...
    IGlossary[] glossaries = new IGlossary[more.length + 1];
    glossaries[0] = first;
    System.arraycopy(more, 0, glossaries, 1, more.length);
    this.glossaryIds = glossaryIdsOf(glossaries);
    return this;
  }

  private static List<String> glossaryIdsOf(IGlossary[] glossaries) {
    List<String> ids = new ArrayList<>();
    for (IGlossary glossary : glossaries) {
      Objects.requireNonNull(glossary, "glossaryIds");
      ids.add(ResourceIds.ofObject("glossary", glossary.getGlossaryId()));
    }
    return ids;
  }

  /**
   * Sets the ID of a style rule to use with the translation. By default, this value is <code>
   * null</code> and no style rule is used.
   *
   * @throws IllegalArgumentException If <code>styleRuleId</code> is empty; <code>null</code> leaves
   *     the option unset.
   */
  public DocumentTranslationOptions setStyleRule(String styleRuleId) {
    this.styleId = ResourceIds.optional("styleRuleId", styleRuleId);
    return this;
  }

  /**
   * Sets the style rule to use with the translation. By default, this value is <code>null</code>
   * and no style rule is used. <code>null</code> leaves the option unset.
   *
   * @throws IllegalArgumentException If <code>styleRule</code> has no ID.
   */
  public DocumentTranslationOptions setStyleRule(@Nullable StyleRuleInfo styleRule) {
    return setStyleRule(
        styleRule == null ? null : ResourceIds.ofObject("styleRule", styleRule.getStyleId()));
  }

  /**
   * Sets the ID of a style profile to use with the translation. A style profile applies its
   * glossaries, style rules and translation memories through one ID; components that do not fit the
   * language pair are left out. By default, this value is <code>null</code> and no style profile is
   * used. The API rejects combining a style profile with glossaries, a style rule, a translation
   * memory, a translation memory threshold or custom instructions.
   *
   * @throws IllegalArgumentException If <code>styleProfileId</code> is empty; <code>null</code>
   *     leaves the option unset.
   */
  public DocumentTranslationOptions setStyleProfile(String styleProfileId) {
    this.styleProfileId = ResourceIds.optional("styleProfileId", styleProfileId);
    return this;
  }

  /**
   * Sets the style profile to use with the translation. By default, this value is <code>null
   * </code> and no style profile is used. See {@link #setStyleProfile(String)}. <code>null</code>
   * leaves the option unset.
   *
   * @throws IllegalArgumentException If <code>styleProfile</code> has no ID.
   */
  public DocumentTranslationOptions setStyleProfile(@Nullable StyleProfile styleProfile) {
    return setStyleProfile(
        styleProfile == null
            ? null
            : ResourceIds.ofObject("styleProfile", styleProfile.getStyleProfileId()));
  }

  /**
   * Sets the ID of a translation memory to use with the translation. By default, this value is
   * <code>null</code> and no translation memory is used.
   *
   * @throws IllegalArgumentException If <code>translationMemoryId</code> is empty; <code>null
   *     </code> leaves the option unset.
   */
  public DocumentTranslationOptions setTranslationMemory(String translationMemoryId) {
    this.translationMemoryId = ResourceIds.optional("translationMemoryId", translationMemoryId);
    return this;
  }

  /**
   * Sets the translation memory to use with the translation. By default, this value is <code>null
   * </code> and no translation memory is used. <code>null</code> leaves the option unset.
   *
   * @throws IllegalArgumentException If <code>translationMemory</code> has no ID.
   */
  public DocumentTranslationOptions setTranslationMemory(
      @Nullable TranslationMemoryInfo translationMemory) {
    return setTranslationMemory(
        translationMemory == null
            ? null
            : ResourceIds.ofObject(
                "translationMemory", translationMemory.getTranslationMemoryId()));
  }

  /**
   * Sets the IDs of up to 5 translation memories to use with the translation. Each segment is
   * compared against all of them and the best match is applied; the order of the list does not set
   * a priority. The API leaves out translation memories it cannot use, for example ones for another
   * language pair, without an error. By default, this value is <code>null</code> and no translation
   * memories are used; an empty list is not sent either. The API rejects combining this option with
   * {@link #setTranslationMemory} or a style profile.
   *
   * @throws IllegalArgumentException If an entry is empty.
   * @throws NullPointerException If an entry is <code>null</code>.
   */
  public DocumentTranslationOptions setTranslationMemoryIds(
      @Nullable List<String> translationMemoryIds) {
    this.translationMemoryIds = ResourceIds.list("translationMemoryIds", translationMemoryIds);
    return this;
  }

  /**
   * Sets the IDs of up to 5 translation memories to use with the translation. See {@link
   * #setTranslationMemoryIds(List)}.
   *
   * @throws IllegalArgumentException If an entry is empty.
   * @throws NullPointerException If an entry is <code>null</code>.
   */
  public DocumentTranslationOptions setTranslationMemoryIds(String... translationMemoryIds) {
    this.translationMemoryIds =
        ResourceIds.list(
            "translationMemoryIds",
            translationMemoryIds == null ? null : Arrays.asList(translationMemoryIds));
    return this;
  }

  /**
   * Sets up to 5 translation memories to use with the translation. See {@link
   * #setTranslationMemoryIds(List)}.
   *
   * @throws IllegalArgumentException If a translation memory has no ID.
   * @throws NullPointerException If an entry or the array of further entries is <code>null</code>.
   */
  public DocumentTranslationOptions setTranslationMemoryIds(
      TranslationMemoryInfo first, TranslationMemoryInfo... more) {
    Objects.requireNonNull(more, "translationMemoryIds");
    // The separate first parameter keeps the zero-argument call on String...
    List<String> ids = new ArrayList<>();
    ids.add(translationMemoryIdOf(first));
    for (TranslationMemoryInfo translationMemory : more) {
      ids.add(translationMemoryIdOf(translationMemory));
    }
    this.translationMemoryIds = ids;
    return this;
  }

  private static String translationMemoryIdOf(TranslationMemoryInfo translationMemory) {
    Objects.requireNonNull(translationMemory, "translationMemoryIds");
    return ResourceIds.ofObject("translationMemory", translationMemory.getTranslationMemoryId());
  }

  /**
   * Sets the threshold for translation memory matches, from 0 to 100. By default, this value is
   * <code>null</code> and the API default threshold is used. It applies to the translation memory
   * set with {@link #setTranslationMemory} or to every one set with {@link
   * #setTranslationMemoryIds(List)}; without either, translating throws an {@link
   * IllegalArgumentException} before any request is sent.
   *
   * @throws IllegalArgumentException If the threshold is outside 0 to 100.
   */
  public DocumentTranslationOptions setTranslationMemoryThreshold(
      Integer translationMemoryThreshold) {
    if (translationMemoryThreshold != null
        && (translationMemoryThreshold < 0 || translationMemoryThreshold > 100)) {
      throw new IllegalArgumentException("translationMemoryThreshold must be between 0 and 100");
    }
    this.translationMemoryThreshold = translationMemoryThreshold;
    return this;
  }

  /**
   * Sets custom instructions to influence the translation, for example <code>"Use a friendly,
   * diplomatic tone"</code>. The API accepts up to 10 instructions of at most 300 characters each,
   * and rejects combining them with a style profile. By default, this value is <code>null</code>
   * and no custom instructions are used; an empty list is not sent either. A <code>null</code>
   * entry throws a {@link NullPointerException} when the request is built, before it is sent.
   */
  public DocumentTranslationOptions setCustomInstructions(
      @Nullable List<String> customInstructions) {
    this.customInstructions =
        customInstructions == null ? null : new ArrayList<>(customInstructions);
    return this;
  }

  /**
   * Sets the file format of the translated document, as a file extension, for example <code>
   * "docx"</code>. By default, this value is <code>null</code> and the translated document has the
   * same format as the input document.
   */
  public DocumentTranslationOptions setOutputFormat(String outputFormat) {
    this.outputFormat = outputFormat;
    return this;
  }

  /**
   * Sets whether a "Translated by DeepL" watermark is added to the translated document. The API
   * supports watermarks only for <code>docx</code> and <code>pdf</code> output and ignores this
   * option for other output formats. By default, this value is <code>null</code> and the option is
   * not sent, so the API default (no watermark) applies.
   */
  public DocumentTranslationOptions setEnableWatermark(@Nullable Boolean enableWatermark) {
    this.enableWatermark = enableWatermark;
    return this;
  }

  /**
   * Sets the file name sent with the upload, for example <code>"report.docx"</code>. The file
   * extension determines the document type. It is used in place of the input file's name and of the
   * <code>fileName</code> argument of the stream overloads. By default, this value is <code>null
   * </code> and the file name of the input is used.
   */
  public DocumentTranslationOptions setFilename(@Nullable String filename) {
    this.filename = filename;
    return this;
  }

  /**
   * Sets the maximum time {@link DeepLClient#translateDocument} waits for the translation to finish
   * after the upload. When it expires, <code>translateDocument</code> throws a {@link
   * DocumentTranslationException} that carries the document handle, so the document can still be
   * retrieved. This is a client-side limit and is not sent to the API. By default, this value is
   * <code>null</code> and there is no limit; a duration too long to count in nanoseconds (about 292
   * years) also means no limit.
   */
  public DocumentTranslationOptions setTimeout(@Nullable Duration timeout) {
    this.timeout = timeout;
    return this;
  }

  /** Gets the current formality setting. */
  public Formality getFormality() {
    return formality;
  }

  /** The formality set as a string, sent in place of {@link #getFormality()}. */
  String getFormalityString() {
    return formalityString;
  }

  /** Gets the current glossary ID. */
  public String getGlossaryId() {
    return glossaryId;
  }

  /** Gets the current list of glossary IDs. */
  public List<String> getGlossaryIds() {
    return glossaryIds;
  }

  /** Gets the current style rule ID. */
  public String getStyleId() {
    return styleId;
  }

  /** Gets the current style profile ID. */
  public String getStyleProfileId() {
    return styleProfileId;
  }

  /** Gets the current translation memory ID. */
  public String getTranslationMemoryId() {
    return translationMemoryId;
  }

  /** Gets the current list of translation memory IDs. */
  public @Nullable List<String> getTranslationMemoryIds() {
    return translationMemoryIds;
  }

  /** Gets the current translation memory threshold. */
  public Integer getTranslationMemoryThreshold() {
    return translationMemoryThreshold;
  }

  /** Gets the current custom instructions. */
  public @Nullable List<String> getCustomInstructions() {
    return customInstructions;
  }

  /** Gets the current output format. */
  public String getOutputFormat() {
    return outputFormat;
  }

  /** Gets the current watermark setting, or <code>null</code> if it is not set. */
  public @Nullable Boolean getEnableWatermark() {
    return enableWatermark;
  }

  /** Gets the file name set with {@link #setFilename}, or <code>null</code> if it is not set. */
  public @Nullable String getFilename() {
    return filename;
  }

  /**
   * Gets the wait limit of {@link DeepLClient#translateDocument}, or <code>null</code> if unset.
   */
  public @Nullable Duration getTimeout() {
    return timeout;
  }

  /** {@inheritDoc} */
  @Override
  public DocumentTranslationOptions setExtraBodyParameters(Map<String, ?> extraBodyParameters) {
    super.setExtraBodyParameters(extraBodyParameters);
    return this;
  }
}
