// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

import com.google.gson.annotations.*;
import java.util.*;
import org.jetbrains.annotations.*;

/**
 * Language pair usage analytics report for a date range, see {@link
 * DeepLAdminClient#getLanguagePairUsageAnalytics}.
 */
public class LanguagePairUsageReport {
  @SerializedName(value = "group_by")
  private final @Nullable List<String> groupBy;

  @SerializedName(value = "aggregate_by")
  private final @Nullable String aggregateBy;

  @SerializedName(value = "start_date")
  private final @Nullable Date startDate;

  @SerializedName(value = "end_date")
  private final @Nullable Date endDate;

  @SerializedName(value = "next_page")
  private final @Nullable Integer nextPage;

  @SerializedName(value = "language_pair_usages")
  private final @Nullable List<LanguagePairUsage> languagePairUsages;

  /**
   * Initializes a new {@link LanguagePairUsageReport}.
   *
   * @param groupBy Dimensions the usage is grouped by.
   * @param aggregateBy Aggregation used for the report.
   * @param startDate Start day of the report period, as midnight UTC.
   * @param endDate End day of the report period, as midnight UTC.
   * @param nextPage Page number of the next page, or <code>null</code> if this is the last page.
   * @param languagePairUsages Usage entries per language pair.
   */
  public LanguagePairUsageReport(
      List<String> groupBy,
      @Nullable String aggregateBy,
      @Nullable Date startDate,
      @Nullable Date endDate,
      @Nullable Integer nextPage,
      List<LanguagePairUsage> languagePairUsages) {
    this.groupBy = groupBy;
    this.aggregateBy = aggregateBy;
    this.startDate = startDate;
    this.endDate = endDate;
    this.nextPage = nextPage;
    this.languagePairUsages = languagePairUsages;
  }

  /**
   * @return Dimensions the usage is grouped by as the API returns them, for example ["key"], or an
   *     empty list if the usage is not grouped.
   */
  public List<String> getGroupBy() {
    return groupBy != null ? groupBy : Collections.emptyList();
  }

  /**
   * @return Aggregation used for the report as the API returns it, for example "period", or <code>
   *     null</code>.
   */
  public @Nullable String getAggregateBy() {
    return aggregateBy;
  }

  /** @return Start day of the report period, as midnight UTC of that day. */
  public @Nullable Date getStartDate() {
    return startDate;
  }

  /** @return End day of the report period, as midnight UTC of that day. */
  public @Nullable Date getEndDate() {
    return endDate;
  }

  /** @return Page number of the next page, or <code>null</code> if this is the last page. */
  public @Nullable Integer getNextPage() {
    return nextPage;
  }

  /**
   * @return Usage entries per language pair (and per API key and day, depending on the request).
   *     Empty if the account has no language pair-level data.
   */
  public List<LanguagePairUsage> getLanguagePairUsages() {
    return languagePairUsages != null ? languagePairUsages : Collections.emptyList();
  }
}
