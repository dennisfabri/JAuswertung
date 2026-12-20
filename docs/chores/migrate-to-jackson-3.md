# Migrate to Jackson 3

JAuswertung and AlphaTiming use Jackson 2 (2.23.1). Jackson 3 has new coordinates and packages (`tools.jackson`), so it
is a migration, not a version update. There is no urgent need: Jackson 2 works, and no third-party library in
JAuswertung brings Jackson of its own.

## Where

- JAuswertung: `JSONExporter`, `PortalImporter`, `RegistrationExportModel`, `Nationality` (`jauswertung-io`),
  `AresExportSetFile`, `TimesUploader`, `JAuswertungPenalty` and `DEM2026Fixer`.
- AlphaTiming (`../alphatimer`): `DefaultSettingsStore` and `LegacyHttpServer`.

Migrate both together: the installer puts their libraries into one `libs` folder and would otherwise ship both versions.

## Risks that do not show up when compiling

- **Missing numbers:** by default Jackson 3 rejects a missing or `null` primitive (checked with 3.1.9). A
  `~/.alphatiming/defaults.json` without a newer field such as `timekeepingOffsetHours` would no longer load, and the
  settings would fall back to the built-in defaults. Portal files can be affected too.
- **Unknown fields:** by default Jackson 3 ignores them; today a portal file with unknown fields is rejected.
- **Exceptions:** `JacksonException` is no longer an `IOException`, so `catch (IOException …)` misses broken JSON. Check
  the callers of `PortalImporter` and `AresExportSetFile.write`.
- **Output:** the upload, the JSON export and `/legacy/heats.json` must stay unchanged; the tests hardly check their
  content.

## Suggested approach

1. With Jackson 2 still in place, add tests for the JSON output, a `defaults.json` with missing fields, and broken
   portal files and export sets.
2. Create the mappers with `JsonMapper.builderWithJackson2Defaults()`, which keeps the behavior for missing numbers and
   unknown fields.
3. Change the imports and coordinates; the annotations stay in `com.fasterxml.jackson.annotation`. Remove
   `jackson-datatype-jdk8`, `jackson-datatype-jsr310` and `findAndRegisterModules()`, which Jackson 3 no longer needs.
4. Set `lombok.jacksonized.jacksonVersion` in `lombok.config` to `3`.

## Done when

Neither project depends on Jackson 2 except for `jackson-annotations`, and the tests from step 1 pass unchanged.
