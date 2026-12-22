# util in jauswertung-data is not classified

`de.df.jauswertung.util` in `jauswertung-data` holds 61 classes in `util` itself and in `data`, `ergebnis` (scoring
formulas), `format`, `valueobjects` and `vergleicher` (comparators). *Packages in jauswertung-data* (`AGENTS.md`)
leaves it unclassified until it has been examined; the model already depends on it heavily (see
`daten-outgoing-references.md`).

Known findings so far: the team-code format has moved from `Team` to `valueobjects.TeamCode`, `SchwimmerUtils` has
moved here from `gui.util`, `RandomUtils` only returns `new Random()`. Since step 1.7 of `docs/migration.md`, `util`
also holds `PenaltyUtils` (formats penalty texts, referenced from `Strafen`), and `valueobjects` holds `LaufInfo`,
`TimeStatus`, `Zieleinlaufkarte` and `SchwimmerInfo`, whose `getHeatDifference` and `isSimilar` carry comparison
logic. Its name collides with the unrelated `util.ergebnis.SchwimmerInfo`.

## Done when

Every class in `util` is classified — model logic (scoring, ranking, comparisons), a data class, a general utility, or
something that belongs in another module — the result is written down as a rule in *Packages in jauswertung-data*,
and the misplaced classes have their own chores.
