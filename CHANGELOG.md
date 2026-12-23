# Changelog
All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [2.2.0] - 2026-12-23
### Added
- `DocumentTranslationOptions.setTranslationMemoryIds()` sends up to 5
  translation memories as `translation_memory_ids`, given as IDs or
  `TranslationMemoryInfo` objects; `setTranslationMemoryThreshold()` applies to
  them as well. `DocumentTranslationOptions.setCustomInstructions()` sends
  `custom_instructions` with the document upload.

## [2.1.0] - 2026-12-11
### Added
- `TextTranslationOptions.setShowTranslationMemoryMatches()` sends
  `show_translation_memory_matches`, and
  `TextResultCustomizations.getTranslationMemoryMatches()` returns the
  translation memory segments integrated into each translated text, as
  `TranslationMemoryMatch` objects with their `TextRange`s (offsets in Unicode
  code points).
- `DeepLAdminClient.getLanguagePairUsageAnalytics()` retrieves usage statistics
  per source and target language pair, optionally split by API key and
  aggregated by day, as a `LanguagePairUsageReport` of `LanguagePairUsage`
  entries. Grouping uses the new `LanguagePairUsageGroupBy` enum.
- Example documents: `DeepLClient.listExampleDocuments()`,
  `getExampleDocument()`, `deleteExampleDocument()`,
  `createExampleDocumentImport()`, `uploadExampleDocumentFile()`,
  `importExampleDocumentFromFilepath()`, `getExampleDocumentJob()` and
  `waitUntilExampleDocumentJobDone()`, with the new `ExampleDocumentInfo`,
  `ExampleDocumentImport`, `ExampleDocumentJob`, `ExampleDocumentJobResult`,
  `ExampleDocumentJobException`, `CreateExampleDocumentImportOptions` and
  `ImportExampleDocumentOptions`.
- `TranslationCustomizations.setExampleDocumentIds()` also accepts
  `ExampleDocumentInfo` objects and sends their IDs.
- `TextTranslationOptions.setCustomizations()` sends the `customizations`
  object of text translation: glossary IDs, a style rule, custom instructions,
  several translation memories with a threshold, example document IDs and
  `onNoMatch`, set on the new `TranslationCustomizations`
  (with `TranslationMemoryCustomization` and the `OnNoMatch` enum). Only the
  fields that are set are sent.
- `TextResult.getCustomizations()` returns the per-text `customizations` of the
  response as a `TextResultCustomizations`: the applied glossary IDs, the
  skipped translation memories (`SkippedTranslationMemory`) and whether the
  translation memory search was capped. Missing fields are `null`.
- `translateText()` throws the new `CustomizationsConflictException`, an
  `IllegalArgumentException`, before any request when customizations are set
  together with a glossary, glossary IDs, a style rule, a style profile, a
  translation memory, a translation memory threshold or custom instructions.

### Deprecated
- The `TextTranslationOptions` setters and getters of the glossary, glossary
  IDs, style rule, translation memory, translation memory threshold and custom
  instructions are deprecated; use `setCustomizations()` instead. They will be
  removed in the next major version. `DocumentTranslationOptions` is unchanged.

## [2.0.1] - 2026-12-07
### Fixed
- The package metadata and the README link to the DeepL GitHub organization,
  `github.com/DeepL`, instead of the former `github.com/DeepLcom`.

## [2.0.0] - 2026-11-24
### Changed
- **Breaking:** this release removes everything deprecated in 1.18.0 and changes the error
  handling of several functions. See [the upgrading guide](upgrading_to_v2.md)
  for the changes and how to migrate from 1.x.
- **Breaking:** `createStyleRule()` (for its custom instructions),
  `createStyleRuleCustomInstruction()` and
  `updateStyleRuleCustomInstruction()` throw `IllegalArgumentException` for an
  empty source language, before any request; it was sent to the API before.
  `null` still leaves it unset.
- **Breaking:** the Spoken Terms functions that take a language
  (`createSpokenTerms()`, `updateSpokenTerms()` and `replaceSpokenTermsList()`
  through the term lists, `getSpokenTermsEntries()`,
  `deleteSpokenTermsList()`) throw `IllegalArgumentException` for an empty
  language code and `NullPointerException` for a `null` one, before any
  request; an empty code was sent to the API before, and a `null` one threw an
  unnamed `NullPointerException`.
- **Breaking:** `createMultilingualGlossary()`,
  `createMultilingualGlossaryFromCsv()` and `updateMultilingualGlossary()`
  throw `IllegalArgumentException` for an empty dictionary language code and
  `NullPointerException` for a `null` one, before any request; an empty code
  was sent to the API before, and a `null` one threw an unnamed
  `NullPointerException`.
- **Breaking:** `importTranslationMemoryFromFilepath()` and
  `exportTranslationMemoryToFilepath()` wrap every failure in the new
  `TranslationMemoryJobException` (a `DeepLException`), whose `getJobId()`
  returns the import or export job ID once the job was created and whose
  `getJob()` returns the last fetched `TranslationMemoryJob` (for example the
  failed, expired or timed-out job), or `null` before the first status
  request. Before, API errors, a failed job and an exceeded timeout were
  thrown unwrapped and local file errors as an `IOException`. The
  underlying error is the cause; `getHttpStatusCode()` and `getShouldRetry()`
  are taken from it. A missing input file still throws
  `IllegalArgumentException`. An empty ID, or a `TranslationMemoryInfo`
  without ID, passed to `exportTranslationMemoryToFilepath()` is wrapped as
  well, without job ID; a `null` one throws `NullPointerException`, not
  wrapped. Code that catches `DeepLException` keeps working; code that catches
  a subclass such as `AuthorizationException` must inspect `getCause()`.
- **Breaking:** `createGlossary()`, `createGlossaryFromCsv()`,
  `createMultilingualGlossaryFromCsv()` and `updateMultilingualGlossaryName()`
  throw `IllegalArgumentException` for an empty name before sending a request;
  the API rejected it with a `DeepLException` before. `createGlossary()` and
  `createMultilingualGlossary()` also throw `IllegalArgumentException` for empty
  `GlossaryEntries` (in any dictionary) instead of sending them.
- **Breaking:** `DocumentTranslationOptions.setGlossary()`, `setStyleRule()`,
  `setStyleProfile()` and `setTranslationMemory()` throw
  `IllegalArgumentException` for an empty ID and for an object without ID; an
  empty ID was sent and an object without ID silently left the option unset.
  `setGlossaryIds()` of `DocumentTranslationOptions` and
  `TextTranslationOptions` throws it for an empty entry or a glossary object
  without ID, which were sent before. A `null` ID still leaves the option
  unset.
- **Breaking:** for requests that create a resource (including
  `DeepLAdminClient.createDeveloperKey()`) and the document upload,
  `getShouldRetry()` of the thrown exception is `true` only if the request was
  not sent (HTTP 429 or a failure while connecting, such as a DNS resolution
  failure, a refused connection, an unreachable host or network or a connect
  timeout; not a TLS or proxy failure) or the response body was cut off
  mid-read. After HTTP 5xx, a
  read timeout, a connection reset or a broken pipe it is now `false`, because
  the server may have created the resource. A `DocumentTranslationException`
  from a failed upload in `translateDocument()` reports the same value.
- **Breaking:** requests that create a resource are retried only when the
  request was not sent: after HTTP 429 or a failure while connecting, such as
  a DNS resolution failure, a refused connection, an unreachable host or
  network or a connect timeout; not a TLS or proxy failure. A server error (HTTP 5xx), a timeout while
  reading the response or a connection reset after sending raises the error
  without a retry, so that a lost response cannot create the resource twice.
  This applies to `createGlossary()`, `createGlossaryFromCsv()`,
  `createMultilingualGlossary()`, `createMultilingualGlossaryFromCsv()`,
  `createSpokenTerms()`, `createStyleProfile()`, `createStyleRule()`,
  `createStyleRuleCustomInstruction()`, `createTranslationMemoryImport()`
  (and so `importTranslationMemoryFromFilepath()`),
  `createTranslationMemoryExport()` and the document upload of
  `translateDocumentUpload()` and `translateDocument()`. Except for
  `createTranslationMemoryExport()`, which has no body, these requests are sent
  in streaming mode, so they do not follow HTTP redirects. Retry such
  errors yourself only after checking that the resource was not created.
