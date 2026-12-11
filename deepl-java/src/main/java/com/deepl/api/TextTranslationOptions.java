// Copyright 2022 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Options to control text translation behaviour. These options may be provided to {@link
 * DeepLClient#translateText} overloads.
 *
 * <p>All properties have corresponding setters in fluent-style, so the following is possible:
 * <code>
 *      TextTranslationOptions options = new TextTranslationOptions()
 *          .setFormality(Formality.Less)
 *          .setCustomizations(new TranslationCustomizations().setGlossaryIds("f63c02c5-f056-.."));
 * </code>
 */
public class TextTranslationOptions extends BaseRequestOptions {
  private Formality formality;
  private String formalityString;
  private String glossaryId;
  private List<String> glossaryIds;
  private String styleId;
  private String styleProfileId;
  private String translationMemoryId;
  private Integer translationMemoryThreshold;
  private Boolean showTranslationMemoryMatches;
  private SentenceSplittingMode sentenceSplittingMode;
  private String sentenceSplittingModeString;
  private boolean preserveFormatting = false;
  private String context;
  private String tagHandling;
  private String tagHandlingVersion;
  private String modelType;
  private boolean outlineDetection = true;
  private Iterable<String> ignoreTags;
  private Iterable<String> nonSplittingTags;
  private Iterable<String> splittingTags;
  private Iterable<String> customInstructions;
  private TranslationCustomizations customizations;

