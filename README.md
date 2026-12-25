# SugarSky — Fabric 26.2

Client-side Hypixel SkyBlock presentation/QoL starter with a pastel HUD.

## Features in this source build
- Four pastel themes: Rose Quartz, Cotton Candy, Lavender and Mint.
- Compact purse display when purse/coin text is visible to the client.
- Dungeon score counter when matching score text is received.
- Session RNG-drop and skill-level-up counters from matching chat/game messages.
- Cute notification cards for detected level-ups, rare drops and combat messages.
- Soft vanilla experience-orb sound for detected events.
- HUD and tracker toggles.
- Persistent JSON configuration at `.minecraft/config/sugarsky.json`.

## Keybinds
- `K`: toggle SugarSky HUD.
- `J`: cycle pastel theme.
- Tracker toggle: unbound by default; assign in Options → Controls → SugarSky.

## Automatic JAR build
The GitHub Actions workflow builds the mod on every push to `main` and can also be started manually. Open the repository's **Actions** tab, select **Build SugarSky**, and download the `SugarSky-jar` artifact from a successful run.

The build uses JDK 25. For a local build, use a Gradle version compatible with the selected Fabric Loom release and run:

```bash
gradle build
```

The mod JAR is written to `build/libs/`. Install it in `.minecraft/mods` together with Fabric API for the exact Minecraft 26.2 version.

## Important implementation notes
This is a starter source project; Minecraft/Fabric 26.2 APIs are moving targets. The first Actions build will verify whether the pinned Loom, loader and Fabric API versions are compatible. If the build fails, check the Actions log and update `gradle.properties` to the matching versions published by Fabric.

Hypixel does not provide a stable public client API for every requested statistic. Purse, score, rarity and skill-up detection here use visible message parsing, so patterns may need adjustment for server wording, language, chat settings or future Hypixel changes.

This starter does not yet implement true world-space floating damage numbers, exact skill XP progress, dungeon score breakdowns, item-specific RNG attribution, imported custom audio, or a full draggable settings GUI. Those require additional verified 26.2 rendering hooks, server message formats and assets. No packet spoofing, gameplay automation or server-side manipulation is included.