- **Breaking:** a failure while connecting, before the request is written, is
  retried whatever its exception class, for every request: for example
  `Network is unreachable`, a reset during the TLS handshake, or a timeout
  while connecting a `PATCH` request or the export job creation. This includes
  `DeepLAdminClient.createDeveloperKey()`, which before raised such a failure
  at once with `getShouldRetry()` `false`. TLS failures and a proxy that
  refuses the tunnel are not retried.
- The `DeepLClient` and `DeepLAdminClient` constructors throw
  `IllegalArgumentException` if the server URL set with `setServerUrl()` is not
  an absolute `http` or `https` URL with a host, instead of failing on the first
  request with a `ConnectionException`. An empty string is rejected too; to use
  the default server, do not call `setServerUrl()` or pass `null` (for example
  when an environment variable for it is set but empty).
- **Breaking:** `new DeepLClient(authKey, null)` and
  `new DeepLAdminClient(adminKey, null)` use the default options, as the
  one-argument constructors do; they threw `NullPointerException` and
  `IllegalArgumentException`. `setProxyUrl(null)` of `DeepLClientOptions` and
  `DeepLAdminClientOptions` clears the proxy, so the JVM proxy settings apply;
  it threw `IllegalArgumentException`. A `null` key throws
  `NullPointerException` instead of `IllegalArgumentException`; an empty or
  blank key still throws `IllegalArgumentException`.
- **Breaking:** the setters of `TextTranslationOptions` and
  `DocumentTranslationOptions` that take a glossary, style rule, style profile
  or translation memory object leave the option unset for `null`, like the
  setters that take an ID; they threw `IllegalArgumentException`
  (`setGlossary()`: `NullPointerException`). A `null` entry of
  `setGlossaryIds()` in both classes, and of `setGlossaryIds()`,
  `setStyleRuleIds()` and `setTranslationMemoryIds()` of
  `CreateStyleProfileOptions` and `UpdateStyleProfileOptions`, throws
  `NullPointerException`; a `null` ID was sent and a `null` object threw
  `IllegalArgumentException`.
- **Breaking:** `translateDocument()` throws a `null` target language as
  `NullPointerException` before any request; it was wrapped in a
  `DocumentTranslationException`.
- **Breaking:** `translateDocument()` throws a `null` input stream, file name
  or output stream as `NullPointerException` before any request; it was
  wrapped in a `DocumentTranslationException`. A `null` input file of
  `translateDocument()` and `translateDocumentUpload()` throws
  `NullPointerException`; a missing one still throws
  `IllegalArgumentException`.
- **Breaking:** a `null` resource ID, name, language code or other required
  string argument of the multilingual glossary, Spoken Terms, style rule,
  style profile, translation memory and `getLanguagesForResource()` functions
  throws `NullPointerException` instead of `IllegalArgumentException`, before
  any request; an empty one still throws `IllegalArgumentException`. A `null`
  translation memory, translation memory job or import, Spoken Terms, style
  profile, style rule or custom instruction object throws
  `NullPointerException` instead of `IllegalArgumentException`; an object
  without its ID still throws `IllegalArgumentException`. `getGlossary()`,
  `getGlossaryEntries()` and `deleteGlossary()` throw `NullPointerException`
  for a `null` glossary ID instead of requesting `/v2/glossaries/null`.
- **Breaking:** `createGlossary()` and `createGlossaryFromCsv()` throw
  `NullPointerException` naming the parameter for a `null` source or target
  language or CSV content; they threw an unnamed `NullPointerException` before.
  `createSpokenTerms()` and `createStyleProfile()` throw it for a `null` name,
  and `createStyleRule()` for a `null` custom instruction or one with a `null`
  label or prompt; these were left out of the request before.
  `updateStyleRuleConfiguredRules()` throws `NullPointerException` for `null`
  configured rules instead of `IllegalArgumentException`.
- **Breaking:** `uploadTranslationMemoryFile()`,
  `importTranslationMemoryFromFilepath()`,
  `exportTranslationMemoryToFilepath()` and
  `downloadTranslationMemoryExport()` throw `NullPointerException` for `null`
  file content, input file, output file or output stream, before any request,
  instead of `IllegalArgumentException`. A `null` translation memory ID or
  file name of the import and export helpers is no longer wrapped in a
  `TranslationMemoryJobException`. A missing input file still throws
  `IllegalArgumentException`.
- **Breaking:** `DeepLAdminClient` throws `NullPointerException` instead of
  `IllegalArgumentException` for a `null` key ID, `DeveloperKey` or date;
  `renameDeveloperKey()` throws it for a `null` label (sent as JSON `null`
  before) and `setDeveloperKeyUsageLimits()` for `null` limits (the request
  was sent without limits before).
- **Breaking:** `setAppInfo()` of `DeepLClientOptions` and
  `DeepLAdminClientOptions`, and the `AppInfo` constructor, throw
  `NullPointerException` for a `null` app name or version; the `User-Agent`
  header ended in `null/null` (or `name/null`) before. Migration: pass both
  values.
- **Breaking:** `translateText()` throws `NullPointerException` before any
  request for a `null` entry of the list given to `setCustomInstructions()`,
  `setSplittingTags()`, `setNonSplittingTags()` or `setIgnoreTags()`; a `null`
  tag was sent as the tag `null`. `GetLanguagesForResourceOptions.setInclude()`
  throws `NullPointerException` for a `null` include value, and
  `setInclude((LanguageInclude[]) null)` leaves the option unset, like
  `setInclude((List<String>) null)`; both threw an unnamed
  `NullPointerException`. Migration: leave `null` out of the lists.
- **Breaking:** the `DocumentHandle` constructor throws `NullPointerException`
  for a `null` document ID or key. The document functions threw an unnamed
  `NullPointerException` for such a handle before. Migration: use the handle
  returned by `translateDocumentUpload()`.
- **Breaking:** the `SpokenTermsEntries` constructor throws
  `NullPointerException` for `null` entries; `createSpokenTerms()`,
  `updateSpokenTerms()` and `replaceSpokenTermsList()` sent such a term list as
  an empty one before. Migration: pass an empty list for an empty term list.
- **Breaking:** every `DeepLClient` and `DeepLAdminClient` method throws
  `NullPointerException` naming the parameter for a `null` required argument
  or a `null` entry of a list argument, before any request, where it threw an
  unnamed `NullPointerException` or sent the request before. Migration: do not
  pass `null` for a required argument or list entry.
- **Breaking:** `DeepLClient.isFreeAccountAuthKey(null)` throws
  `NullPointerException` with the message `authKey`, like every other `null`
  required argument; it returned `false` before. Migration: check the key for
  `null` before the call.
- **Breaking:** `updateMultilingualGlossaryName()` (all overloads) throws `InterruptedException`
  unwrapped when the thread is interrupted, like the other `DeepLClient`
  methods, instead of a `DeepLException`, and declares it. Callers must catch or
  declare `InterruptedException`.
- **Breaking:** `TextResult.getBilledCharacters()` returns `long` instead of `int`, and the
  `TextResult` constructors take a `long`. Assign the result to a `long`, or
  cast it explicitly.
- **Breaking:** `TranslationMemoryJobResult.getSkippedSegmentCount()` returns `Long` instead
  of `Integer`, and the `TranslationMemoryJobResult` constructors take a `Long`.
  Use `Long` (or `long` after a null check) for the count.
- **Breaking:** `Usage.anyLimitReached()` is replaced by `Usage.anyCharacterLimitReached()`,
  which returns `true` if the account's character limit (`getCharacter()`) or
  this API key's character limit (`getApiKeyCharacter()`) is reached. The
  speech limits are not considered; call `limitReached()` on their details.
- **Breaking:** `TranslationMemoryJob.done()` and `TranslationMemoryJobResult.done()` now
  return `true` only when the job completed successfully, like
  `DocumentStatus.done()`; they returned `true` for a failed or expired job too.
  Check `ok()` for failure. `waitUntilTranslationMemoryJobDone()` still returns
  the completed job and throws `DeepLException` on failure or expiry.
