// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

import com.google.gson.annotations.*;
import java.util.*;
import org.jetbrains.annotations.*;

/** Usage of a single language pair, see {@link LanguagePairUsageReport}. */
public class LanguagePairUsage {
  @SerializedName(value = "source_language")
  private final String sourceLanguage;

  @SerializedName(value = "target_language")
  private final String targetLanguage;

  @SerializedName(value = "api_key")
  private final @Nullable String apiKey;

  @SerializedName(value = "api_key_label")
  private final @Nullable String apiKeyLabel;

  @SerializedName(value = "usage_date")
  private final @Nullable Date usageDate;

  @SerializedName(value = "usage")
  private final AdminUsageBreakdown usage;

  /**
   * Initializes a new {@link LanguagePairUsage}.
   *
   * @param sourceLanguage Source language of the language pair.
   * @param targetLanguage Target language of the language pair.
   * @param apiKey Masked API key, present when grouped by key.
   * @param apiKeyLabel Label of the API key, present when grouped by key.
   * @param usageDate Day of the usage as midnight UTC, present when aggregated by day.
   * @param usage Usage of the language pair.
   */
  public LanguagePairUsage(
      String sourceLanguage,
      String targetLanguage,
      @Nullable String apiKey,
      @Nullable String apiKeyLabel,
      @Nullable Date usageDate,
      AdminUsageBreakdown usage) {
    this.sourceLanguage = sourceLanguage;
    this.targetLanguage = targetLanguage;
    this.apiKey = apiKey;
    this.apiKeyLabel = apiKeyLabel;
    this.usageDate = usageDate;
    this.usage = usage;
  }

  /** @return Source language of the language pair, for example "en". */
  public String getSourceLanguage() {
    return sourceLanguage;
  }

  /** @return Target language of the language pair, for example "ja". */
  public String getTargetLanguage() {
    return targetLanguage;
  }

  /**
   * @return Masked API key, or <code>null</code> if the report is not grouped by key. The API
   *     returns "-" for keys that are no longer on the account.
   */
  public @Nullable String getApiKey() {
    return apiKey;
  }

  /**
   * @return Label of the API key, or <code>null</code> if the report is not grouped by key. The API
   *     returns "unknown" for keys that are no longer on the account.
   */
  public @Nullable String getApiKeyLabel() {
    return apiKeyLabel;
  }

  /**
   * @return Day of the usage as midnight UTC of that day, or <code>null</code> if the report is not
   *     aggregated by day.
   */
  public @Nullable Date getUsageDate() {
    return usageDate;
  }

  /** @return Usage of the language pair. */
  public AdminUsageBreakdown getUsage() {
    return usage;
  }
}
