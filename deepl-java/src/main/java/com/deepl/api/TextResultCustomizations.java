// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * The customizations applied to one translated text, returned when the request set {@link
 * TextTranslationOptions#setCustomizations}. Every field is <code>null</code> if the response omits
 * it.
 */
public class TextResultCustomizations {
  private final @Nullable List<String> glossaryIds;
  private final @Nullable List<SkippedTranslationMemory> skippedTranslationMemories;
  private final @Nullable Boolean translationMemorySearchCapped;

  /** Constructs a new instance. */
  public TextResultCustomizations(
      @Nullable List<String> glossaryIds,
      @Nullable List<SkippedTranslationMemory> skippedTranslationMemories,
      @Nullable Boolean translationMemorySearchCapped) {
    this.glossaryIds = glossaryIds;
    this.skippedTranslationMemories = skippedTranslationMemories;
    this.translationMemorySearchCapped = translationMemorySearchCapped;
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
}