- **Breaking:** `importTranslationMemoryFromFilepath()` and
  `exportTranslationMemoryToFilepath()` no longer declare `IOException`; local
  file failures are thrown as `TranslationMemoryJobException` with the
  `IOException` as cause: an unreadable input file, an occupied output path, a
  missing output directory, an output file that cannot be created (checked
  before the export job is created), or a failed write.
- **Breaking:** `translateDocument(File, File, ...)` and `translateDocumentUpload(File, ...)`
  throw `IllegalArgumentException` for a missing input file, before any
  request, instead of `FileNotFoundException`. Catch `IllegalArgumentException`
  instead.
- **Breaking:** `translateDocument(File, File, ...)` throws `DocumentTranslationException`,
  with the `IOException` as its cause, for an occupied output path, an
  unreadable input file or an output file that cannot be created, and no longer
  declares `IOException`. Catch `DocumentTranslationException` instead.
- **Breaking:** `translateDocument()` throws `InterruptedException` unwrapped when the
  thread is interrupted, instead of a `DocumentTranslationException`, and
  declares it. Callers that do not already handle `InterruptedException`
  must catch or declare it.
- **Breaking:** text translation, rephrasing, text correction, glossary creation (v2 and
  v3), and renaming a multilingual glossary or updating its dictionaries now
  send JSON request bodies instead of form-encoded ones, as the API
  specification describes. Texts, tag lists, custom instructions and glossary
  IDs are sent as JSON arrays, booleans and numbers as JSON booleans and
  numbers. A comma-separated tag string such as `"a,b"` is sent as the list of
  its tags. Document upload, status and download requests are unchanged. Code
  that inspects the outgoing requests, such as proxies or test doubles, sees
  the new format. Migration: such code must read the JSON body.
- **Breaking:** `BaseRequestOptions.setExtraBodyParameters()` and every subclass's override
  take a `Map<String, ?>`, and `getExtraBodyParameters()` returns a
  `Map<String, ?>`. In JSON request bodies each value is sent as its JSON form
  instead of always as a string, so a string given for a boolean, number or
  array parameter, such as `"0"` for `outline_detection`, is now rejected by
  the API: pass `false`, numbers and lists instead. In multipart document
  uploads a collection is sent comma-separated and any other value as its
  `toString()`. A `null` value removes the parameter. Callers passing a
  `Map<String, String>` compile unchanged; code that assigns the result of
  `getExtraBodyParameters()` to a `Map<String, String>` must use
  `Map<String, ?>`.
- **Breaking:** a `null` value in `setExtraBodyParameters()` is sent as JSON
  `null` in JSON request bodies (text translation, rephrasing, text correction,
  glossaries, spoken terms, style profiles and rules, translation memories and
  the `DeepLAdminClient` requests), replacing a built-in field with the same
  key, instead of removing the key. In form-encoded and multipart bodies (the
  document upload) it still removes the key. To leave a parameter out of a JSON
  body, do not put its key in the map.
- **Breaking:** `Usage.Product.getApiKeyUnitCount()` and
  `getAccountUnitCount()` return a `Long` that is `null` when the API response
  omits the count, instead of a `long` that was `0`; the `Usage.Product`
  constructor takes `Long` counts. Check for null before unboxing.
- **Breaking:** `StyleRuleInfo.getConfiguredRules()` now returns the configured rules as the
  API sends them, as a `Map<String, Map<String, String>>` from category to rule
  to value in snake_case form, instead of a `ConfiguredRules` object. Categories
  outside the former seven fields are no longer dropped. Replace getters such as
  `getConfiguredRules().getDatesAndTimes()` with
  `getConfiguredRules().get("dates_and_times")`; the `StyleRuleInfo`
  constructor takes the map as well.
- The library is now tested on the Java LTS releases 8, 11, 17, 21 and 25
  only; Java 8 remains the minimum.
- **Breaking:** A non-2xx answer from an HTTP proxy to `CONNECT` for a PATCH
  request (the update methods) or a POST without a body
  (`createTranslationMemoryExport()` and the other bodiless creates) throws a
  `ConnectionException` with `getShouldRetry()` `false` and is not retried, as
  for every other request; it was treated as the API's response before, retried
  for 429 and 5xx and then mapped by its status (for example
  `AuthorizationException` for 403).

### Removed
- **Breaking:** removed the deprecated `GlossaryNotFoundException`. Every
  glossary function now throws `NotFoundException` itself for HTTP 404, and
  `getMultilingualGlossaryDictionaryEntries()` throws `NotFoundException` when
  the glossary has no dictionary for the language pair. Catch
  `NotFoundException` instead. The `usingGlossary` parameter of the protected
  `DeepLClient.checkResponse()` is removed.
- **Breaking:** removed `Usage.getDocument()`, `Usage.getTeamDocument()` and the matching
  `document` and `teamDocument` parameters of the `Usage` constructors, which
  are now `Usage(Detail)` and a seven-argument constructor: the API no longer
  returns document usage. `toString()` no longer prints "Documents"
  or "Team documents" lines. Responses that still contain these fields parse;
  the fields are ignored. Delete the calls and pass no document usage to the
  constructors.
- **Breaking:** removed `TranslationMemoryJobResult.Status.Downloaded`: the API does not
  report a `downloaded` job status. Code that compared against it can drop the
  comparison; `Completed` is the status of a finished export.
- **Breaking:** removed the protected static helpers `DeepLClient.createWriteHttpParams()`,
  `createGlossaryHttpParams()` and `createGlossaryDictionariesHttpParams()`,
  which built the form-encoded bodies that are now JSON. They were not meant
  for callers; subclasses that used them build the request themselves.
- **Breaking:** removed the `Translator` class and its constructors `Translator(String)` and
  `Translator(String, TranslatorOptions)`. `DeepLClient` no longer extends
  `Translator` and has all of its methods with the same signatures. Replace
  `new Translator(...)` with `new DeepLClient(...)`, `new TranslatorOptions()`
  with `new DeepLClientOptions()`, and variables of type `Translator` with
  `DeepLClient`.
- **Breaking:** the `TranslatorOptions()` constructor is no longer public; `TranslatorOptions`
  remains as the base class of `DeepLClientOptions`. Create a
  `DeepLClientOptions` instead.
- **Breaking:** removed `Translator.getLanguages(LanguageType)` and the `LanguageType` enum,
  deprecated in 1.18.0. Call `getSourceLanguages()` or `getTargetLanguages()`
  instead.
- **Breaking:** removed `TextTranslationOptions.setGlossaryId()`, `setGlossaries()`,
  `setStyleId()` and `setTranslationMemoryId()`, deprecated in 1.18.0. Call
  `setGlossary()`, `setGlossaryIds()`, `setStyleRule()` and
  `setTranslationMemory()` instead.
- **Breaking:** removed the `DeepLClient(String, TranslatorOptions)` constructor, deprecated
  in 1.8.1. Pass a `DeepLClientOptions` instead.
- **Breaking:** removed the overloads `createStyleRule(String, String, ConfiguredRules, List)`
  and `updateStyleRuleConfiguredRules(String, ConfiguredRules)`, deprecated in
  1.18.0, and the `ConfiguredRules` class they took. Pass the configured rules as a `Map<String, Map<String, String>>` to
  `createStyleRule(String, String, Map, List, CreateStyleRuleOptions)` and
  `updateStyleRuleConfiguredRules(String, Map,
  UpdateStyleRuleConfiguredRulesOptions)`, with `null` as the options.
- **Breaking:** removed `DeepLClientOptions.setApiVersion()` and
  `getApiVersion()`, deprecated in 1.18.0, the `DeepLApiVersion` enum, and the
  protected `apiVersion` fields of `TranslatorOptions` and `DeepLClient`.
  Delete the calls; the client always uses API version 2. Subclasses that set
  or read `apiVersion` must drop it.
- **Breaking:** removed `DocumentTranslationOptions.setGlossaryId()`, `setGlossaries()`,
  `setStyleId()` and `setTranslationMemoryId()`, deprecated in 1.18.0. Call
  `setGlossary()`, `setGlossaryIds()`, `setStyleRule()` and
  `setTranslationMemory()` instead.
- **Breaking:** removed `Translator.translateDocumentStatus()`, deprecated in 1.18.0. Call
  `translateDocumentGetStatus()` instead.
