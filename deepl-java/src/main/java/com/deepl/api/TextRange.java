// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

/**
 * A half-open range <code>[start, end)</code> of the translated text.
 *
 * <p>The offsets count Unicode code points, not Java <code>String</code> (UTF-16) indices; they are
 * passed through unchanged from the API. To slice a <code>String</code>, convert them with {@link
 * String#offsetByCodePoints(int, int)}, for example <code>
 * text.substring(text.offsetByCodePoints(0, range.getStart()), text.offsetByCodePoints(0,
 * range.getEnd()))</code>.
 */
public class TextRange {
  private final int start;
  private final int end;

  /** Constructs a new instance. */
  public TextRange(int start, int end) {
    this.start = start;
    this.end = end;
  }

  /** The Unicode code point offset of the first code point of the range in the translated text. */
  public int getStart() {
    return start;
  }

  /**
   * The Unicode code point offset just after the last code point of the range in the translated
   * text.
   */
  public int getEnd() {
    return end;
  }
}
