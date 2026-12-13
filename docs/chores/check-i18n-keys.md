# Check all internationalization keys

`I18n.get`, `I18n.getToolTip` and `I18n.getKeyStroke` fall back to the key itself when it is missing
(`SafeTextProcessor` with `IdentityResourceBundle`), so a misspelled or deleted key only shows up as a raw key in the
UI or a printout. Example: `RulebookSettingsPrintable` asked for `ScalePoint`, which never existed.

About 1,190 distinct literal keys are used in about 300 files; 43 calls build the key at runtime (concatenation,
enum names, variables). The keys live in `jauswertung-data/.../jauswertung.properties`, `jauswertung-io/.../aks.properties`
and `disziplinen.properties`, plus the fallback bundle from jutils-legacy (`IdResourceBundle`).

- Check every literal key against the bundles that `I18n` combines; fix or add the missing ones.
- Check the calls that build keys at runtime against every value they can produce.
- Find keys no code uses any more and remove them.
- Look at different keys used for the same concept (e.g. `InternationalPerDisciplineScale` in the rulebook editor and
  `BestenJeDisziplinInternationalWerten` in the rulebook printout for the same scaling mode).
- Consider a test that scans the sources for literal keys and fails on a missing one, so new mistakes are caught.

## Done when

No call uses a missing key, unused keys are removed, and missing literal keys are caught by a test (or the decision
against one is recorded here).
