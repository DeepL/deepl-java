// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

import java.util.Date;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/** Status of an example document import job. */
public class ExampleDocumentJob {
  private final String jobId;
  private final String product;
  private final String operation;
  private final List<ExampleDocumentJobResult> results;
  private final Date creationTime;
  private final Date updatedTime;
  private final @Nullable String displayName;
  private final @Nullable String sourceContentType;
  private final @Nullable Long sourceContentLength;

  /**
   * Initializes a new {@link ExampleDocumentJob} describing an import job.
   *
   * @param jobId Unique ID assigned to the job.
   * @param product Product the job belongs to, always "example_document".
   * @param operation Operation the job performs, always "import".
   * @param results Results of the job; the API returns exactly one.
   * @param creationTime Timestamp when the job was created.
   * @param updatedTime Timestamp when the job was last updated.
   * @param displayName Display name the import assigns to the new example document.
   * @param sourceContentType MIME type declared for the file of the import.
   * @param sourceContentLength Size in bytes declared for the file of the import.
   */
  public ExampleDocumentJob(
      String jobId,
      String product,
      String operation,
      List<ExampleDocumentJobResult> results,
      Date creationTime,
      Date updatedTime,
      @Nullable String displayName,
      @Nullable String sourceContentType,
      @Nullable Long sourceContentLength) {
    this.jobId = jobId;
    this.product = product;
    this.operation = operation;
    this.results = results;
    this.creationTime = creationTime;
    this.updatedTime = updatedTime;
    this.displayName = displayName;
    this.sourceContentType = sourceContentType;
    this.sourceContentLength = sourceContentLength;
  }

  /** @return Unique ID assigned to the job. */
  public String getJobId() {
    return jobId;
  }

  /** @return Product the job belongs to, always "example_document". */
  public String getProduct() {
    return product;
  }

  /** @return Operation the job performs, always "import". */
  public String getOperation() {
    return operation;
  }

  /** @return Results of the job; the API returns exactly one. */
  public List<ExampleDocumentJobResult> getResults() {
    return results;
  }

  /** @return The single result of the job, or <code>null</code> if the API returned none. */
  public @Nullable ExampleDocumentJobResult getResult() {
    return getResults().isEmpty() ? null : getResults().get(0);
  }

  /**
   * @return Status of the result of the job, or <code>null</code> if there is no result or its
   *     status is not in {@link ExampleDocumentJobResult.Status}; {@link #getStatusString()}
   *     returns it as sent.
   */
  public @Nullable ExampleDocumentJobResult.Status getStatus() {
    ExampleDocumentJobResult result = getResult();
    return result == null ? null : result.getStatus();
  }

  /**
   * @return Status of the result of the job as the API sent it, including values not in {@link
   *     ExampleDocumentJobResult.Status}; <code>null</code> if there is no result or no status.
   */
  public @Nullable String getStatusString() {
    ExampleDocumentJobResult result = getResult();
    return result == null ? null : result.getStatusString();
  }

  /**
   * @return ID of the example document created by the completed import, or <code>null</code> if the
   *     import has not completed.
   */
  public @Nullable String getExampleDocumentId() {
    ExampleDocumentJobResult result = getResult();
    return result == null ? null : result.getExampleDocumentId();
  }

  /**
   * @return <code>true</code> if the job completed successfully, otherwise <code>false</code>. Use
   *     {@link #ok()} to check whether the job failed or expired.
   */
  public boolean done() {
    ExampleDocumentJobResult result = getResult();
    return result != null && result.done();
  }

  /** @return <code>false</code> if the job failed or expired, otherwise <code>true</code>. */
  public boolean ok() {
    ExampleDocumentJobResult result = getResult();
    return result == null || result.ok();
  }

  /** @return Timestamp when the job was created. */
  public Date getCreationTime() {
    return creationTime;
  }

  /** @return Timestamp when the job was last updated. */
  public Date getUpdatedTime() {
    return updatedTime;
  }

  /**
   * @return Display name the import assigns to the new example document, or <code>null</code> if
   *     not provided by the API.
   */
  public @Nullable String getDisplayName() {
    return displayName;
  }

  /**
   * @return MIME type declared for the file of the import, or <code>null</code> if not provided by
   *     the API.
   */
  public @Nullable String getSourceContentType() {
    return sourceContentType;
  }

  /**
   * @return Size in bytes declared for the file of the import, or <code>null</code> if not provided
   *     by the API.
   */
  public @Nullable Long getSourceContentLength() {
    return sourceContentLength;
  }
}
