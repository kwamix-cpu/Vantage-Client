# Vantage Client

A Minecraft PvP client for Fabric, covering **Minecraft 1.21 through 26.3** from one codebase.
It focuses on legit features: HUD info, quality of life and performance.

## Features (v0.1)

| Module | What it does | Default |
|---|---|---|
| FPS | Shows frames per second | On |
| CPS | Left and right clicks per second | On |
| Coordinates | Shows your block position | Off |
| Toggle Sprint | Always sprint | Off |

Press **Right Shift** in game to open the Vantage menu (rebindable in Controls).
Settings are saved to `config/vantage.json`.

## Supported versions

One jar is built per row. Each jar declares the Minecraft range it runs on.

| Build target | Runs on | Java |
|---|---|---|
| 1.21.1 | 1.21 to 1.21.1 | 21 |
| 1.21.4 | 1.21.2 to 1.21.4 | 21 |
| 1.21.5 | 1.21.5 | 21 |
| 1.21.8 | 1.21.6 to 1.21.8 | 21 |
| 1.21.10 | 1.21.9 to 1.21.10 | 21 |
| 1.21.11 | 1.21.11 | 21 |
| 26.1.2 | 26.1.x | 25 |
| 26.2 | 26.2 | 25 |
| 26.3 | 26.3 | 25 |

## Building

You need **JDK 25** installed (it can still build the Java 21 jars).

```sh
./gradlew build                     # build every version
./gradlew :1.21.8:build             # build one version
./gradlew :26.3:runClient           # launch a dev client
```

Jars land in `versions/<version>/build/libs/`.

## How multi-version works

The project uses [Stonecutter](https://stonecutter.kikugie.dev/). Code that differs between versions
is wrapped in comments like this, and Stonecutter switches which branch is active:

```java
//? if >=26.1 {
graphics.text(font, text, x, y, color, shadow);
//?} else {
/*graphics.drawString(font, text, x, y, color, shadow);
*///?}
```

The source as committed is set to 26.3. To edit another version in your IDE, run
`./gradlew "Set active project to 1.21.8"`, and switch back to 26.3 before committing.

All version-specific code lives in `com.kwamix.vantage.platform`, so modules stay version-agnostic.
Versions up to 1.21.11 use Mojang's official mappings, matching the names used by 26.1+.

## Layout

```
src/main/java/com/kwamix/vantage/
  VantageClient.java      entrypoint
  module/                 Module, HudModule, ModuleManager, Category
  module/modules/         the features
  config/                 save/load to config/vantage.json
  gui/                    the in-game menu
  platform/               version-specific glue (HUD, key bindings, ids)
versions/<mc>/gradle.properties   per-version settings
```
