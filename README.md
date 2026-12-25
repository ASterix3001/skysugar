# Pastel Sky (Fabric, Minecraft 26.2)

Cosmetic and HUD features for Hypixel SkyBlock. Client-side only. It reads chat, the sidebar
and the tab list, and changes how things look. It never clicks, moves or sends anything for you.

**Status: not yet compiled or tested in game.** See "If the build fails".

## Get the jar

### Cloud build (nothing to install)
1. Make a new GitHub repository.
2. Upload everything in this folder. Make sure `.github/workflows/build.yml` goes too: drag-and-drop
   can skip folders starting with a dot. If it did, use "Add file > Create new file", name it
   `.github/workflows/build.yml` and paste the contents in.
3. Open the Actions tab, wait for "build" to finish, download `pastelsky-jar` and unzip it.

### Local build
Install JDK 25, then run `gradlew.bat build` (Windows) or `./gradlew build` (Mac, Linux).
The jar lands in `build/libs/`.

## Install
Fabric Loader 0.19.3+ for 26.2, then put Fabric API and the Pastel Sky jar in `.minecraft/mods`.

## Commands
| Command | Does |
|---|---|
| `/pastel` | Settings: toggles, themes, volume, move HUD |
| `/pastel test` | Preview the level-up animation and sound (works anywhere) |
| `/pastel damage ffb3c7 a0e7ff` | Set damage number palette |
| `/pastel rarity ffd59e LEGENDARY` | Set one rarity color |
| `/pastel drops` / `drops reset` | List or clear tracked drops |
| `/pastel mimic` | Mark the mimic as killed for the score estimate |

## Limits
- Dungeon score is an estimate: it assumes the boss dies, approximates the speed score on slow runs,
  and counts unfinished puzzles as failed, so it starts low and climbs.
- The drop tracker counts drop messages from chat, not chest rewards or RNG Meter progress.
- Damage numbers are matched by name. If Hypixel changes the format they stay vanilla.
- Other mods that restyle chat or tooltips may overlap. Turn that toggle off in `/pastel`.

## If the build fails
The code was written against published 26.2 docs without the game available. Copy the lines that
start with `error:` from the build log and paste them into the chat where you got this.

## Server rules
Hypixel does not approve any mod. Use mods at your own risk and check their current rules.