  /**
   * Sets whether translations should lean toward formal or informal language. This option is only
   * applicable for target languages that support the formality option. By default, this value is
   * <code>null</code> and<code>null</code> translations use the default formality.
   *
   * @see Language#getSupportsFormality()
   * @see Formality
   */
  public TextTranslationOptions setFormality(Formality formality) {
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
  public TextTranslationOptions setFormality(String formality) {
    this.formalityString = formality;
    this.formality = null;
    return this;
  }

  /**
   * Sets the glossary to use with the translation. By default, this value is <code>null</code> and
   * no glossary is used. <code>null</code> leaves the option unset.
   *
   * @deprecated Use {@link #setCustomizations(TranslationCustomizations)} instead.
   */
  @Deprecated
  public TextTranslationOptions setGlossary(@Nullable IGlossary glossary) {
    return setGlossary(glossary == null ? null : glossary.getGlossaryId());
  }

  /**
   * Sets the glossary to use with the translation. By default, this value is <code>null</code> and
   * no glossary is used.
   *
   * @deprecated Use {@link #setCustomizations(TranslationCustomizations)} instead.
   */
  @Deprecated
  public TextTranslationOptions setGlossary(String glossaryId) {
    this.glossaryId = glossaryId;
    return this;
  }

  /**
   * Sets the list of glossary IDs to use with the translation, up to a maximum of 5. Glossaries are
   * applied in the order provided (first match wins). By default, this value is <code>null</code>
   * and no glossaries are used. This option cannot be combined with {@link #setGlossary}.
   *
   * @throws IllegalArgumentException If an entry is empty, or a glossary has no ID.
   * @throws NullPointerException If an entry is <code>null</code>.
   * @deprecated Use {@link #setCustomizations(TranslationCustomizations)} instead.
   */
  @Deprecated
  public TextTranslationOptions setGlossaryIds(List<String> glossaryIds) {
    this.glossaryIds = ResourceIds.list(glossaryIds);
    return this;
  }

  /**
   * Sets the list of glossary IDs to use with the translation, up to a maximum of 5. Glossaries are
   * applied in the order provided (first match wins). By default, this value is <code>null</code>
   * and no glossaries are used. This option cannot be combined with {@link #setGlossary}.
   *
   * @throws IllegalArgumentException If an entry is empty, or a glossary has no ID.
   * @throws NullPointerException If an entry is <code>null</code>.
   * @deprecated Use {@link #setCustomizations(TranslationCustomizations)} instead.
   */
  @Deprecated
  public TextTranslationOptions setGlossaryIds(String... glossaryIds) {
    this.glossaryIds = ResourceIds.list(glossaryIds == null ? null : Arrays.asList(glossaryIds));
    return this;
  }

  /**
   * Sets the list of glossaries to use with the translation, up to a maximum of 5. Glossaries are
   * applied in the order provided (first match wins). By default, this value is <code>null</code>
   * and no glossaries are used. This option cannot be combined with {@link #setGlossary}. To pass a
   * list, pass the glossary IDs to {@link #setGlossaryIds(List)}.
   *
   * @throws IllegalArgumentException If an entry is empty, or a glossary has no ID.
   * @throws NullPointerException If an entry or the array of further entries is <code>null</code>.
   * @deprecated Use {@link #setCustomizations(TranslationCustomizations)} instead.
   */
  @Deprecated
  public TextTranslationOptions setGlossaryIds(IGlossary first, IGlossary... more) {
    // The separate first parameter keeps the zero-argument call setGlossaryIds() on String...
    this.glossaryIds = ResourceIds.ofGlossaries(first, more);
    return this;
  }

  /**
   * Sets the ID of a style rule to use with the translation. By default, this value is <code>
   * null</code> and no style rule is used.
   *
   * @deprecated Use {@link #setCustomizations(TranslationCustomizations)} instead.
   */
  @Deprecated
  public TextTranslationOptions setStyleRule(String styleRuleId) {
    this.styleId = styleRuleId;
    return this;
  }

  /**
   * Sets the style rule to use with the translation. By default, this value is <code>null</code>
   * and no style rule is used. <code>null</code> leaves the option unset.
   *
   * @deprecated Use {@link #setCustomizations(TranslationCustomizations)} instead.
   */
  @Deprecated
  public TextTranslationOptions setStyleRule(@Nullable StyleRuleInfo styleRule) {
    return setStyleRule(styleRule == null ? null : styleRule.getStyleId());
  }

  /**
   * Sets the ID of a style profile to use with the translation. A style profile applies its
   * glossaries, style rules and translation memories through one ID; components that do not fit the
   * language pair are left out. By default, this value is <code>null</code> and no style profile is
   * used. The API rejects combining a style profile with glossaries, a style rule, a translation
   * memory, a translation memory threshold or custom instructions.
   */
  public TextTranslationOptions setStyleProfile(String styleProfileId) {
    this.styleProfileId = styleProfileId;
    return this;
  }

  /**
   * Sets the style profile to use with the translation. By default, this value is <code>null
   * </code> and no style profile is used. See {@link #setStyleProfile(String)}. <code>null</code>
   * leaves the option unset.
   */
  public TextTranslationOptions setStyleProfile(@Nullable StyleProfile styleProfile) {
    return setStyleProfile(styleProfile == null ? null : styleProfile.getStyleProfileId());
  }

  /**
   * Sets the ID of a translation memory to use with the translation. By default, this value is
   * <code>null</code> and no translation memory is used.
   *
   * @deprecated Use {@link #setCustomizations(TranslationCustomizations)} instead.
   */
  @Deprecated
  public TextTranslationOptions setTranslationMemory(String translationMemoryId) {
    this.translationMemoryId = translationMemoryId;
    return this;
  }

  /**
   * Sets the translation memory to use with the translation. By default, this value is <code>null
   * </code> and no translation memory is used. <code>null</code> leaves the option unset.
   *
   * @deprecated Use {@link #setCustomizations(TranslationCustomizations)} instead.
   */
  @Deprecated
  public TextTranslationOptions setTranslationMemory(
      @Nullable TranslationMemoryInfo translationMemory) {
    return setTranslationMemory(
        translationMemory == null ? null : translationMemory.getTranslationMemoryId());
  }

  /**
   * Sets the threshold for translation memory matches. By default, this value is <code>null</code>
   * and the API default threshold is used. Note: a translation memory must also be set via {@link
   * #setTranslationMemory}, otherwise an error will be thrown at translation time.
   *
   * @deprecated Use {@link #setCustomizations(TranslationCustomizations)} instead.
   */
  @Deprecated
  public TextTranslationOptions setTranslationMemoryThreshold(Integer translationMemoryThreshold) {
    if (translationMemoryThreshold != null
        && (translationMemoryThreshold < 0 || translationMemoryThreshold > 100)) {
      throw new IllegalArgumentException("translationMemoryThreshold must be between 0 and 100");
    }
    this.translationMemoryThreshold = translationMemoryThreshold;
    return this;
  }

  /**
   * Sets whether each translated text should list the translation memory segments that were
   * integrated into it, see {@link TextResultCustomizations#getTranslationMemoryMatches()}. By
   * default, this value is <code>null</code>, the option is not sent and the API default (<code>
   * false</code>) applies. The request must use a translation memory, set with {@link
   * #setCustomizations(TranslationCustomizations)}, the deprecated {@link
   * #setTranslationMemory(String)} or linked through a style profile; without one the API rejects
   * the request. Setting this option increases response time.
   *
   * @param showTranslationMemoryMatches <code>true</code> to return the matches, <code>false
   *     </code> to send <code>false</code>, or <code>null</code> to leave the option unset.
   */
  public TextTranslationOptions setShowTranslationMemoryMatches(
      @Nullable Boolean showTranslationMemoryMatches) {
    this.showTranslationMemoryMatches = showTranslationMemoryMatches;
    return this;
  }

  /**
   * Specifies additional context to influence translations, that is not translated itself.
   * Characters in the `context` parameter are not counted toward billing. See the API documentation
   * for more information and example usage.
   */
  public TextTranslationOptions setContext(String context) {
    this.context = context;
    return this;
  }

  /**
   * Specifies how input translation text should be split into sentences. By default, this value is
   * <code>null</code> and the default sentence splitting mode is used.
   *
   * @see SentenceSplittingMode
   */
  public TextTranslationOptions setSentenceSplittingMode(
      SentenceSplittingMode sentenceSplittingMode) {
    this.sentenceSplittingMode = sentenceSplittingMode;
    this.sentenceSplittingModeString = null;
    return this;
  }

  /**
   * Sets the sentence splitting mode as a string, which is sent to the API as given in <code>
   * split_sentences</code>, for example <code>"nonewlines"</code>. Use this for values not yet in
   * {@link SentenceSplittingMode}.
   *
   * @see #setSentenceSplittingMode(SentenceSplittingMode)
   */
  public TextTranslationOptions setSentenceSplittingMode(String sentenceSplittingMode) {
    this.sentenceSplittingModeString = sentenceSplittingMode;
    this.sentenceSplittingMode = null;
    return this;
  }

  /**
   * Sets whether formatting should be preserved in translations. Set to <code>true</code> to
   * prevent the translation engine from correcting some formatting aspects, and instead leave the
   * formatting unchanged, default is <code>false</code>.
   */
  public TextTranslationOptions setPreserveFormatting(boolean preserveFormatting) {
    this.preserveFormatting = preserveFormatting;
    return this;
  }

  /**
   * Set the type of tags to parse before translation, only <code>"xml"</code> and <code>"html"
   * </code> are currently available. By default, this value is <code>null</code> and no
   * tag-handling is used.
   */
  public TextTranslationOptions setTagHandling(String tagHandling) {
    this.tagHandling = tagHandling;
    return this;
  }

  /**
   * Set the type of tags to parse before translation. By default, this value is <code>null</code>
   * and no tag-handling is used.
   *
   * @see TagHandlingMode
   */
  public TextTranslationOptions setTagHandling(TagHandlingMode tagHandling) {
    this.tagHandling = tagHandling != null ? tagHandling.getValue() : null;
    return this;
  }

  /**
   * Sets the version of tag handling algorithm to use. By default, this value is <code>null</code>
   * and the API default is used.
   */
  public TextTranslationOptions setTagHandlingVersion(String tagHandlingVersion) {
    this.tagHandlingVersion = tagHandlingVersion;
    return this;
  }

  /**
   * Sets the version of tag handling algorithm to use. By default, this value is <code>null</code>
   * and the API default is used.
   *
   * @see TagHandlingVersion
   */
  public TextTranslationOptions setTagHandlingVersion(TagHandlingVersion tagHandlingVersion) {
    this.tagHandlingVersion = tagHandlingVersion != null ? tagHandlingVersion.getValue() : null;
    return this;
  }

  /**
   * Set the type of model to use for a text translation. Currently supported values: <code>
   * "quality_optimized"</code> use a translation model that maximizes translation quality, at the
   * cost of response time. This option may be unavailable for some language pairs and the API would
   * respond with an error in this case; <code>"prefer_quality_optimized"</code> use the
   * highest-quality translation model for the given language pair; <code>"latency_optimized"
   * </code> use a translation model that minimizes response time, at the cost of translation
   * quality.
   */
  public TextTranslationOptions setModelType(String modelType) {
    this.modelType = modelType;
    return this;
  }

  /**
   * Set the type of model to use for a text translation. By default, this value is <code>null
   * </code> and the API default model type is used.
   *
   * @see ModelType
   */
  public TextTranslationOptions setModelType(ModelType modelType) {
    this.modelType = modelType != null ? modelType.getValue() : null;
    return this;
  }

  /**
   * Sets whether outline detection is used; set to <code>false</code> to disable automatic tag
   * detection, default is <code>true</code>.
   */
  public TextTranslationOptions setOutlineDetection(boolean outlineDetection) {
    this.outlineDetection = outlineDetection;
    return this;
  }

  /**
   * Sets the list of XML tags containing content that should not be translated. By default, this
   * value is <code>null</code> and no tags are specified. A <code>null</code> entry throws a {@link
   * NullPointerException} when the request is built, before it is sent.
   */
  public TextTranslationOptions setIgnoreTags(Iterable<String> ignoreTags) {
    this.ignoreTags = ignoreTags;
    return this;
  }

  /**
   * Sets the XML tags containing content that should not be translated, as a comma-separated string
   * such as <code>"a,b"</code>, which is sent as the list of its comma-separated tags. By default,
   * this value is <code>null</code> and no tags are specified.
   */
  public TextTranslationOptions setIgnoreTags(String ignoreTags) {
    this.ignoreTags = ignoreTags != null ? Collections.singletonList(ignoreTags) : null;
    return this;
  }

  /**
   * Sets the list of XML tags that should not be used to split text into sentences. By default,
   * this value is <code>null</code> and no tags are specified. A <code>null</code> entry throws a
   * {@link NullPointerException} when the request is built, before it is sent.
   */
  public TextTranslationOptions setNonSplittingTags(Iterable<String> nonSplittingTags) {
    this.nonSplittingTags = nonSplittingTags;
    return this;
  }

  /**
   * Sets the XML tags that should not be used to split text into sentences, as a comma-separated
   * string such as <code>"a,b"</code>, which is sent as the list of its comma-separated tags. By
   * default, this value is <code>null</code> and no tags are specified.
   */
  public TextTranslationOptions setNonSplittingTags(String nonSplittingTags) {
    this.nonSplittingTags =
        nonSplittingTags != null ? Collections.singletonList(nonSplittingTags) : null;
    return this;
  }

  /**
   * Set the list of XML tags that should be used to split text into sentences. By default, this
   * value is <code>null</code> and no tags are specified. A <code>null</code> entry throws a {@link
   * NullPointerException} when the request is built, before it is sent.
   */
  public TextTranslationOptions setSplittingTags(Iterable<String> splittingTags) {
    this.splittingTags = splittingTags;
    return this;
  }

  /**
   * Sets the XML tags that should be used to split text into sentences, as a comma-separated string
   * such as <code>"a,b"</code>, which is sent as the list of its comma-separated tags. By default,
   * this value is <code>null</code> and no tags are specified.
   */
  public TextTranslationOptions setSplittingTags(String splittingTags) {
    this.splittingTags = splittingTags != null ? Collections.singletonList(splittingTags) : null;
    return this;
  }

  /**
   * Sets custom instructions to influence translations. By default, this value is <code>null</code>
   * and no custom instructions are used. A <code>null</code> entry throws a {@link
   * NullPointerException} when the request is built, before it is sent.
   *
   * @deprecated Use {@link #setCustomizations(TranslationCustomizations)} instead.
   */
  @Deprecated
  public TextTranslationOptions setCustomInstructions(Iterable<String> customInstructions) {
    this.customInstructions = customInstructions;
    return this;
  }

  /**
   * Sets the customizations of the translation: glossaries, a style rule, custom instructions,
   * translation memories and example documents. By default, this value is <code>null</code> and no
   * customizations are sent. They replace the deprecated glossary, glossary IDs, style rule,
   * translation memory, translation memory threshold and custom instructions options; setting
   * customizations together with any of these or with a style profile throws a {@link
   * CustomizationsConflictException} when translating, before any request.
   *
   * @see TranslationCustomizations
   */
  public TextTranslationOptions setCustomizations(
      @Nullable TranslationCustomizations customizations) {
    this.customizations = customizations;
    return this;
  }

  /** Gets the current customizations. */
  public @Nullable TranslationCustomizations getCustomizations() {
    return customizations;
  }

  /** Gets the current formality setting. */
  public Formality getFormality() {
    return formality;
  }

  /** The formality set as a string, sent in place of {@link #getFormality()}. */
  String getFormalityString() {
    return formalityString;
  }

  /** The sentence splitting mode set as a string, sent in place of the enum value. */
  String getSentenceSplittingModeString() {
    return sentenceSplittingModeString;
  }

  /**
   * Gets the current glossary ID.
   *
   * @deprecated Use {@link #setCustomizations(TranslationCustomizations)} instead.
   */
  @Deprecated
  public String getGlossaryId() {
    return glossaryId;
  }

  /**
   * Gets the current list of glossary IDs.
   *
   * @deprecated Use {@link #setCustomizations(TranslationCustomizations)} instead.
   */
  @Deprecated
  public List<String> getGlossaryIds() {
    return glossaryIds;
  }

  /**
   * Gets the current style rule ID.
   *
   * @deprecated Use {@link #setCustomizations(TranslationCustomizations)} instead.
   */
  @Deprecated
  public String getStyleId() {
    return styleId;
  }

  /** Gets the current style profile ID. */
  public String getStyleProfileId() {
    return styleProfileId;
  }

  /**
   * Gets the current translation memory ID.
   *
   * @deprecated Use {@link #setCustomizations(TranslationCustomizations)} instead.
   */
  @Deprecated
  public String getTranslationMemoryId() {
    return translationMemoryId;
  }

  /**
   * Gets the current translation memory threshold.
   *
   * @deprecated Use {@link #setCustomizations(TranslationCustomizations)} instead.
   */
  @Deprecated
  public Integer getTranslationMemoryThreshold() {
    return translationMemoryThreshold;
  }

  /** Gets the current show translation memory matches setting. */
  public @Nullable Boolean getShowTranslationMemoryMatches() {
    return showTranslationMemoryMatches;
  }

  /** Gets the current sentence splitting mode. */
  public SentenceSplittingMode getSentenceSplittingMode() {
    return sentenceSplittingMode;
  }

  /** Gets the current preserve formatting setting. */
  public boolean isPreserveFormatting() {
    return preserveFormatting;
  }

  /** Gets the current context. */
  public String getContext() {
    return context;
  }

  /** Gets the current model type. */
  public String getModelType() {
    return modelType;
  }

  /** Gets the current tag handling setting. */
  public String getTagHandling() {
    return tagHandling;
  }

  /** Gets the current tag handling version. */
  public String getTagHandlingVersion() {
    return tagHandlingVersion;
  }

  /** Gets the current outline detection setting. */
  public boolean isOutlineDetection() {
    return outlineDetection;
  }

  /** Gets the current ignore tags list. */
  public Iterable<String> getIgnoreTags() {
    return ignoreTags;
  }

  /** Gets the current non-splitting tags list. */
  public Iterable<String> getNonSplittingTags() {
    return nonSplittingTags;
  }

  /** Gets the current splitting tags list. */
  public Iterable<String> getSplittingTags() {
    return splittingTags;
  }

  /**
   * Gets the current custom instructions list.
   *
   * @deprecated Use {@link #setCustomizations(TranslationCustomizations)} instead.
   */
  @Deprecated
  public Iterable<String> getCustomInstructions() {
    return customInstructions;
  }

  /** {@inheritDoc} */
  @Override
  public TextTranslationOptions setExtraBodyParameters(Map<String, ?> extraBodyParameters) {
    super.setExtraBodyParameters(extraBodyParameters);
    return this;
  }
}
