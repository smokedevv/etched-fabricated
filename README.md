# Etched (Unofficial Fabric 1.21.1 Port)

An **unofficial Fabric 1.21.1 port** of [Etched](https://github.com/jacksonhardaway/etched) (`5.1.0`, originally built for NeoForge 1.21.1 by Moonflower Studio / Ocelot / Jackson), ported to Fabric by **smokedev1**.

> **Disclaimer:** This is an **unofficial community port** and is not affiliated with or endorsed by Moonflower Studio. Please report any issues with this Fabric port on this repository's issue tracker rather than the upstream NeoForge repository:
> - **Repository & Homepage:** https://github.com/smokedevv/etched-fabricated
> - **Issue Tracker:** https://github.com/smokedevv/etched-fabricated/issues

---

## Requirements
- **Minecraft:** `1.21.1`
- **Mod Loader:** Fabric Loader `>= 0.20.1`
- **Dependencies:** [Fabric API](https://modrinth.com/mod/fabric-api) (`0.116.18+1.21.1` or compatible `1.21.1` build)
- **Java:** Java `21`

*(JLayer `1.0.3` for MP3 decoding is bundled inside the mod JAR via Jar-in-Jar.)*

---

## Features (1:1 Behavioral Parity with Etched 5.1.0)
- **Etching Table:** Etch custom music discs from direct HTTP(S) audio URLs (**OGG**, **WAV**, **MP3**, **M3U**), **SoundCloud**, **Bandcamp**, or local `minecraft:` sound events, with 6 customizable disc label patterns and custom dye colors.
- **Music Labels & Blank Music Discs:** Editable artist/title labels, dyeable & mergeable two-tone labels, water cauldron color washing, and music disc cloning (`#c:music_discs`).
- **Album Jukebox:** 9-slot jukebox that plays discs and multi-track albums sequentially, with Previous/Next track controls, redstone pause, hopper & comparator support.
- **Radio & Portal Radio:** 16-direction rotatable radio supporting live audio streams & direct URLs, convertible to Portal Radio via Cake or throwing into a Nether Portal.
- **Boombox:** Portable music player with 3D in-hand / shoulder-mounted model (`F5`) and 2D GUI / ground / item-frame model, pause toggle (`Shift + Right-click`), ground playback, and optional menu mode.
- **Album Cover:** Holds up to 9 discs with dynamic artwork rendering from SoundCloud/Bandcamp and grindstone cover clearing.
- **Jukebox Minecart:** Placeable via hand or dispenser, activator-rail track restart, hopper support, and custom renderer.
- **Bard Villager:** Profession & POI tied to Note Blocks, `WorkAtNoteBlock` AI behavior, and all 5 trade tiers.

---

## Configuration
Because Fabric does not ship NeoForge's `ModConfigSpec`, Etched Fabric stores its configuration in JSON format with identical keys and default values:
- `config/etched-client.json`
  - `"Game Feel"`: `"Force Stereo"` (`false`), `"Smooth Parrot Animation"` (`true`)
- `config/etched-server.json`
  - `"Boombox"`: `"Use boombox menu"` (`false`)
  - `"Album Cover"`: `"Use album cover menu"` (`false`)

Server-side menu toggles are automatically synchronized to connecting clients on join.

---

## Known Limitations & Differences from Upstream
- **Sophisticated Core Integration:** Disabled in this release (`SOPHSTICATED_CORE_LOADED = false`) since there is no official Fabric port of Sophisticated Core.
- **Village Bard Houses:** Removed along with `StructureTemplatePoolAccessor` (in upstream MC 1.21.1 the `.nbt` files were stored under the legacy `structures/` directory instead of `structure/` and did not load in-game). The Bard villager, POI, Note Block workstation, and all 5 trade tiers remain completely intact.
- **SoundCloud Go+ / Geo-Restricted Tracks:** SoundCloud's API serves 30-second previews (`policy: "SNIP"`) for Go+ or regionally restricted tracks — this is identical to upstream Etched.

---

## Building from Source
Requires **JDK 21**:

```bash
./gradlew build
```

The built mod JAR will be output to `build/libs/etched-5.1.0+1.21.1-fabric.jar`.

---

## Credits & License
- **Original Authors:** Ocelot, Jackson, Farcr (Art), AstraZoey (Sound Design) — [jacksonhardaway/etched](https://github.com/jacksonhardaway/etched)
- **Unofficial Fabric 1.21.1 Port:** smokedev1
- **License:**
  - **Code:** Licensed under **GPL-3.0-only** (see [LICENSE](LICENSE)).
  - **Resources (`assets/` and `data/`):** **All Rights Reserved © 2021 Moonflower Studio**, redistributed unmodified from the upstream repository.
