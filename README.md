# NTM:Space-Extended Edition

[![Release](https://img.shields.io/github/v/release/Nickel28-a/NTM-Space-Extended-Edition?include_prereleases&label=release)](https://github.com/Nickel28-a/NTM-Space-Extended-Edition/releases)
[![License: GPL v3](https://img.shields.io/badge/license-GPLv3-blue)](LICENSE)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.12.2-green)](#)
[![Forge](https://img.shields.io/badge/Forge-14.23.5.2860-orange)](#)

> **Status: early beta (0.1.0-beta).** The port is playable and the content works, but polish and
> balance are still in progress. Please report crashes with the crash report attached.

## Download

Grab the latest jar from the [Releases page](https://github.com/Nickel28-a/NTM-Space-Extended-Edition/releases).
The release jars are **not** built by CI (the HBM Extended runtime is an external 60 MB dependency that
is not committed), so always download the attached `NTM-Space-1.12.2-<version>.jar` instead of the
auto-generated "Source code" archives.

A port of **NTM: Space** (the space addon for HBM's Nuclear Tech) to the **HBM's Nuclear Tech:
Extended Edition 3.x** API for Minecraft 1.12.2.

The original addon was written against NTM: Community Edition. Extended Edition reworked large parts
of the mod (recipes, fluids, radiation, upgrades, GUI hooks), so this branch replaces every removed API
with a compatibility layer and re-registers all addon content natively for Extended.

- Minecraft **1.12.2**, Forge **14.23.5.2860**
- Requires **HBM's Nuclear Tech — Extended Edition 3.0.3** (`hbm`)
- Recommended: **JEI** (all addon recipes are integrated), **MixinBooter** (already required by Extended)

## What works

- **Space travel** — rockets, launch pads, orbital station, flight to the Moon/Duna/Ike/Dres and back,
  launch control block, rideable rocket and drop pod.
- **All space dimensions** — terrain, ores, caves, atmosphere and weather (dust storms), skyboxes.
- **Life support** — oxygen/PLSS, pressure suits, atmosphere scanner, air pumps and scrubbers,
  sealed rooms, atmosphere tower and vent.
- **Machines** — drives/signal processor, drive processor, vacuum circuit solderer, xenon thruster,
  dish controller, transporter, cryodistillator, and the shared NTM machines that accept addon
  recipes.
- **Recipes** — 16 registries are ported and visible in JEI: crafting table, assembler (425), chemical
  plant (25), mixer, liquefaction, fractional distillation, centrifuge, press, arc welder, shredder,
  SILEX, soldering, crystallizer, hydrotreating/reforming/cracking, solidification + vacuum refinery,
  crucible, hadron collider, cyclotron, anvil.
- **Fluids** — every addon fluid type is registered as a Forge fluid (with `hbmfluid.*` translations),
  containers and HBM barrels/tanks work with them, fluid tooltips and JEI fluid pages are intact.
- **Radiation, upgrades, hazard system** — routed to the Extended implementations.

## Requirements

| Component | Version |
|---|---|
| Minecraft | 1.12.2 |
| Forge | 14.23.5.2860 (any 1.12.2 build) |
| HBM's NTM — Extended Edition | **3.0.3** (`_NTM-Extended-1.12.2-3.x.jar`) |
| MixinBooter | 11.x (bundled with Extended installs) |
| Java (runtime) | 8 |
| JEI | optional, recommended |

## Installation

> For **players**: the only file you need is the release jar. The `libs/` folder in this repository
> contains build-time dependencies for compiling the mod - do not copy it into Minecraft.

1. Install Minecraft Forge 1.12.2 and **HBM's NTM Extended Edition 3.0.3**.
2. Drop `NTM-Space-1.12.2-0.1.0-beta.jar` into the `mods` folder.
3. Optionally install JEI and MixinBooter if they are not already present.
4. The addon works on dedicated servers — install it on both sides with the same version.

The addon refuses to start without Extended 3.x: it is not compatible with NTM:CE or plain HBM 1.12.

## Building from source

The HBM Extended runtime jar is an external dependency and is **not** committed to this repository.

```text
libs/_NTM-Extended-1.12.2-3.0.3.jar
```

or pass a path explicitly:

```powershell
.\gradlew.bat build -PntmRuntimeJar="C:\path\to\_NTM-Extended-1.12.2-3.0.3.jar"
```

Then:

```powershell
.\gradlew.bat build
```

The mod jar is produced at `build/libs/NTM-Space-1.12.2-<version>.jar`. Do not ship the `-dev` or
`-sources` artifacts.

Build requirements: a JDK 25 toolchain for Gradle (the build targets Java 8 bytecode through
JvmDowngrader), network access for the RetroFuturaGradle/Forge setup, and the Extended jar above.
No manual post-processing of the jar is needed — the compatibility bridges are part of the sources.

## Compatibility notes

Extended removed or renamed a number of CE APIs. Everything the addon needs is handled inside this
repository, including:

- `ILookOverlay.printHook` — both the CE `BlockPos` and the Extended `x/y/z` signatures are provided.
- Forge fluid API instead of the old `FluidType`-based handlers; missing addon fluids are registered
  on demand.
- `IControlReceiver`, `UpgradeManager`, `RadiationSystemNT`, `SerializableRecipe` and the
  recipe registries (assembler, chemical plant, centrifuge, press, welder, soldering, SILEX,
  crystallizer, hydrotreating/reforming/cracking, solidification, vacuum refinery, crucible, hadron,
  cyclotron, anvil).
- Recipe keys are normalised to `ComparableStack`/Forge fluids where Extended's JEI iterators assume
  it, so no JEI category can fail to register.

A detailed list of ported APIs, stubs and intentionally dropped features lives in
[`docs/COMPATIBILITY.md`](docs/COMPATIBILITY.md).

## Known limitations

- **Removed in Extended, therefore absent here:** PUREX, blast furnace, rotary furnace, pyro oven,
  electrolyser, magic recipes, the CE flower system and the old bedrock-ore item system. Content that
  depended on them is skipped instead of crashing.
- **Visual:** while riding a rocket, the rocket model can briefly disappear at certain camera angles.
  Cosmetic only; under investigation.
- Space ores use the Extended drop items (sulfur, niter, fluorite, rare earth chunk, cobalt powder,
  mercury nugget, diamond) instead of the old CE chunk items.

## Credits

- **HBMMods / The Bobcat** — HBM's Nuclear Tech Mod, original creator.
- **Mellow, JameH2** — authors of the 1.7.10 space fork.
- **Th3_Sl1ze, Movblock** — authors of the 1.12.2 NTM: Space addon.
- **NTM: Extended Edition team** — the Extended Edition runtime this port targets.
- **MixinBooter** — mixin loader used by the addon.

## License

GNU General Public License v3.0 — see [`LICENSE`](LICENSE) and [`LICENSE.LESSER`](LICENSE.LESSER).
The addon is a derivative work of HBM's Nuclear Tech and NTM: Space and keeps their license.
