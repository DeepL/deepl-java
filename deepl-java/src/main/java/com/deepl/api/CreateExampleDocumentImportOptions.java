// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Options for {@link DeepLClient#createExampleDocumentImport(String, long,
 * CreateExampleDocumentImportOptions)}.
 */
public class CreateExampleDocumentImportOptions extends BaseRequestOptions {
  private @Nullable String contentType;
  private @Nullable String displayName;

  /**
   * Sets the MIME type of the file to import. By default, this value is <code>null</code> and it is
   * not sent; the extension of the file name decides how the file is read.
   */
  public CreateExampleDocumentImportOptions setContentType(@Nullable String contentType) {
    this.contentType = contentType;
    return this;
  }

  /** Gets the current content type. */
  public @Nullable String getContentType() {
    return contentType;
  }

  /**
   * Sets the name of the resulting example document. By default, this value is <code>null</code>
   * and the API names the example document after the file.
   */
  public CreateExampleDocumentImportOptions setDisplayName(@Nullable String displayName) {
    this.displayName = displayName;
    return this;
  }

  /** Gets the current display name. */
  public @Nullable String getDisplayName() {
    return displayName;
  }

  /** {@inheritDoc} */
  @Override
  public CreateExampleDocumentImportOptions setExtraBodyParameters(
      Map<String, ?> extraBodyParameters) {
    super.setExtraBodyParameters(extraBodyParameters);
    return this;
  }
}
