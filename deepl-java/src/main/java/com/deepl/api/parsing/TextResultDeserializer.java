// Copyright 2022 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api.parsing;

import com.deepl.api.SkippedTranslationMemory;
import com.deepl.api.TextRange;
import com.deepl.api.TextResult;
import com.deepl.api.TextResultCustomizations;
import com.deepl.api.TranslationMemoryMatch;
import com.google.gson.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for deserializing text translation results returned by the DeepL API.
 *
 * <p>This class is internal; you should not use this class directly.
 */
class TextResultDeserializer implements JsonDeserializer<TextResult> {
  public TextResult deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
      throws JsonParseException {
    JsonObject jsonObject = json.getAsJsonObject();
    Long billedCharacters = Parser.getAsLongOrNull(jsonObject, "billed_characters");
    return new TextResult(
        jsonObject.get("text").getAsString(),
        jsonObject.get("detected_source_language").getAsString(),
        billedCharacters != null ? billedCharacters : 0L,
        Parser.getAsStringOrNull(jsonObject, "model_type_used"),
        stringOrNull(jsonObject.get("tag_handling_version")),
        customizationsOrNull(present(jsonObject, "customizations")));
  }

  private static TextResultCustomizations customizationsOrNull(JsonElement element) {
    if (element == null) {
      return null;
    }
    JsonObject object = element.getAsJsonObject();
    List<String> glossaryIds = null;
    JsonElement glossaryIdsElement = present(object, "glossary_ids");
    if (glossaryIdsElement != null) {
      glossaryIds = new ArrayList<>();
      for (JsonElement id : glossaryIdsElement.getAsJsonArray()) {
        glossaryIds.add(id.isJsonNull() ? null : id.getAsString());
      }
    }
    List<SkippedTranslationMemory> skipped = null;
    JsonElement skippedElement = present(object, "skipped_translation_memories");
    if (skippedElement != null) {
      skipped = new ArrayList<>();
      for (JsonElement entry : skippedElement.getAsJsonArray()) {
        JsonObject entryObject = entry.getAsJsonObject();
        skipped.add(
            new SkippedTranslationMemory(
                Parser.getAsStringOrNull(entryObject, "translation_memory_id"),
                Parser.getAsStringOrNull(entryObject, "reason")));
      }
    }
    JsonElement capped = present(object, "translation_memory_search_capped");
    List<TranslationMemoryMatch> matches = null;
    JsonElement matchesElement = present(object, "translation_memory_matches");
    if (matchesElement != null) {
      matches = new ArrayList<>();
      for (JsonElement entry : matchesElement.getAsJsonArray()) {
        matches.add(translationMemoryMatch(entry.getAsJsonObject()));
      }
    }
    return new TextResultCustomizations(
        glossaryIds, skipped, capped != null ? capped.getAsBoolean() : null, matches);
  }

  private static TranslationMemoryMatch translationMemoryMatch(JsonObject object) {
    JsonElement score = present(object, "match_score");
    List<TextRange> textRanges = null;
    JsonElement rangesElement = present(object, "text_ranges");
    if (rangesElement != null) {
      textRanges = new ArrayList<>();
      for (JsonElement range : rangesElement.getAsJsonArray()) {
        JsonObject rangeObject = range.getAsJsonObject();
        textRanges.add(
            new TextRange(rangeObject.get("start").getAsInt(), rangeObject.get("end").getAsInt()));
      }
    }
    return new TranslationMemoryMatch(
        Parser.getAsStringOrNull(object, "translation_memory_id"),
        Parser.getAsStringOrNull(object, "segment_id"),
        score != null ? score.getAsDouble() : null,
        textRanges);
  }

  /** The value of the given key, or null if it is missing or JSON null. */
  private static JsonElement present(JsonObject object, String key) {
    JsonElement element = object.get(key);
    return element == null || element.isJsonNull() ? null : element;
  }

  /** Parses a new response field tolerantly: anything but a JSON string or number yields null. */
  private static String stringOrNull(JsonElement element) {
    return element != null && element.isJsonPrimitive() ? element.getAsString() : null;
  }
}