- **Breaking:** removed the language code constants of `LanguageCode` (for example
  `LanguageCode.German`), deprecated in 1.18.0. Pass the language code as a
  string, for example `"de"`, or take it from `getSourceLanguages()` /
  `getTargetLanguages()`. `LanguageCode.removeRegionalVariant()` and
  `LanguageCode.standardize()` remain.

### Fixed
- The overloads that take resource objects (`setGlossaryIds(IGlossary,
  IGlossary...)` of the text, document and style profile options,
  `setStyleRuleIds(StyleRuleInfo, StyleRuleInfo...)`,
  `setTranslationMemoryIds(TranslationMemoryInfo, TranslationMemoryInfo...)`)
  throw `NullPointerException` naming the option when the array of further
  objects is `null`, as for a `null` entry; the exception had no message
  before.
- `DELETE` requests no longer send an empty form body with a
  `Content-Type: application/x-www-form-urlencoded` header.
- `createTranslationMemoryExport()` sends its `POST` without a `Content-Type`
  header (an empty body with `Content-Length: 0`) instead of
  `application/x-www-form-urlencoded`.
- `PATCH` requests (`updateMultilingualGlossary()`,
  `updateMultilingualGlossaryName()` and the other multilingual glossary
  updates, `updateSpokenTerms()`, `updateStyleProfile()`,
  `updateStyleRuleName()`) honour the proxy set with `setProxy()` like every
  other request: `Proxy.NO_PROXY` connects directly, ignoring the JVM proxy
  settings, instead of throwing a `NullPointerException`, and a SOCKS proxy is
  used as SOCKS instead of being spoken to as an HTTP proxy. The host name is
  passed to the SOCKS proxy unresolved, so the proxy resolves it.
- `PATCH` requests (`updateMultilingualGlossary*()`, `updateSpokenTerms()`,
  `updateStyleProfile()`, `updateStyleRuleName()`) no longer fail with
  `ConnectionException` when `setHeaders()` contains `Content-Length` or
  `Transfer-Encoding`, and no longer send a custom `Host` header; these headers
  keep the library's values, as in all other requests.
- A server URL ending in `/` (also after a path prefix) no longer produces
  `//v2/...` request paths, which the API does not serve (HTTP 301 or 404), so
  those requests failed.
- `setTimeout(null)` of `DeepLClientOptions` and `DeepLAdminClientOptions`
  restores the default timeout of 10 seconds; every request then failed with a
  `NullPointerException`.
- `uploadTranslationMemoryFile()` with a `null` content type uploads with
  `application/xml`, like the overload without one; it threw
  `IllegalArgumentException` before.
- The published `-javadoc.jar` contains the API documentation; it held only
  its manifest before.

## [1.18.0] - 2026-11-02
TL;DR: new APIs in this release: the Admin API, spoken terms, style profiles and text correction.
Translation memories, style rules and multilingual glossaries gained many options and fixes.
Read Changed and Deprecated before upgrading; no public API is removed in this release.

### Added
- Added `getStatusString()` to `TranslationMemoryJob` and
  `TranslationMemoryJobResult`, returning the job status as the API sent it,
  including values not in `TranslationMemoryJobResult.Status` (for which
  `getStatus()` returns `null`).
- Added `CreateTranslationMemoryImportOptions` (content type, display name,
  extra body parameters) and `createTranslationMemoryImport()` overloads taking
  only the file name and size, or an options object; extra body parameters are
  added to the request last.
- Added `ImportTranslationMemoryOptions` (display name, content type, timeout,
  extra body parameters) and `importTranslationMemoryFromFilepath()` overloads
  taking it, with a `File` or with the file content as `byte[]` plus a file
  name. The content type is declared on the import job and sent with the upload.
- Added `exportTranslationMemoryToFilepath()` overloads that write to an
  `OutputStream`, and one taking a `TranslationMemoryInfo`, a `File` and a
  timeout.
- Added `getTranslationMemoryJob()` and `waitUntilTranslationMemoryJobDone()`
  overloads that take a `TranslationMemoryJob` object.
- Added `uploadTranslationMemoryFile(String uploadUrl, byte[] fileContent)`,
  which uploads with the content type `application/xml`.
- Added overloads of `getStyleRule()`, `updateStyleRuleName()`,
  `deleteStyleRule()`, `updateStyleRuleConfiguredRules()` and the four style
  rule custom instruction methods that take a `StyleRuleInfo` object, and
  overloads of `getStyleRuleCustomInstruction()`,
  `updateStyleRuleCustomInstruction()` and `deleteStyleRuleCustomInstruction()`
  that take a `CustomInstruction` object.
- Added `createStyleRule()` and `updateStyleRuleConfiguredRules()` overloads
  that take the configured rules as a `Map<String, Map<String, String>>`, sent
  as given, so categories and rules beyond the fields of `ConfiguredRules` can
  be sent.
- Added `CreateStyleRuleOptions`, `UpdateStyleRuleNameOptions`,
  `UpdateStyleRuleConfiguredRulesOptions`,
  `CreateStyleRuleCustomInstructionOptions` and
  `UpdateStyleRuleCustomInstructionOptions`, and overloads of the matching style
  rule methods that take them; their extra body parameters are added to the
  request last.
- Added `DeepLClient.updateMultilingualGlossary()` and
  `UpdateMultilingualGlossaryOptions`, which rename a glossary and merge
  dictionaries into it in one request, sending only the fields that are set.
- Added `CreateMultilingualGlossaryOptions` and
  `ReplaceMultilingualGlossaryDictionaryOptions`, and overloads of the
  multilingual glossary create, update and replace methods that take an options
  object whose extra body parameters are added to the request last.
- Added `getMultilingualGlossary()`, `updateMultilingualGlossaryName()`,
  `updateMultilingualGlossaryDictionaryFromCsv()` and
  `replaceMultilingualGlossaryDictionaryFromCsv()` overloads that take a
  `MultilingualGlossaryInfo` object.
- Added `DeepLException.getHttpStatusCode()`, the HTTP status code of the
  failed response (`null` if there was none), and
  `DeepLException.getShouldRetry()`, which is `true` for HTTP 429, HTTP 5xx and
  connection, DNS and timeout failures.
- Added `setProxyUrl(String)` to `DeepLClientOptions` (`TranslatorOptions`) and
  `DeepLAdminClientOptions`, which takes an HTTP proxy URL such as
  `http://proxy.example.com:3128`.
- `TextTranslationOptions.setExtraBodyParameters()` and
  `DocumentTranslationOptions.setExtraBodyParameters()` now return the options
  class, so further setters can be chained after them.
- Added the `setStyleProfile()` option to `TextTranslationOptions` and
  `DocumentTranslationOptions`, sent as `style_profile_id` on text and
  document translation. It accepts a style profile ID or a `StyleProfile`
  object.
- Added the `TagHandlingMode`, `TagHandlingVersion` and `ModelType` enums and
  `TextTranslationOptions.setTagHandling()`, `setTagHandlingVersion()` and
  `setModelType()` overloads that take them; the string setters remain.
- Added `TextTranslationOptions.setFormality(String)` and
  `setSentenceSplittingMode(String)`, which send the string as given, for
  values not yet in `Formality` or `SentenceSplittingMode`.
- Added `TextTranslationOptions.setSplittingTags(String)`,
  `setNonSplittingTags(String)` and `setIgnoreTags(String)`, which send a
  comma-separated tag list as given.
- Added `TextTranslationOptions.setStyleRule(String)` and
  `setTranslationMemory(String)`, taking the style rule or translation memory
  ID.
- Added `TextTranslationOptions.setGlossaryIds(IGlossary, IGlossary...)`,
  taking glossary objects.
- Added `Translator.translateDocumentGetStatus()`, which returns the status of
  a document translation.
- Added a `translateDocumentWaitUntilDone(DocumentHandle, Duration)` overload
  that throws a `DeepLException` when the timeout expires, and
  `DocumentTranslationOptions.setTimeout(Duration)`, which limits how long
  `translateDocument()` waits for the translation; on expiry it throws a
  `DocumentTranslationException` with the document handle.
- Added `DocumentTranslationOptions.setFilename()`, the file name sent with the
  upload in place of the input file's name.
