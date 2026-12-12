# Vantage Client

A Minecraft PvP client for Fabric, covering **Minecraft 1.21 through 26.3** from one codebase.
It focuses on legit features: HUD info, quality of life and performance.

## What's in it (v0.1)

This first version is the client's interface only. Gameplay modules come next.

- **Main menu**: a custom title screen over the vanilla panorama (Singleplayer, Multiplayer, Options, Vantage Settings, Quit). Turn it off in Client Settings, or use the Vanilla Menu button.
- **Click GUI** (Right Shift in game): categories on the left, module cards with animated switches on the right. Cards expand to show settings: toggles, sliders, mode pickers and colour pickers.
- **HUD system and editor**: HUD elements are positioned relative to screen size, and the editor lets you drag them with snapping to edges, the centre and each other.
- **Client Settings**: accent colour, theme (Dark, Midnight, Light), HUD background opacity, snapping and the custom menu toggle.
- **Watermark**: the Vantage logo on the HUD, so the editor has something to move.

Everything is saved to `config/vantage.json`.

### Adding a module

```java
public final class MyModule extends Module {
    private final BooleanSetting option = add(new BooleanSetting("option", "Some Option", true));

    public MyModule() {
        super("my_module", "My Module", "What it does.", Category.PLAYER, false);
    }

    @Override public void onTick() { /* runs every tick while enabled */ }
}
```

Register it in `ModuleManager`'s constructor and it appears in the click GUI with its settings.
For on-screen elements extend `HudModule` instead and implement `width()`, `height()` and `draw(...)`.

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

Every push builds each version as its own job on GitHub Actions, and each one has its own download
(`vantage-client-mc<version>`) under Artifacts on the run page.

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
  module/                 Module, HudModule, ModuleManager, ClientSettings, WatermarkHud
  setting/                Boolean, Number, Mode and Color settings
  gui/VScreen.java        base screen: one set of render/input hooks for every version
  gui/screen/             title screen, click GUI, HUD editor
  gui/widget/             buttons and switches
  ui/                     theme colours and animation helper
  config/                 save/load to config/vantage.json
  mixin/                  swaps in the custom title screen
  platform/               version-specific glue (drawing, HUD hook, key bindings, ids)
versions/<mc>/gradle.properties   per-version settings
```
