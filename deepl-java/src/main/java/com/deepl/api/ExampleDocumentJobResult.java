// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

import com.google.gson.annotations.SerializedName;
import org.jetbrains.annotations.Nullable;

/** The outcome of an example document import job. */
public class ExampleDocumentJobResult {
  private final @Nullable Status status;
  private final @Nullable String statusString;
  private final @Nullable String requiredAction;
  private final @Nullable String errorMessage;
  private final @Nullable String exampleDocumentId;
  private final @Nullable Long skippedChunkCount;

  /** Status of an example document import job. */
  public enum Status {
    /** The job is waiting for the caller to upload the file. */
    @SerializedName("awaiting_input")
    AwaitingInput,
    /** The job is being processed. */
    @SerializedName("processing")
    Processing,
    /** The job completed successfully. */
    @SerializedName("completed")
    Completed,
    /** An error occurred while processing the job. */
    @SerializedName("failed")
    Failed,
    /** The upload URL expired before a file was uploaded. */
    @SerializedName("expired")
    Expired,
  }

  /**
   * Initializes a new {@link ExampleDocumentJobResult} describing the outcome of a job.
   *
   * @param status Status of the job.
   * @param requiredAction Action the caller must take, set while the job is waiting on the caller.
   * @param errorMessage Error description, set when the job failed.
   * @param exampleDocumentId ID of the example document created by a completed import.
   * @param skippedChunkCount Number of passages of the document that were not stored.
   */
  public ExampleDocumentJobResult(
      @Nullable Status status,
      @Nullable String requiredAction,
      @Nullable String errorMessage,
      @Nullable String exampleDocumentId,
      @Nullable Long skippedChunkCount) {
    this(
        status,
        statusString(status),
        requiredAction,
        errorMessage,
        exampleDocumentId,
        skippedChunkCount);
  }

  /**
   * Initializes a new {@link ExampleDocumentJobResult} describing the outcome of a job, keeping the
   * status as the API sent it.
   *
   * @param status Status of the job, or <code>null</code> if the API sent a status not in {@link
   *     Status}.
   * @param statusString Status of the job as the API sent it.
   * @param requiredAction Action the caller must take, set while the job is waiting on the caller.
   * @param errorMessage Error description, set when the job failed.
   * @param exampleDocumentId ID of the example document created by a completed import.
   * @param skippedChunkCount Number of passages of the document that were not stored.
   */
  public ExampleDocumentJobResult(
      @Nullable Status status,
      @Nullable String statusString,
      @Nullable String requiredAction,
      @Nullable String errorMessage,
      @Nullable String exampleDocumentId,
      @Nullable Long skippedChunkCount) {
    this.status = status;
    this.statusString = statusString;
    this.requiredAction = requiredAction;
    this.errorMessage = errorMessage;
    this.exampleDocumentId = exampleDocumentId;
    this.skippedChunkCount = skippedChunkCount;
  }

  /**
   * @return Status of the job, or <code>null</code> if not provided by the API or not in {@link
   *     Status}; {@link #getStatusString()} returns it as sent.
   */
  public @Nullable Status getStatus() {
    return status;
  }

  /**
   * @return Status of the job as the API sent it, for example <code>"processing"</code>, including
   *     values not in {@link Status}; <code>null</code> if the response had no status.
   */
  public @Nullable String getStatusString() {
    return statusString;
  }

  private static @Nullable String statusString(@Nullable Status status) {
    if (status == null) {
      return null;
    }
    try {
      return Status.class.getField(status.name()).getAnnotation(SerializedName.class).value();
    } catch (NoSuchFieldException exception) {
      return null;
    }
  }

  /**
   * @return <code>true</code> if the job completed successfully, otherwise <code>false</code>. Use
   *     {@link #ok()} to check whether the job failed or expired.
   */
  public boolean done() {
    return status == Status.Completed;
  }

  /** @return <code>false</code> if the job failed or expired, otherwise <code>true</code>. */
  public boolean ok() {
    return status != Status.Failed && status != Status.Expired;
  }

  /**
   * @return Action the caller must take, or <code>null</code> if the job is not waiting on the
   *     caller.
   */
  public @Nullable String getRequiredAction() {
    return requiredAction;
  }

  /** @return Error description if the job failed, otherwise <code>null</code>. */
  public @Nullable String getErrorMessage() {
    return errorMessage;
  }

  /**
   * @return ID of the example document created by a completed import, otherwise <code>null</code>.
   */
  public @Nullable String getExampleDocumentId() {
    return exampleDocumentId;
  }

  /**
   * @return Number of passages of the document that were not stored, or <code>null</code> if not
   *     provided by the API. A non-zero value does not mean the import failed.
   */
  public @Nullable Long getSkippedChunkCount() {
    return skippedChunkCount;
  }
}
