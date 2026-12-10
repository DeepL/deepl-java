// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

/**
 * What happens to a text when a glossary in {@link TranslationCustomizations#setGlossaryIds} has no
 * dictionary for its language pair. {@link TranslationCustomizations#setOnNoMatch(String)} also
 * accepts any string, for values added to the API later.
 */
public enum OnNoMatch {
  /** The request is rejected; this is the API default. */
  FAIL("fail"),

  /** The text is translated without that glossary. */
  SKIP("skip");

  private final String value;

  OnNoMatch(String value) {
    this.value = value;
  }

  /** The value sent to the API. */
  public String getValue() {
    return value;
  }
}
