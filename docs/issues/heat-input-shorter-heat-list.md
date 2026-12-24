# The heat input fails when the heat list gets shorter than the selected heat

## Problem

In competitions without heats per round, the heat input ("Laufeingabe", `PHeatInputPlugin`,
`jauswertung-plugins-input`) refills its heat selection when the heat list changes
(`LaufeingabePresenter.DirekteLauflisteStrategy.laufListeGeaendert`). It keeps the index of the selected heat without
limiting it to the new number of heats, and the view passes it to `JComboBox.setSelectedIndex`. If the heat list now
has fewer heats than that index (for example new heats generated with fewer heats while a late heat is selected), this
throws `IllegalArgumentException: setSelectedIndex: 2 out of bounds`.

`PluginManager` catches and logs the exception, so the application goes on. But the heat input stops in the middle of
the update: the selection shows the first heat, while the lanes are not refilled and still show the swimmers of the
heat selected before, until the next update or a change of the heat.

Competitions with heats per round (`RundenbasierteLauflisteStrategy`) already limit the index to the last heat.

Reproduced with a temporary test on the real plugin: three heats, the third selected, two heats removed, update with
`REASON_LAUF_LIST_CHANGED`. The logic is the same as in `HeatInputStrategyByTime` before step 2.8 of
`docs/migration.md`.

## Proposal

Limit the index in `DirekteLauflisteStrategy.laufListeGeaendert` as `RundenbasierteLauflisteStrategy` does: `Math.min(index, count - 1)`, and the
first heat if nothing was selected.

## Acceptance criteria

- After the heat list gets shorter than the selected heat, the last heat is selected and its lanes are shown, without
  an exception (test in `LaufeingabePresenterTest`).
- A heat list of the same or greater length keeps the selected heat (`eineGeaenderteLauflisteBehaeltDenGewaehltenLauf`).
