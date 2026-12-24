# The heat input checks a round's time against the time of the discipline

## Problem

When the user leaves a time field of the heat input ("Laufeingabe", `PHeatInputPlugin`, `jauswertung-plugins-input`),
`LaufeingabePresenter.bestaetigeZeit` checks whether the stored time is faster than the record and then asks. It reads
the time with `s.getZeit(strategy.getDisziplin(bahn))`. In competitions with heats (`RundenbasierteLauflisteStrategy`),
`getDisziplin` returns the discipline number of the round, but the time typed there is stored in the `Eingabe` of the
round (`setZeit(runde.getId(), …)`). So the check looks at the discipline's time, which is usually 0, not at the time
that was just typed.

Today this has no effect: only DLRG scoring checks against the record (`AWettkampf.isDLRGBased`, the
`FormelDLRG2007` family), and no heat-based scoring belongs to it (`FormelManager.isHeatBased`, the
`FormelILSFinals` family, including `FormelDLRG2007Finals`). It becomes wrong as soon as heat-based scoring is
checked against the record.

Found by reading the code while moving the check into the service `ZeiteingabeService` (step 2.4 of `docs/migration.md`).

## Proposal

Let `LauflisteStrategy` decide what is checked: `RundenbasierteLauflisteStrategy` calls
`zeiteingabe.pruefeZeit(s, runde, s.getZeit(runde.getId()))`, `DirekteLauflisteStrategy` keeps the discipline.
The service already checks a round against the record of its discipline.

## Acceptance criteria

- In a competition with heats, a round time faster than the record is checked as that round time (test with a
  heat-based scoring checked against the record, or a test on the strategy).
- Competitions without heats behave as before (`PHeatInputPluginTest`, `ZeiteingabeComparisonTest` stay green).
