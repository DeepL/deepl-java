// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * The customizations of a text translation, set with {@link
 * TextTranslationOptions#setCustomizations}: glossaries, a style rule, custom instructions,
 * translation memories and example documents. Only the fields that are set are sent; an empty
 * instance is sent as an empty object. Field limits are checked by the API, not by this library.
 *
 * <p>All properties have setters in fluent-style: <code>
 *      new TranslationCustomizations().setGlossaryIds("f63c02c5-f056-..")
 *          .setOnNoMatch(OnNoMatch.SKIP);
 * </code>
 */
public class TranslationCustomizations {
  private @Nullable List<String> glossaryIds;
  private @Nullable String styleRuleId;
  private @Nullable List<String> customInstructions;
  private @Nullable List<TranslationMemoryCustomization> translationMemories;
  private @Nullable List<String> exampleDocumentIds;
  private @Nullable String onNoMatch;

  /**
   * Sets the IDs of the glossaries to use, applied in the order given (first match wins). By
   * default, this value is <code>null</code> and no glossaries are used.
   *
   * @throws IllegalArgumentException If an entry is empty.
   * @throws NullPointerException If an entry is <code>null</code>.
   */
  public TranslationCustomizations setGlossaryIds(@Nullable List<String> glossaryIds) {
    this.glossaryIds = ResourceIds.list(glossaryIds);
    return this;
  }

  /**
   * Sets the IDs of the glossaries to use, applied in the order given (first match wins). By
   * default, this value is <code>null</code> and no glossaries are used.
   *
   * @throws IllegalArgumentException If an entry is empty.
   * @throws NullPointerException If an entry is <code>null</code>.
   */
  public TranslationCustomizations setGlossaryIds(String... glossaryIds) {
    this.glossaryIds = ResourceIds.list(glossaryIds == null ? null : Arrays.asList(glossaryIds));
    return this;
  }

  /**
   * Sets the glossaries to use, applied in the order given (first match wins). To pass a list, pass
   * the glossary IDs to {@link #setGlossaryIds(List)}.
   *
   * @throws IllegalArgumentException If a glossary has no ID.
   * @throws NullPointerException If an entry or the array of further entries is <code>null</code>.
   */
  public TranslationCustomizations setGlossaryIds(IGlossary first, IGlossary... more) {
    this.glossaryIds = ResourceIds.ofGlossaries(first, more);
    return this;
  }

  /**
   * Sets the ID of the style rule to use. By default, this value is <code>null</code> and no style
   * rule is used.
   */
  public TranslationCustomizations setStyleRule(@Nullable String styleRuleId) {
    this.styleRuleId = styleRuleId;
    return this;
  }

  /**
   * Sets the style rule to use. By default, this value is <code>null</code> and no style rule is
   * used. <code>null</code> leaves the option unset.
   */
  public TranslationCustomizations setStyleRule(@Nullable StyleRuleInfo styleRule) {
    return setStyleRule(styleRule == null ? null : styleRule.getStyleId());
  }

  /**
   * Sets custom instructions to influence translations. By default, this value is <code>null</code>
   * and no custom instructions are used. A <code>null</code> entry throws a {@link
   * NullPointerException} when the request is built, before it is sent.
   */
  public TranslationCustomizations setCustomInstructions(
      @Nullable List<String> customInstructions) {
    this.customInstructions =
        customInstructions == null ? null : new ArrayList<>(customInstructions);
    return this;
  }

  /**
   * Sets the translation memories to use; the API applies the best match across all of them. By
   * default, this value is <code>null</code> and no translation memory is used. A <code>null
   * </code> entry throws a {@link NullPointerException} when the request is built, before it is
   * sent.
   */
  public TranslationCustomizations setTranslationMemories(
      @Nullable List<TranslationMemoryCustomization> translationMemories) {
    this.translationMemories =
        translationMemories == null ? null : new ArrayList<>(translationMemories);
    return this;
  }

  /**
   * Sets the IDs of the example documents to use. By default, this value is <code>null</code> and
   * no example documents are used. A <code>null</code> entry throws a {@link NullPointerException}
   * when the request is built, before it is sent. To pass {@link ExampleDocumentInfo} objects, use
   * {@link #setExampleDocumentIds(ExampleDocumentInfo, ExampleDocumentInfo...)}.
   */
  public TranslationCustomizations setExampleDocumentIds(
      @Nullable List<String> exampleDocumentIds) {
    this.exampleDocumentIds =
        exampleDocumentIds == null ? null : new ArrayList<>(exampleDocumentIds);
    return this;
  }

  /**
   * Sets the example documents to use. To pass a list, pass the example document IDs to {@link
   * #setExampleDocumentIds(List)}.
   *
   * @throws IllegalArgumentException If an example document has no ID.
   * @throws NullPointerException If an entry or the array of further entries is <code>null</code>.
   */
  public TranslationCustomizations setExampleDocumentIds(
      ExampleDocumentInfo first, ExampleDocumentInfo... more) {
    this.exampleDocumentIds = ResourceIds.ofExampleDocuments(first, more);
    return this;
  }

  /**
   * Sets what happens to a text when a glossary in {@link #setGlossaryIds} has no dictionary for
   * its language pair. By default, this value is <code>null</code>, it is not sent and the API
   * default {@link OnNoMatch#FAIL} applies.
   *
   * @see OnNoMatch
   */
  public TranslationCustomizations setOnNoMatch(@Nullable OnNoMatch onNoMatch) {
    this.onNoMatch = onNoMatch != null ? onNoMatch.getValue() : null;
    return this;
  }

  /**
   * Sets {@link #setOnNoMatch(OnNoMatch)} as a string, which is sent to the API as given, for
   * example <code>"skip"</code>. Use this for values not yet in {@link OnNoMatch}.
   */
  public TranslationCustomizations setOnNoMatch(@Nullable String onNoMatch) {
    this.onNoMatch = onNoMatch;
    return this;
  }

  /** Gets the current list of glossary IDs. */
  public @Nullable List<String> getGlossaryIds() {
    return glossaryIds;
  }

  /** Gets the current style rule ID. */
  public @Nullable String getStyleRule() {
    return styleRuleId;
  }

  /** Gets the current custom instructions. */
  public @Nullable List<String> getCustomInstructions() {
    return customInstructions;
  }

  /** Gets the current translation memories. */
  public @Nullable List<TranslationMemoryCustomization> getTranslationMemories() {
    return translationMemories;
  }

  /** Gets the current list of example document IDs. */
  public @Nullable List<String> getExampleDocumentIds() {
    return exampleDocumentIds;
  }

  /** Gets the current on-no-match value, as sent to the API. */
  public @Nullable String getOnNoMatch() {
    return onNoMatch;
  }
}
