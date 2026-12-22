# Model typing is erased

## Finding

- 457 `@SuppressWarnings` with `rawtypes`/`unchecked` in 183 main files.
- `SessionPlugin.getWettkampf()` (and `WettkampfSession.getWettkampf()`) is `<T extends ASchwimmer> AWettkampf<T>`
  with an unchecked cast, so the caller picks `T`; 166 `instanceof`/`isEinzel()` branches in 68 files.
- Settings live in `AWettkampf`'s `Hashtable<String,Object> properties` (59 keys in `PropertyConstants`, about 300
  accesses in 50 files).

The compiler cannot catch an individual/team mix-up or a property read with the wrong type.

Found by the architecture review of 2026-12-18.

## Suggested approach

Typed property keys (`Property<T>` constants wrapping the existing string keys, no file format change);
`SessionPlugin` accessors for `EinzelWettkampf`/`MannschaftWettkampf` instead of the unchecked generic. Step by step.

## Done when

Properties are read through typed keys and `getWettkampf()` has no caller-chosen type parameter.
