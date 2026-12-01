# Auto-approval policy for deepl-java

This repository adopts the global policy. It removes no allowed class and adds the deny rules below.

As a review-by-risk pilot repository (`P-1`), it is rated against `.gitar/config/risk.md`.

## Deny rules

Leave the merge request for human review when it:

- updates a dependency. Renovate labels its non-major dev dependency MRs `automerge`, and a bot
  approves and merges them. Updates to runtime dependencies change what users of the published
  package install, so they always wait for a human;
- changes `.auto-approve.yaml` or `renovate.json5`;
- cuts a release: it updates the version numbers in the files that `.bumpversion.toml` lists
  (`README.md`, `deepl-java/build.gradle.kts`, `deepl-java/src/main/java/com/deepl/api/DeepLClient.java`)
  or `current_version` in `.bumpversion.toml`, or it moves the `[Unreleased]` section of
  `CHANGELOG.md`.
