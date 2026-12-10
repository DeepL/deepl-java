// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api;

/**
 * Thrown by {@link DeepLClient#translateText} before any request when {@link
 * TextTranslationOptions#setCustomizations} is combined with one of the options it replaces, or
 * with a style profile. The message names the conflicting option.
 */
public class CustomizationsConflictException extends IllegalArgumentException {
  /** Constructs a new instance with the given message. */
  public CustomizationsConflictException(String message) {
    super(message);
  }
}
