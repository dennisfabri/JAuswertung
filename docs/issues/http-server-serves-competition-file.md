# The HTTP server serves the complete competition file without authentication

## Problem

`HttpServerPlugin` (`jauswertung-plugins-httpserver`) starts an Apache HttpCore server on the configured port (default
80, preference `HttpServerPort`) without bind address, registers every local IP as virtual host and has neither
authentication nor TLS. `DataProvider` serves `/wettkampf.wk`, the complete competition (names, birth years, clubs),
and `/export/<format>/<type>` for every enabled export type.

On a venue's Wi-Fi anyone can download the personal data of all participants while the server is switched on. The
server is opt-in and `/wettkampf.wk` is used on purpose by `FetchPlugin` (`jauswertung`), which pulls a competition
from another JAuswertung over plain HTTP.

Found by the architecture review of 2026-12-18.

## Proposal

Needs a product decision first:

- Serve `/wettkampf.wk` (and registration exports) only after a separate opt-in, off by default.
- A shared token in the URL that `FetchPlugin` sends along.
- Let the user choose the network interface; serve only the result pages by default.

## Acceptance criteria

- With default settings the server does not hand out the `.wk` file or personal-data exports.
- `FetchPlugin` still works when the user enables it.
