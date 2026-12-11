// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * A translation memory segment that was integrated into a translated text. Returned when the
 * request sets {@link TextTranslationOptions#setShowTranslationMemoryMatches(Boolean)} to <code>
 * true</code>.
 */
public class TranslationMemoryMatch {
  private final @Nullable String translationMemoryId;
  private final @Nullable String segmentId;
  private final @Nullable Double matchScore;
  private final @Nullable List<TextRange> textRanges;

  /** Constructs a new instance. */
  public TranslationMemoryMatch(
      @Nullable String translationMemoryId,
      @Nullable String segmentId,
      @Nullable Double matchScore,
      @Nullable List<TextRange> textRanges) {
    this.translationMemoryId = translationMemoryId;
    this.segmentId = segmentId;
    this.matchScore = matchScore;
    this.textRanges = textRanges;
  }

  /**
   * The ID of the translation memory the segment came from, or <code>null</code> if the response
   * omits it.
   */
  public @Nullable String getTranslationMemoryId() {
    return translationMemoryId;
  }

  /** The ID of the matched segment, or <code>null</code> if the response omits it. */
  public @Nullable String getSegmentId() {
    return segmentId;
  }

  /**
   * How closely the segment matched the source text, up to 100 (100 means identical), or <code>
   * null</code> if the response omits it.
   */
  public @Nullable Double getMatchScore() {
    return matchScore;
  }

  /**
   * Where the segment appears in the translated text, as ranges of Unicode code points (see {@link
   * TextRange}), or <code>null</code> if the response omits them; the API omits them when tag
   * handling is set.
   */
  public @Nullable List<TextRange> getTextRanges() {
    return textRanges;
  }
}
