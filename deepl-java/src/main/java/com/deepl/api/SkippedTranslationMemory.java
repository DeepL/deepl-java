// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

import org.jetbrains.annotations.Nullable;

/** A translation memory of the request that was not used for a text. */
public class SkippedTranslationMemory {
  private final @Nullable String translationMemoryId;
  private final @Nullable String reason;

  /** Constructs a new instance. */
  public SkippedTranslationMemory(@Nullable String translationMemoryId, @Nullable String reason) {
    this.translationMemoryId = translationMemoryId;
    this.reason = reason;
  }

  /** The ID of the skipped translation memory, or <code>null</code> if the response omits it. */
  public @Nullable String getTranslationMemoryId() {
    return translationMemoryId;
  }

  /**
   * Why the translation memory was skipped, for example <code>"not_found"</code> or <code>
   * "language_pair_not_supported"</code>, or <code>null</code> if the response omits it.
   */
  public @Nullable String getReason() {
    return reason;
  }
}
