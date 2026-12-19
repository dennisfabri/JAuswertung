# The domain model is also the file format and the undo snapshot

## Finding

The `daten` classes carry three contracts at once: domain model, `.wk` file format (XStream) and undo snapshot (deep
copy). This is a documented decision and right for this product; a separate persistence model for about 90 classes would
be a long migration with compatibility risk and no user-visible gain. The cost should be contained, though:

- field types and names are format (`LinkedList`/`Hashtable` frozen);
- view state (`Filter[]`, `filterindex`) and derived caches live in `AWettkampf`;
- DOM-level `migratorN` statics sit in domain classes;
- every modelling improvement has to avoid persisted fields.

Found by the overall architecture review of 2026-12-19; see [docs/architecture/README.md](../architecture/README.md) (A5).

## Suggested approach

- Treat `daten.*` as the persisted model with a frozen shape; put new behaviour beside it (services, see
  [domain-services.md](domain-services.md)), not into it.
- Make the shape visible: the full-model round trip ([full-model-round-trip.md](full-model-round-trip.md)) plus a
  golden-XML snapshot of `VollstaendigesModell`, so any format change shows up as a diff.
- Use explicitly versioned DTOs only for new aggregates whose shape is expected to change (for example a future
  rule-set configuration). No full DTO split.

## Done when

A golden-XML test guards the file shape, and new behaviour is added outside the persisted classes.