- Added `DocumentTranslationOptions.setFormality(String)`, which sends the
  string as given.
- Added `DocumentTranslationOptions.setStyleRule(String)`,
  `setTranslationMemory(String)` and
  `setGlossaryIds(IGlossary, IGlossary...)`.
- Added `DocumentStatus.getStatusString()`, the status as the API sent it,
  including values not in `DocumentStatus.StatusCode`.
- Added `TextResult.getTagHandlingVersion()`, the tag handling version the API
  used (`tag_handling_version`); `null` when the response does not contain it.
- Added style profile support to `DeepLClient` (`/v3/style_profiles`):
  `createStyleProfile()`, `listStyleProfiles()`, `getStyleProfile()`,
  `updateStyleProfile()` and `deleteStyleProfile()`, with the new classes
  `StyleProfile`, `CreateStyleProfileOptions` and `UpdateStyleProfileOptions`
  (which adds `setName()`). Both options classes support
  `setExtraBodyParameters()`. `setGlossaryIds()`, `setStyleRuleIds()` and
  `setTranslationMemoryIds()` take a list of IDs or the `IGlossary`,
  `StyleRuleInfo` or `TranslationMemoryInfo` objects. Options left `null` are
  not sent; an empty string clears the description or industry and an empty
  list unlinks all components of that kind. `StyleProfile.getCreationTime()`
  and `getUpdatedTime()` are never `null`; a response without a valid
  `creation_time` or `updated_time` raises a `DeepLException`.
- Added Spoken Terms support to `DeepLClient` (`/v3/spoken-terms`):
  `createSpokenTerms()`, `listSpokenTerms()`, `getSpokenTerms()`,
  `updateSpokenTerms()`, `getSpokenTermsEntries()`, `replaceSpokenTermsList()`,
  `deleteSpokenTerms()` and `deleteSpokenTermsList()`, with the new classes
  `SpokenTerms`, `SpokenTermsList` and `SpokenTermsEntries`.
  `updateSpokenTerms()` takes an `UpdateSpokenTermsOptions` (`setName()`,
  `setTermLists()`) and sends only the fields set; `createSpokenTerms()` and
  `replaceSpokenTermsList()` take optional `CreateSpokenTermsOptions` and
  `ReplaceSpokenTermsListOptions`. All three options classes support
  `setExtraBodyParameters()`. Collection IDs are URL-encoded in the request
  path. Terms are passed and returned as a list of strings; each term is
  trimmed of leading and trailing whitespace and then checked like a glossary
  term, so a term containing a newline throws an `IllegalArgumentException`.
- Added the `DeepLAdminClient` class for the Admin API. It must be created with
  an admin API key and supports managing developer keys
  (`createDeveloperKey()`, `listDeveloperKeys()`, `deactivateDeveloperKey()`,
  `renameDeveloperKey()`, `setDeveloperKeyUsageLimits()`) and retrieving usage
  analytics (`getUsageAnalytics()` with an optional `groupBy` argument and
  `getCustomTagUsageAnalytics()` with optional `aggregateBy` and `page`
  arguments; `groupBy` and `aggregateBy` take the `AdminUsageGroupBy` and
  `CustomTagUsageAggregateBy` enums or a string, sent as given; the client is
  configured with `DeepLAdminClientOptions`). `createDeveloperKey()` takes a
  `CreateDeveloperKeyOptions` with the label; the other key functions have
  overloads taking `DeactivateDeveloperKeyOptions`,
  `RenameDeveloperKeyOptions` and `SetDeveloperKeyUsageLimitsOptions`. All
  four support `setExtraBodyParameters()`, added to the JSON body last.
  Responses
  are `DeveloperKey`, `DeveloperKeyUsageLimits`, `AdminUsageReport`,
  `AdminUsageBreakdown` (including `getSpeechToSpeechMinutes()`), `KeyUsage`,
  `CustomTagUsageReport`, `CustomTagUsage` and `CustomTagUsageBreakdown`.
  The analytics functions take `LocalDate`, `"YYYY-MM-DD"` strings, or `Date`
  and `Instant` values, of which the UTC day is sent; both the start and the
  end day are included. Report dates are `Date` values at midnight UTC.
  `DeveloperKey.getLabel()`, `DeveloperKey.getUsageLimits()`,
  `KeyUsage.getApiKeyLabel()`, `AdminUsageReport.getTotalUsage()` and
  `AdminUsageBreakdown.getSpeechToSpeechMinutes()` and
  `CustomTagUsageBreakdown.getSpeechToSpeechMinutes()` (both a `Double`) return
  `null` when the API sends no value.
  `setDeveloperKeyUsageLimits()` takes a `DeveloperKeyUsageLimitsUpdate` and
  changes only the limits set in it, including the speech-to-speech limit.
- Added the API Pro fields of `GET /v2/usage` to `Usage`:
  `getApiKeyCharacter()` (per-key character usage), `getSpeechToTextMinutes()`,
  `getSpeechToSpeechMinutes()`, `getStartTime()` and `getEndTime()` (billing
  period) and `getProducts()` (per-product usage as `Usage.Product`). They are
  `null` when the response does not contain them, for example for Free accounts.
- Added `DocumentTranslationOptions.setEnableWatermark()` to add a
  "Translated by DeepL" watermark to translated `docx` and `pdf` documents.
  By default the option is not sent.
- Added `DocumentTranslationOptions.setOutputFormat()` to request the file
  format of the translated document, for example `docx`. By default the
  translated document has the same format as the input document.
- Added `LanguageCode` constants for the target language variants `de-CH`,
  `de-DE`, `es-ES`, `es-419`, `fr-CA`, `fr-FR`, `zh-Hans` and `zh-Hant`. They
  are deprecated, like the other `LanguageCode` constants.
- Added `DeepLClient.getLanguagesForResource()`, which calls
  `GET /v3/languages` for a given resource (`translate_text`, `glossary`,
  `write`, ...) and returns `LanguageSupport` objects with per-language
  feature support. The resource is a `LanguageResourceName` or a string;
  optional `GetLanguagesForResourceOptions.setInclude()` takes
  `LanguageInclude` values (`Beta`, `External`) or strings, each sent as an
  `include` query parameter.
- Added `DeepLClient.getLanguageResources()`, which calls
  `GET /v3/languages/resources` and returns `LanguageResource` objects
  describing each resource's features and whether they need source and/or
  target language support (`false` when the API omits the flag).
- Added `correctText()` to the `DeepLClient` class, which corrects grammar, spelling
  and punctuation using the `/v2/write/correct` endpoint. It accepts a single
  text or a list of texts, an optional target language and an optional
  `CorrectTextOptions`, which supports `setExtraBodyParameters()`. A response
  without one complete result per input text raises a `DeepLException`.
- Added `TextRephraseOptions.setWritingStyle(WritingStyle)` and
  `setTone(WritingTone)` overloads; the string setters remain.
- `TextRephraseOptions` now extends `BaseRequestOptions` and supports
  `setExtraBodyParameters()`, added last to the `rephraseText()` request body.

### Changed
- Code recompiled against this release that passes a literal `null` to
  `DeepLClient.importTranslationMemoryFromFilepath(File, ...)` as the second
  argument, or to `setFormality()`, `setStyleRule()` or
  `setTranslationMemory()` of `TextTranslationOptions` or
  `DocumentTranslationOptions`, to `setTagHandling()`,
  `setTagHandlingVersion()`, `setSentenceSplittingMode()`, `setModelType()`,
  `setIgnoreTags()`, `setSplittingTags()` or `setNonSplittingTags()` of
  `TextTranslationOptions`, or to `setWritingStyle()` or `setTone()` of
  `TextRephraseOptions`, fails to compile (`reference to ... is ambiguous`),
  because these methods gained overloads; cast the `null` to the parameter
  type, e.g. `(String) null`. Already-compiled code is not affected.
- Requests to the pre-signed translation memory storage URLs now send the same
  `User-Agent` as DeepL API requests (the one set with `setHeaders()`, if any);
  previously they sent the JVM default. They still get no `Authorization` or
  other custom headers.
- `translateText()` sends the language codes with the language part
  lower-cased and the rest as given, like document translation, for example
  `zh-Hans`; before, the part after the first `-` was upper-cased.
