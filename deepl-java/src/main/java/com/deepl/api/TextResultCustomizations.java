// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * The customizations applied to one translated text, returned for some requests that set {@link
 * TextTranslationOptions#setCustomizations} and for requests that set {@link
 * TextTranslationOptions#setShowTranslationMemoryMatches(Boolean)} to <code>true</code>. Every
 * field is <code>null</code> if the response omits it.
 */
public class TextResultCustomizations {
  private final @Nullable List<String> glossaryIds;
  private final @Nullable List<SkippedTranslationMemory> skippedTranslationMemories;
  private final @Nullable Boolean translationMemorySearchCapped;
  private final @Nullable List<TranslationMemoryMatch> translationMemoryMatches;

  /** Constructs a new instance without translation memory matches. */
  public TextResultCustomizations(
      @Nullable List<String> glossaryIds,
      @Nullable List<SkippedTranslationMemory> skippedTranslationMemories,
      @Nullable Boolean translationMemorySearchCapped) {
    this(glossaryIds, skippedTranslationMemories, translationMemorySearchCapped, null);
  }

  /** Constructs a new instance. */
  public TextResultCustomizations(
      @Nullable List<String> glossaryIds,
      @Nullable List<SkippedTranslationMemory> skippedTranslationMemories,
      @Nullable Boolean translationMemorySearchCapped,
      @Nullable List<TranslationMemoryMatch> translationMemoryMatches) {
    this.glossaryIds = glossaryIds;
    this.skippedTranslationMemories = skippedTranslationMemories;
    this.translationMemorySearchCapped = translationMemorySearchCapped;
    this.translationMemoryMatches = translationMemoryMatches;
  }

  /**
   * The IDs of the glossaries applied to this text; empty if every glossary was skipped. Returned
   * when the request sets {@link TranslationCustomizations#setOnNoMatch(OnNoMatch)} together with
   * glossaries.
   */
  public @Nullable List<String> getGlossaryIds() {
    return glossaryIds;
  }

  /**
   * The translation memories of the request that were not used for this text. Returned for requests
   * with several translation memories.
   */
  public @Nullable List<SkippedTranslationMemory> getSkippedTranslationMemories() {
    return skippedTranslationMemories;
  }

  /**
   * Whether the translation memories were too large to search in full. Returned for requests with
   * several translation memories.
   */
  public @Nullable Boolean getTranslationMemorySearchCapped() {
    return translationMemorySearchCapped;
  }

  /**
   * The translation memory segments that were integrated into this text, and where they appear.
   * Returned when the request sets {@link
   * TextTranslationOptions#setShowTranslationMemoryMatches(Boolean)} to <code>true</code>; empty if
   * nothing from the translation memories reached the translated text.
   */
  public @Nullable List<TranslationMemoryMatch> getTranslationMemoryMatches() {
    return translationMemoryMatches;
  }
}
