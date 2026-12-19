# Import and export form a content-by-format matrix

## Finding

`IExporter` has 14 content methods implemented by 9 exporters, `IImporter` 9 methods by 4 importers; each answers
`isSupported(type)` for the cells it implements. Registries are static singletons. Import reading, validation and
applying to the model are fused in `ImportUtils` (2,442 lines) and `ImportManager`. A new content type (for example a
per-round finals qualification list) touches every exporter; a new format implements or stubs 14 methods; import
validation has no single place.

Found by the overall architecture review of 2026-12-19; see [docs/architecture/README.md](../architecture/README.md) (A8).

## Suggested approach

After the first report model exists ([export-without-swing-tables.md](export-without-swing-tables.md)): content
providers produce report models, format writers render any tabular report. Imports: format readers produce neutral rows,
a per-content mapper and validator produces a change set, one applier mutates through the use-case services
([application-layer.md](application-layer.md)).

## Done when

A new export format is one writer class and a new content type one provider; imports apply through one validated path.
