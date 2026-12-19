# The competition variant is not a concept

## Finding

At least three independent axes decide how a competition behaves, and none of them has a home:

- individual vs. team, as the class hierarchy `EinzelWettkampf`/`MannschaftWettkampf`, `Teilnehmer`/`Mannschaft`;
- scoring family (DLRG points, ILS rank, direct points), as `Formel`;
- competition format (classic heat list, rounds/finals, open water), as booleans derived from the formula's class:
  `FormelManager.isHeatBased` is `f instanceof FormelILSFinals`.

143 `instanceof Einzel…/Mannschaft…/Teilnehmer/Mannschaft` checks in 17 modules and 104 uses of
`isHeatBased`/`isOpenwater`/`isDLRGBased`/`FormelManager.` in 14 modules decide behaviour case by case. Every
`AWettkampf` carries both `Laufliste` and `OWLaufliste`. A new format or rulebook revision (a finals qualification
rule, a mixed relay with its own lane rules) means finding and deciding all those places; a new `Formel` subclass
inherits or misses "heat-based" behaviour depending on where it sits in the hierarchy. Settings typing is tracked
separately in [typed-model-access.md](typed-model-access.md).

Found by the overall architecture review of 2026-12-19; see [docs/architecture/README.md](../architecture/README.md) (A1).

## Suggested approach

1. An explicit, non-persisted `Wettkampfformat`/capability object obtained from the competition
   (`wk.format().usesRounds()`, `.heatModel()`); route the existing flags and formula `instanceof` checks through it.
   Mechanical, since the flags already funnel through `AWettkampf.isHeatBased()` and similar.
2. Move per-format behaviour (heat generation, completeness, which inputs exist) behind it.
3. Replace `instanceof` on the participant type with polymorphic operations where the file format allows.

The persisted classes do not change.

## Done when

No code outside the format object asks for the formula class or derives format flags itself, and adding a format means
adding a format implementation.
