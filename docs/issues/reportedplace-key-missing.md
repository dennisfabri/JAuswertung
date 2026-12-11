# Column selection shows the raw key "ReportedPlace"

The column-selection dialogs of `WeitermeldungPrinter` and `RegisteredTimesPrinter` add
`I18n.get("ReportedPlace")`, but `jauswertung.properties` has no such key (the column heading uses `ReportedRank` =
"Meldeplatz"). `I18n` falls back to the key, so the user sees "ReportedPlace" as the label of that checkbox.
Using `ReportedRank` fixes the label.
