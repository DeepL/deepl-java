// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

import com.google.gson.annotations.SerializedName;
import java.util.Date;
import org.jetbrains.annotations.Nullable;

/**
 * Information about an example document. Only fully imported documents exist; their content cannot
 * be retrieved.
 */
public class ExampleDocumentInfo {
  @SerializedName(value = "example_document_id")
  private final String exampleDocumentId;

  @SerializedName(value = "name")
  private final String name;

  @SerializedName(value = "source_language")
  private final String sourceLanguage;

  @SerializedName(value = "creation_time")
  private final @Nullable Date creationTime;

  /**
   * Initializes a new {@link ExampleDocumentInfo} containing information about an example document.
   *
   * @param exampleDocumentId Unique ID assigned to the example document.
   * @param name User-defined name assigned to the example document.
   * @param sourceLanguage Language code of the example document, detected during import.
   * @param creationTime Timestamp when the example document was created.
   */
  public ExampleDocumentInfo(
      String exampleDocumentId, String name, String sourceLanguage, @Nullable Date creationTime) {
    this.exampleDocumentId = exampleDocumentId;
    this.name = name;
    this.sourceLanguage = sourceLanguage;
    this.creationTime = creationTime;
  }

  /** @return Unique ID assigned to the example document. */
  public String getExampleDocumentId() {
    return exampleDocumentId;
  }

  /** @return User-defined name assigned to the example document. */
  public String getName() {
    return name;
  }

  /**
   * @return Language code of the example document, detected during import. The document applies to
   *     translations into this language.
   */
  public String getSourceLanguage() {
    return sourceLanguage;
  }

  /**
   * @return Timestamp when the example document was created, or <code>null</code> if not provided
   *     by the API.
   */
  public @Nullable Date getCreationTime() {
    return creationTime;
  }

  @Override
  public String toString() {
    return "ExampleDocumentInfo{"
        + "exampleDocumentId='"
        + exampleDocumentId
        + '\''
        + ", name='"
        + name
        + '\''
        + ", sourceLanguage='"
        + sourceLanguage
        + '\''
        + '}';
  }
}
