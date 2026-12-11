// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

/** Options for grouping the language pair usage analytics report, see {@link DeepLAdminClient}. */
public enum LanguagePairUsageGroupBy {
  /** Group usage by API key. */
  Key("key");

  private final String value;

  LanguagePairUsageGroupBy(String value) {
    this.value = value;
  }

  public String getValue() {
    return value;
  }
}
