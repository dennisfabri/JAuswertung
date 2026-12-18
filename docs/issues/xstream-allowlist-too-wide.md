# The XStream allowlist is wider than the model needs

## Problem

`IOUtils.setupPermissions` starts from `NoTypePermission.NONE` but then allows `java.lang.*`, `java.util.*` and
every `Collection` subtype (`allowTypeHierarchy(Collection.class)`). `FetchPlugin` deserializes a `.wk` downloaded
over plain HTTP from a host the user types in, and `.wk` files are exchanged between clubs. No concrete exploit is
known; this is hardening of the paths where model data comes from outside.

Found by the architecture review of 2026-12-18.

## Proposal

Replace the wildcards with the concrete JDK types that occur in the model; `CompatibilityTest` and the round trip of
`docs/chores/full-model-round-trip.md` show what is missing.

## Acceptance criteria

- No package wildcard of `java.*` in the allowlist; all fixtures still load.