- Text translation accepts a glossary (`setGlossary()`) or glossary list
  (`setGlossaryIds()`) without a source language; the API detects the source
  language and uses the glossary's dictionary for the detected language pair.
  Document translation with a glossary still requires a source language.
- `TranslationMemoryJob.getProduct()`, `getOperation()`, `getCreationTime()`
  and `getUpdatedTime()` are no longer annotated `@Nullable`, as the API always
  returns these fields.
- The bare target languages `en` and `pt` are now accepted in text
  translation, document translation and rephrasing (the API uses `en-US` and
  `pt-PT`); previously they were rejected with an `IllegalArgumentException`.
- `getSourceLanguages()`, `getTargetLanguages()`, `getLanguages()` and
  `getGlossaryLanguages()` now use `GET /v3/languages` instead of the
  deprecated v2 endpoints. The returned lists may contain additional
  languages, including the bare `en` and `pt` as target languages.
  `setApiVersion()` no longer applies to these calls; previously a v1 setting
  also changed their path.
- Connection resets, broken pipes and a response body cut off mid-read are now
  retried up to `maxRetries`, and `ConnectionException.getShouldRetry()`
  returns `true` for them; previously they failed at once. Developer key
  creation still does not retry a cut-off body.
- Refused connections, unreachable hosts and failed DNS lookups are now retried
  up to `maxRetries` like timeouts, in all request types including `PATCH`;
  previously they failed at once.
- A failure while reading the response body, for example a read timeout, now
  throws a `ConnectionException` and is retried up to `maxRetries`; previously
  it threw a `DeepLException` and was not retried.
- `GlossaryEntries` now stores and sends terms trimmed of leading and trailing
  whitespace (`Character.isWhitespace()`), so `get(" foo ")` no longer finds an
  entry added as `" foo "`; previously terms were stored as given. Target terms
  set through `replaceAll()` or `Map.Entry.setValue()` are now checked, and an
  invalid character is named in hexadecimal (`U+001F`).
- A document status the library does not know yet now counts as in progress:
  `translateDocumentWaitUntilDone()` and `translateDocument()` keep polling and
  `DocumentStatus.getStatus()` returns `null`; previously they stopped with
  "Unknown error". Pass a timeout to bound the wait.
- `DeepLClientOptions` setters now return `DeepLClientOptions`; previously they
  returned `TranslatorOptions`, so `DeepLClientOptions options = new
  DeepLClientOptions().setMaxRetries(1)` did not compile and an inline setter
  chain resolved to the deprecated `DeepLClient(String, TranslatorOptions)`
  constructor.
- HTTP 401 now throws `AuthorizationException`, like HTTP 403; previously a
  `DeepLException` with "Unknown error".
- A malformed or empty API response now throws a `DeepLException`; previously a
  `JsonSyntaxException`, a `NullPointerException`, or `null` (for example from
  `getUsage()`).
- A whitespace-only auth key is now rejected by the `DeepLClient` and
  `Translator` constructors with an `IllegalArgumentException`; previously it
  was sent and failed at the API.
- A transient failure (connection reset, timeout) while reading a downloaded
  document (`translateDocumentDownload()`) or translation memory export
  (`downloadTranslationMemoryExport()`) is now retried up to `maxRetries` while
  nothing has been written to the output yet; previously it failed at once.
- `PATCH` requests are now sent at most `maxRetries + 1` times; previously each
  try could make up to 3 hidden extra attempts on top of `maxRetries`.
- Developer key creation (`createDeveloperKey()`, added in this release) is
  retried after HTTP 429, a failed DNS lookup, a refused connection or a
  connect timeout, as the request was not sent in these cases. A timeout or
  connection reset after the request was sent is not retried.

### Deprecated
- `createStyleRule(String, String, ConfiguredRules, List)` and
  `updateStyleRuleConfiguredRules(String, ConfiguredRules)` are deprecated; use
  the overloads that take a `Map<String, Map<String, String>>` instead.
- Deprecated `Translator.getLanguages(LanguageType)` and the `LanguageType`
  enum. Use `getSourceLanguages()` or `getTargetLanguages()` instead. They
  will be removed in the next major version.
- Deprecated `GlossaryNotFoundException`. Catch its superclass
  `NotFoundException` instead, which is thrown for HTTP 404 on every endpoint.
  It will be removed in the next major version.
- Deprecated `DeepLClientOptions.setApiVersion()` and `getApiVersion()`; the
  API version will no longer be configurable in the next major version.
- Deprecated the language code constants in `LanguageCode` (for example
  `LanguageCode.German`). Pass the language code as a string instead, for
  example `"de"`, or use `getSourceLanguages()` / `getTargetLanguages()`.
  The constants will be removed in the next major version. The class itself
  and its helper methods are not deprecated.
- Deprecated `TextTranslationOptions.setGlossaryId()`, `setGlossaries()`,
  `setStyleId()` and `setTranslationMemoryId()`. Use `setGlossary()`,
  `setGlossaryIds()`, `setStyleRule()` and `setTranslationMemory()` instead.
  They will be removed in the next major version.
- Deprecated `Translator.translateDocumentStatus()`; use
  `translateDocumentGetStatus()` instead. Deprecated
  `DocumentTranslationOptions.setGlossaryId()`, `setGlossaries()`,
  `setStyleId()` and `setTranslationMemoryId()`; use `setGlossary()`,
  `setGlossaryIds()`, `setStyleRule()` and `setTranslationMemory()` instead.
  They will be removed in the next major version.

### Fixed
- `rephraseText()` and `correctText()` send `targetLang` with only the
  language part lower-cased and the rest as given, as text and document
  translation do: `zh-Hans` is no longer sent as `zh-HANS`.
- An error response of the form `{"error": {"message": "..."}}` now puts its
  message into the exception message; an error body without any message is
  appended as the raw body instead of an empty `error message: `.
- A connection failure while reading a downloaded document
  (`translateDocumentDownload()`) or translation memory export
  (`downloadTranslationMemoryExport()`) now throws `ConnectionException`
  instead of a raw `IOException`; `IOException` is left for failures writing
  the output.
- A `User-Agent` header passed with `setHeaders()` now replaces the built
  `User-Agent` in any casing, e.g. `user-agent`.
- An `Authorization` header passed with `setHeaders()` now replaces the built
  `Authorization` header in any casing, e.g. `authorization`; previously the
  header that was sent depended on map iteration order.
- The language query parameters of `getMultilingualGlossaryDictionaryEntries()`
  and `deleteMultilingualGlossaryDictionary()` now encode a space as `%20`
  instead of `+`.
- `translateDocumentDownload()` treats only 2xx responses as success; a 3xx
  response is no longer written to the output but throws a `DeepLException`
  with the status code.
- `translateDocumentDownload()` maps an error response without body by its
  status, for example to `QuotaExceededException` or
  `DocumentNotReadyException`, instead of a plain `DeepLException`.
- `exportTranslationMemoryToFilepath()` with a `File` now checks the output
  path before it creates the export job: an existing file throws `IOException`
  and a missing directory `FileNotFoundException`, the same classes as before.
- `waitUntilTranslationMemoryJobDone()` with a timeout, and the import and
  export helpers that use it, now cut the last poll wait short at the timeout
  instead of overrunning it by up to 5 seconds.
- Translation memory and translation memory job IDs are now URL-encoded in
  request paths.
- The style rule and custom instruction methods now URL-encode the style rule
  ID and custom instruction ID in the request path; they were inserted
  unescaped before.
- `replaceMultilingualGlossaryDictionary()` and
  `replaceMultilingualGlossaryDictionaryFromCsv()` now send a JSON body, the
  only content type the endpoint accepts, instead of a form body.
- `getMultilingualGlossaryDictionaryEntries()` now throws `NotFoundException`
  (`GlossaryNotFoundException`) if the response contains no dictionary and
  `DeepLException` if it is malformed, instead of an
  `IndexOutOfBoundsException` or `NullPointerException`.
- `createMultilingualGlossary()`, `createMultilingualGlossaryFromCsv()` and
  `listMultilingualGlossaries()` now throw `GlossaryNotFoundException` on HTTP
  404, like the other multilingual glossary methods.
