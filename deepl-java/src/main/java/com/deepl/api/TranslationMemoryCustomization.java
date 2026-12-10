// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

import java.util.Objects;
import org.jetbrains.annotations.Nullable;

/** A translation memory entry of {@link TranslationCustomizations#setTranslationMemories}. */
public class TranslationMemoryCustomization {
  private final String translationMemoryId;
  private @Nullable Integer threshold;

  /**
   * Uses the translation memory with the given ID.
   *
   * @throws IllegalArgumentException If the ID is empty.
   * @throws NullPointerException If the ID is <code>null</code>.
   */
  public TranslationMemoryCustomization(String translationMemoryId) {
    this.translationMemoryId =
        ResourceIds.optional(
            "translationMemoryId",
            Objects.requireNonNull(translationMemoryId, "translationMemoryId"));
  }

  /**
   * Uses the given translation memory.
   *
   * @throws IllegalArgumentException If the translation memory has no ID.
   * @throws NullPointerException If the translation memory is <code>null</code>.
   */
  public TranslationMemoryCustomization(TranslationMemoryInfo translationMemory) {
    Objects.requireNonNull(translationMemory, "translationMemory");
    this.translationMemoryId =
        ResourceIds.ofObject("translationMemory", translationMemory.getTranslationMemoryId());
  }

  /**
   * Sets the minimum match score for translation memory matches. By default, this value is <code>
   * null</code>, it is not sent and the API default is used. One threshold applies to all
   * translation memories of a request: set it on the first entry, or the same value on every entry.
   */
  public TranslationMemoryCustomization setThreshold(@Nullable Integer threshold) {
    this.threshold = threshold;
    return this;
  }

  /** Gets the translation memory ID. */
  public String getTranslationMemoryId() {
    return translationMemoryId;
  }

  /** Gets the threshold, or <code>null</code> if it is not set. */
  public @Nullable Integer getThreshold() {
    return threshold;
  }
}
