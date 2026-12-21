# UltimateAdvancementAPI for HG-PvP: Paper 26.4.1

This is a dedicated build of the plugin from source for **Paper 26.4.1 build 81, Java 25**.
It does not replace the upstream multi-version Maven build. That reactor still
needs the historical Spigot server adapters (starting with Spigot 1.15.2).

From this directory, with Java 25:

```sh
GRADLE_USER_HOME="$(mktemp -d)" ./gradlew --no-daemon clean build
```

Deployable output: `build/libs/UltimateAdvancementAPI-Plugin-2.8.3-paper-26.4.1.jar`.
The other JAR is unshaded and is not the deployable plugin.

- The Gradle wrapper pins and verifies Gradle 9.4.1. Paperweight uses the
  official `26.4.1.build.81-alpha` development bundle. Nothing is taken from
  an existing plugin JAR, Maven local, or a rebuilt Spigot dependency.
- Includes the public API, player and progression lifecycle fixes, the
  26.4 NMS adapter and the same dependency relocations as the Maven plugin.
  The artifact is Mojang-mapped.
- The auxiliary CommandAPI admin commands are not available with the
  current CommandAPI version on 26.4.1. The advancement API itself does
  not depend on these commands. The upstream multi-version source is kept.
- Unit tests cover the original NMS-common, Common and Commands-common
  suites. The fixtures mock Bukkit services and the item icon where a live
  Paper registry is not available; the real item and network path is covered
  by the smoke check below.

## Smoke check

`smoke/UaaSmoke.java` and `smoke/plugin.yml` form a small companion plugin
for a disposable Paper 26.4.1 instance (not an HG-PvP backend). Compile the
companion against the shaded plugin and the matching Paper API, package it
with its `plugin.yml`, then install both JARs on the local server. On a
client join, the companion waits for the user to load, adds an advancement
tab using a real stone icon, grants its root and checks the granted state.
Look for `UAA_SMOKE_REGISTERED` and `UAA_SMOKE_JOIN_SHOW_GRANT_OK`. The client
should also receive completed progress for `uaasmoke:root`.