- Multilingual glossary IDs are now URL-encoded in request paths.
- `rephraseText()` raises a `DeepLException` when the response does not
  contain one complete result per input text. Before, the single-text
  overload threw an `IndexOutOfBoundsException` or returned `null`, and the
  list overload returned a short list.
- `translateDocumentGetStatus()` and `translateDocumentDownload()` now
  URL-encode the document ID in the request path.
- `translateDocumentUpload()` and `translateDocument()` with an input stream
  now post to `/v2/document` instead of `/v2/document/`.
- Document translation now sends the source and target language codes with
  only the language part lower-cased, for example `zh-Hans`; it sent
  `zh-HANS` before.
- `translateText()` no longer fails when a translation in the response has no
  `billed_characters` (`getBilledCharacters()` returns 0) or a `null`
  `model_type_used` (`getModelTypeUsed()` returns `null`).
- Fixed the doc comments of `LanguageCode.English` and
  `LanguageCode.Portuguese`, which claimed they may only be used as source
  languages.
- `rephraseText()` no longer throws a `NullPointerException` when the target
  language is `null`.
- `getLanguages()` no longer sends a `POST` request to `/v2/languages`; it
  now sends `GET`.
- `translateDocument()` with file arguments and `translateDocumentDownload()`
  with an output file no longer delete an existing file at the output path
  when they refuse to overwrite it and throw an `IOException`.
- `PATCH` requests (`updateMultilingualGlossaryName()`,
  `updateMultilingualGlossaryDictionary()` and `updateStyleRuleName()`) now use
  the JVM proxy settings (`http.proxyHost`, `https.proxyHost` and others) like
  all other requests. They ignored them before.

## [1.17.0] - 2026-08-11
### Added
- Added support for using multiple glossaries in text and document translation
  via `setGlossaryIds()`/`setGlossaries()` (up to 5 glossaries) in
  `TextTranslationOptions` and `DocumentTranslationOptions`.
- Added support for style rules in document translation via
  `setStyleRule()`/`setStyleId()` in `DocumentTranslationOptions`.
- Added support for translation memories in document translation via
  `setTranslationMemory()`/`setTranslationMemoryId()`/`setTranslationMemoryThreshold()`
  in `DocumentTranslationOptions`.
- Added support for the translation memory management endpoints in the
  `DeepLClient` class: `getTranslationMemory()`,
  `listTranslationMemorySegments()`, `deleteTranslationMemory()`,
  `createTranslationMemoryImport()`, `uploadTranslationMemoryFile()`,
  `createTranslationMemoryExport()`, `getTranslationMemoryJob()`,
  `waitUntilTranslationMemoryJobDone()`, `downloadTranslationMemoryExport()`,
  `importTranslationMemoryFromFilepath()` and
  `exportTranslationMemoryToFilepath()`.
- Added `creationTime` and `updatedTime` to `TranslationMemoryInfo`.
- Added optional timeouts to `waitUntilTranslationMemoryJobDone()`,
  `importTranslationMemoryFromFilepath()` and
  `exportTranslationMemoryToFilepath()`.

### Fixed
- Fixed `waitUntilTranslationMemoryJobDone()` throwing when a translation memory
  job reports `AwaitingInput`. An import job keeps reporting that status for a
  while after its file has been uploaded, because the API detects the upload
  asynchronously, so it is now polled through like any other non-terminal
  status.
- Fixed incorrect example texts in the test suite for several languages (Danish,
  Indonesian, Japanese, Portuguese, and Russian) to match the mock server.

## [1.16.0] - 2026-04-09
### Added
- Added support for translation memories in text translation via
  `setTranslationMemoryId()` and `setTranslationMemoryThreshold()` in
  `TextTranslationOptions`.
- Added `listTranslationMemories()` method to the `DeepLClient` class for
  listing available translation memories.

### Fixed
- Fixed GitLab release job using wrong image by explicitly setting `image: registry.gitlab.com/gitlab-org/release-cli:latest`.

## [1.15.0] - 2026-03-26
### Added
- Added JSON request body support to `HttpContent` and `HttpClientWrapper`, enabling
  JSON-encoded API calls via `sendJsonRequestWithBackoff()` and `sendJsonPatchRequestWithBackoff()`.
- Added support for style rules CRUD endpoints in the `DeepLClient` class:
  `createStyleRule()`, `getStyleRule()`, `updateStyleRuleName()`,
  `updateStyleRuleConfiguredRules()`, and `deleteStyleRule()`.
- Added support for style rule custom instruction CRUD endpoints in the
  `DeepLClient` class: `createStyleRuleCustomInstruction()`,
  `getStyleRuleCustomInstruction()`, `updateStyleRuleCustomInstruction()`,
  and `deleteStyleRuleCustomInstruction()`.
  Please refer to the README for usage instructions.

### Changed
- Updated formality tests to accept either formal or informal output when using default formality,
  since the default formality is automatic.
- Updated `testModelType()` to just check if the `model_type_used` is non-null if the `model_type` is specified in the request
- Updated `testMixedDirectionText()` to add a missing `</p>` tag
- Improved `NotFoundException` error message by removing the misleading "check server_url" suggestion.

### Fixed
- Fixed PATCH requests (`sendPatchRequestWithBackoff`) not retrying on 429/5xx errors despite
  the method name promising backoff behavior. PATCH requests now use the same retry logic as all
  other HTTP methods.

## [1.14.0] - 2025-12-10
### Added
- Added `setTagHandlingVersion()` method to `TextTranslationOptions` to specify which version of the tag handling algorithm to use. Options are `v1` and `v2`.

## [1.13.0] - 2025-12-03
### Added
- Added `setCustomInstructions()` method to `TextTranslationOptions` to
  customize translation behavior with up to 10 instructions (max 300 characters
  each). Only supported for target languages: `de`, `en`, `es`, `fr`, `it`,
  `ja`, `ko`, `zh` and their variants.

  Note: using the custom instructions parameter will use `quality_optimized`
  model type as the default. Requests combining custom instructions and the
  `latency_optimized` model type will be rejected.

## [1.12.0] - 2025-11-12
### Added
- Added support for the `GET /v3/style_rules` endpoint in the client library, the
  implementation can be found in the `DeepLClient` class. Please refer to the
  README for usage instructions
- Added `styleId` option to `translateText()` which allows text translation with
  style rules.

## [1.11.0] - 2025-11-04
### Added
- Added `extraRequestParameters` option to text and document translation methods to pass arbitrary parameters in the request body. This can be used to access beta features or override built-in parameters (such as `target_lang`, `source_lang`, etc.).

