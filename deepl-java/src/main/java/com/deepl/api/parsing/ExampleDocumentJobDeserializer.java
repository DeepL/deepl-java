// Copyright 2026 DeepL SE (https://www.deepl.com)
// Use of this source code is governed by an MIT
// license that can be found in the LICENSE file.
package com.deepl.api.parsing;

import com.deepl.api.*;
import com.google.gson.*;
import java.lang.reflect.*;
import java.util.*;

/**
 * Deserializer for {@link ExampleDocumentJob} objects, flattening the nested <code>parameters
 * </code>, <code>source_file</code>, <code>status_metadata</code> and <code>error</code> objects of
 * the API response onto the job and its results.
 *
 * <p>This class is internal; you should not use this class directly.
 */
class ExampleDocumentJobDeserializer implements JsonDeserializer<ExampleDocumentJob> {
  @Override
  public ExampleDocumentJob deserialize(
      JsonElement json, Type typeOfT, JsonDeserializationContext context)
      throws JsonParseException {
    JsonObject jsonObject = json.getAsJsonObject();
    JsonObject parameters = getAsObjectOrNull(jsonObject, "parameters");
    JsonObject sourceFile = getAsObjectOrNull(jsonObject, "source_file");

    List<ExampleDocumentJobResult> results = new ArrayList<>();
    if (jsonObject.has("results") && jsonObject.get("results").isJsonArray()) {
      for (JsonElement result : jsonObject.get("results").getAsJsonArray()) {
        results.add(deserializeResult(result.getAsJsonObject(), context));
      }
    }

    return new ExampleDocumentJob(
        Parser.getAsStringOrNull(jsonObject, "job_id"),
        Parser.getAsStringOrNull(jsonObject, "product"),
        Parser.getAsStringOrNull(jsonObject, "operation"),
        results,
        deserializeDate(jsonObject, "creation_time", context),
        deserializeDate(jsonObject, "updated_time", context),
        parameters == null ? null : Parser.getAsStringOrNull(parameters, "display_name"),
        sourceFile == null ? null : Parser.getAsStringOrNull(sourceFile, "content_type"),
        sourceFile == null ? null : Parser.getAsLongOrNull(sourceFile, "content_length"));
  }

  private static ExampleDocumentJobResult deserializeResult(
      JsonObject jsonObject, JsonDeserializationContext context) {
    JsonObject statusMetadata = getAsObjectOrNull(jsonObject, "status_metadata");
    JsonObject error = getAsObjectOrNull(jsonObject, "error");

    return new ExampleDocumentJobResult(
        context.deserialize(jsonObject.get("status"), ExampleDocumentJobResult.Status.class),
        Parser.getAsStringOrNull(jsonObject, "status"),
        statusMetadata == null ? null : Parser.getAsStringOrNull(statusMetadata, "required_action"),
        error == null ? null : Parser.getAsStringOrNull(error, "message"),
        Parser.getAsStringOrNull(jsonObject, "example_document_id"),
        Parser.getAsLongOrNull(jsonObject, "skipped_chunk_count"));
  }

  private static Date deserializeDate(
      JsonObject jsonObject, String parameterName, JsonDeserializationContext context) {
    if (!jsonObject.has(parameterName) || jsonObject.get(parameterName).isJsonNull()) {
      return null;
    }
    return context.deserialize(jsonObject.get(parameterName), Date.class);
  }

  private static JsonObject getAsObjectOrNull(JsonObject jsonObject, String parameterName) {
    if (!jsonObject.has(parameterName) || !jsonObject.get(parameterName).isJsonObject()) {
      return null;
    }
    return jsonObject.get(parameterName).getAsJsonObject();
  }
}
