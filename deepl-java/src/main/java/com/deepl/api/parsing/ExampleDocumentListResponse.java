// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api.parsing;

import com.deepl.api.ExampleDocumentInfo;
import java.util.List;

/**
 * Class representing v3 example_documents list response by the DeepL API.
 *
 * <p>This class is internal; you should not use this class directly.
 */
class ExampleDocumentListResponse {
  private List<ExampleDocumentInfo> example_documents;

  public List<ExampleDocumentInfo> getExampleDocuments() {
    return example_documents;
  }
}