## [1.10.3] - 2025-08-22
### Security
- Updated `org.apache.httpcomponents:httpclient` to 4.5.14 due to [CVE-2020-13956](https://nvd.nist.gov/vuln/detail/CVE-2020-13956).
   * Thanks to [warm-tune](https://github.com/warm-tune) for reporting in [#72](https://github.com/DeepL/deepl-java/issues/72).

## [1.10.2] - 2025-07-11
### Changed
- Migrate to Sonatype Portal OSSRH Staging API due to legacy OSSRH being sunsetted.
- Whitespace surrounding auth key is now stripped.
  * Thanks to [timazhum](https://github.com/timazhum) for the fix in [#64](https://github.com/DeepL/deepl-java/pull/69).

## [1.10.1] - 2025-06-18
### Fixed
- Fixed `DeepLClient::deleteMultilingualGlossary(String glossaryId)` being package private, made it public instead.
  * Thanks to [MTSxoff](https://github.com/MTSxoff) for the report in [#68](https://github.com/DeepL/deepl-java/issues/68) and the fix in [#69](https://github.com/DeepL/deepl-java/pull/69).

## [1.10.0] - 2025-04-30
### Added
- Added support for the /v3 Multilingual Glossary APIs in the client library
  while providing backwards compatability for the previous /v2 Glossary
  endpoints. Please refer to the README or
  [upgrading_to_multilingual_glossaries.md](upgrading_to_multilingual_glossaries.md)
  for usage instructions.
- Added Ukrainian language code

## [1.9.0] - 2025-02-21
### Added
- Allow specifying the API version to use. This is mostly for users who have an
  API subscription that includes an API key for CAT tool usage, who need to use
  the v1 API.

## [1.8.1] - 2025-02-07
### Fixed
- Added a constructor for `DeepLClient` that only takes an `authKey`, to fix the
  README example and be in line with `Translator`.
- Un-deprecated the `Translator` and `TranslatorOptions` class and moved it to
  their constructors. The functionality in them continues to work and be supported,
  user code should just use `DeepLClient` and `DeepLClientOptions`.

## [1.8.0] - 2025-01-17
### Added
- Added support for the Write API in the client library, the implementation
  can be found in the `DeepLClient` class. Please refer to the README for usage
  instructions.

### Changed
- The main functionality of the library is now also exposed via the `DeepLClient`
  class. Please change your code to use this over the `Translator` class whenever
  convenient.

## [1.7.0] - 2024-11-15
### Added
- Added `modelType` option to `translateText()` to use models with higher
  translation quality (available for some language pairs), or better latency.
  Options are `'quality_optimized'`, `'latency_optimized'`, and  `'prefer_quality_optimized'`
- Added the `modelTypeUsed` field to `translateText()` response, that
  indicates the translation model used when the `modelType` option is
  specified.

## [1.6.0] - 2024-09-17
### Added
- Added `getBilledCharacters()` to text translation response.

## [1.5.1] - 2024-09-05
### Fixed
- Fixed parsing for usage count and limit for large values.
  * Thanks to [lubo-dev](https://github.com/lubo-dev) in [#45](https://github.com/DeepL/deepl-java/pull/45).

## [1.5.0] - 2024-04-10
### Added
- New language available: Arabic (MSA) (`'ar'`). Add language code constants and tests.

  Note: older library versions also support the new language, this update only
  adds new code constants.

### Fixed
- Change document upload to use the path `/v2/document` instead of `/v2/document/` (no trailing `/`).
  Both paths will continue to work in the v2 version of the API, but `/v2/document` is the intended one.

## [1.4.0] - 2023-11-03
### Added
- Add optional `context` parameter for text translation, that specifies
  additional context to influence translations, that is not translated itself.

### Fixed
- Remove unused `commons-math` dependency

## [1.3.0] - 2023-06-09
### Fixed
- Changed document translation to poll the server every 5 seconds. This should greatly reduce observed document translation processing time.
- Fix getUsage request to be a HTTP GET request, not POST.

## [1.2.0] - 2023-03-22
### Added
- Script to check our source code for license headers and a step for them in the CI.
- Added system and java version information to the user-agent string that is sent with API calls, along with an opt-out.
- Added method for applications that use this library to identify themselves in API requests they make.

## [1.1.0] - 2023-01-26
### Added
- Add example maven project using this library.
- New languages available: Korean (`'ko'`) and Norwegian (bokmål) (`'nb'`). Add
  language code constants and tests.

  Note: older library versions also support the new languages, this update only
  adds new code constants.

### Fixed
- Send Formality options in API requests even if it is default.

## [1.0.1] - 2023-01-02
### Fixed
- Always send SentenceSplittingMode option in requests.
  * [#3](https://github.com/DeepL/deepl-java/issues/3) thanks to
    [nicStuff](https://github.com/nicStuff)

## [1.0.0] - 2022-12-15
### Added
- Add support for glossary management functions.

### Changed
- `parsing.ErrorResponse` fields `message` and `detail` are now private,
  encapsulated with getters.

## [0.2.1] - 2022-10-19
### Fixed
- Handle case where HTTP response is not valid JSON.

## [0.2.0] - 2022-09-26
### Added
- Add new `Formality` options: `PreferLess` and `PreferMore`.

### Changed
- Requests resulting in `503 Service Unavailable` errors are now retried.
  Attempting to download a document before translation is completed will now
  wait and retry (up to 5 times by default), rather than throwing an exception.

### Fixed
- Use `Locale.ENGLISH` when changing string case.
  * Thanks to [seratch](https://github.com/seratch).
- Avoid cases in `HttpContent` and `StreamUtils` where temporary objects might
  not be closed.
  * Thanks to [seratch](https://github.com/seratch).

## [0.1.3] - 2022-09-09
### Fixed
- Fixed examples in readme.
- `Usage.Detail` `count` and `limit` properties type changed from `int` to `long`.

## [0.1.2] - 2022-09-08
### Fixed
- Fix publishing to Maven Central by including sourcesJar and javadocJar.

## [0.1.1] - 2022-09-08
### Fixed
- Fix CI publishing step.

## [0.1.0] - 2022-09-08
Initial version.

[Unreleased]: https://github.com/DeepL/deepl-java/compare/v2.2.0...HEAD
[2.2.0]: https://github.com/DeepL/deepl-java/compare/v2.1.0...v2.2.0
[2.1.0]: https://github.com/DeepL/deepl-java/compare/v2.0.1...v2.1.0
[2.0.1]: https://github.com/DeepL/deepl-java/compare/v2.0.0...v2.0.1
[2.0.0]: https://github.com/DeepL/deepl-java/compare/v1.18.0...v2.0.0
[1.18.0]: https://github.com/DeepL/deepl-java/compare/v1.17.0...v1.18.0
[1.17.0]: https://github.com/DeepL/deepl-java/compare/v1.16.0...v1.17.0
[1.16.0]: https://github.com/DeepL/deepl-java/compare/v1.15.0...v1.16.0
[1.15.0]: https://github.com/DeepL/deepl-java/compare/v1.14.0...v1.15.0
[1.14.0]: https://github.com/DeepL/deepl-java/compare/v1.13.0...v1.14.0
[1.13.0]: https://github.com/DeepL/deepl-java/compare/v1.12.0...v1.13.0
[1.12.0]: https://github.com/DeepL/deepl-java/compare/v1.11.0...v1.12.0
[1.11.0]: https://github.com/DeepL/deepl-java/compare/v1.10.3...v1.11.0
[1.10.3]: https://github.com/DeepL/deepl-java/compare/v1.10.2...v1.10.3
[1.10.2]: https://github.com/DeepL/deepl-java/compare/v1.10.1...v1.10.2
[1.10.1]: https://github.com/DeepL/deepl-java/compare/v1.10.0...v1.10.1
[1.10.0]: https://github.com/DeepL/deepl-java/compare/v1.9.0...v1.10.0
[1.9.0]: https://github.com/DeepL/deepl-java/compare/v1.8.1...v1.9.0
[1.8.1]: https://github.com/DeepL/deepl-java/compare/v1.8.0...v1.8.1
[1.8.0]: https://github.com/DeepL/deepl-java/compare/v1.7.0...v1.8.0
[1.7.0]: https://github.com/DeepL/deepl-java/compare/v1.6.0...v1.7.0
[1.6.0]: https://github.com/DeepL/deepl-java/compare/v1.5.1...v1.6.0
[1.5.1]: https://github.com/DeepL/deepl-java/compare/v1.5.0...v1.5.1
[1.5.0]: https://github.com/DeepL/deepl-java/compare/v1.4.0...v1.5.0
[1.4.0]: https://github.com/DeepL/deepl-java/compare/v1.3.0...v1.4.0
[1.3.0]: https://github.com/DeepL/deepl-java/compare/v1.2.0...v1.3.0
[1.2.0]: https://github.com/DeepL/deepl-java/compare/v1.1.0...v1.2.0
[1.1.0]: https://github.com/DeepL/deepl-java/compare/v1.0.1...v1.1.0
[1.0.1]: https://github.com/DeepL/deepl-java/compare/v1.0.0...v1.0.1
[1.0.0]: https://github.com/DeepL/deepl-java/compare/v0.2.1...v1.0.0
[0.2.1]: https://github.com/DeepL/deepl-java/compare/v0.2.0...v0.2.1
[0.2.0]: https://github.com/DeepL/deepl-java/compare/v0.1.3...v0.2.0
[0.1.3]: https://github.com/DeepL/deepl-java/compare/v0.1.2...v0.1.3
[0.1.2]: https://github.com/DeepL/deepl-java/compare/v0.1.1...v0.1.2
[0.1.1]: https://github.com/DeepL/deepl-java/compare/v0.1.0...v0.1.1
[0.1.0]: https://github.com/DeepL/deepl-java/releases/tag/v0.1.0
