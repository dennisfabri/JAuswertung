# SessionPluginAdapterTest depends on the user preferences and changes process-wide properties

## Problem

`SessionPluginAdapterTest` (`jauswertung-plugins-base`) creates the plugin with `new SessionPlugin()`. The
constructor reads the preference `SingleCompetition` through `Utils.getPreferences()` (`SessionPlugin.java:43`),
so the test reads the real user preferences of the machine it runs on: with `SingleCompetition` set there, the
starting competition differs from the one the test expects. To create the plugin, `setUp` also changes the
process-wide properties `user.dir` and `java.io.tmpdir` (`SessionPluginAdapterTest.java:52-68`); this is safe only
while surefire runs the test classes one at a time.

Found in the review of the changes since `6f65bfa0`.

## Proposal

Isolate the preferences for the tests of the module (`-Djava.util.prefs.userRoot=<target dir>` in the surefire
configuration), or let a package-private constructor take the starting values. Keep the properties change as short
as it is, or replace it once the plugin no longer needs `user.dir` to be created.

## Acceptance criteria

- The test passes with `SingleCompetition` set in the user preferences and leaves them unread.
- `SessionPluginAdapterTest` stays green.
