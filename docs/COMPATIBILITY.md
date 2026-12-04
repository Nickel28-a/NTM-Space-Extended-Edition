# Compatibility layer

This document lists what the port had to replace to run on **HBM's NTM: Extended Edition 3.x**.
It is meant for maintenance: if an upstream update changes one of these signatures, this is the list
of places to look at.

## Why there is a compatibility jar

`libs/ce-compat.jar` contains a small set of NTM:CE classes that Extended no longer ships
(`com.hbm.inventory.fluid.*`, `com.hbm.inventory.recipes.loader.*`, `com.hbm.api.*`,
`com.hbm.uninos.*`, GUI helpers, ...). The addon's own sources and the vendored compatibility classes
are compiled against them, so the missing pieces are bundled instead of being reimplemented.

The jar must not be replaced by the CE dev jar at runtime — it only contains what Extended lacks.

## API replacements

| NTM:CE API | Extended 3.x | How it is handled |
|---|---|---|
| `ILookOverlay.printHook(Pre, World, BlockPos)` | `printHook(Pre, World, int, int, int)` | Both overloads are implemented in the 27 affected blocks/entities; call sites go through `LookOverlayCompat` |
| `IControlReceiver.receiveControl(...)` | `receiveControl(NBTTagCompound)` | Launch pad/rocket control writes a compound |
| `ItemMissile.PartSize.radius` | enum only | `PartSizeCompat.radius(...)` resolves by enum name |
| `ItemStamp.StampType` | `PressRecipes.PressType` | `SpacePress` maps by constant name |
| `UpgradeManagerNT` | `UpgradeManager` (`eval` instead of `checkSlots`) | `UpgradeCompat` (reflection) |
| `EnumUtil.grabEnumSafely(Enum[], int)` | `grabEnumSafely(Class, int)` | `EnumCompat.grab(...)` |
| `ChunkRadiationManager.proxy.incrementRad(...)` | `RadiationSystemNT.incrementRad(...)` | stub class forwarding the call |
| `FluidNTM` | removed | minimal Forge `Fluid` subclass with the same constructor |
| `ItemPool` / `WeightedRandomChestContentFrom1710` | removed loot pools | compatibility stub (unused by gameplay code) |
| `Com.hbm.sound.AudioWrapperClient` | reworked | own `AudioDynamicEntity` + `AudioWrapperClientSpace` |
| `FluidContainerRegistry`, `BiomeGenCraterBase`, `BedrockOre`, `ParticleCreators` | removed | `HbmCompat`, `BiomeCompat`, `BedrockOreCompat`, `ParticleCompat` |
| CE recipe maps keyed by `AStack`/`FluidType` | Forge fluids + `ComparableStack` | dedicated bridges per machine (see below) |

## Recipe registries

Extended replaced the CE recipe framework (`com.hbm.inventory.recipes.*`) with its own classes.
Each machine is bridged separately; all of them are registered from `SpaceMain.postInit` because
Extended fills its registries later than CE did.

| Registry | Bridge | Notes |
|---|---|---|
| Assembler | `SpaceAssembly` | 425 recipes total after registration |
| Chemical plant | `SpaceChemplant` | 25 addon recipes, named `chem.*` |
| Mixer | `SpaceMixer` | keyed by output fluid |
| Liquefaction | `SpaceLiquefaction` | `Object -> FluidStack` |
| Vacuum refinery | `SpaceRefinery` | moved to `VacuumDistillRecipes` |
| Centrifuge | `SpaceCentrifuge` | ore-dict keys expanded to `ComparableStack` (JEI casts keys) |
| Press | `SpacePress` | `StampType` -> `PressType` by name |
| Arc welder | `SpaceArcWelder` | same recipe shape, different package |
| Shredder | `SpaceShredder` | `Item`/`Block`/`ItemStack` inputs accepted |
| SILEX | `SpaceSilex` | int wavelength -> `EnumWavelengths` |
| Soldering | `SpaceSoldering` | recipes + ingredient caches committed at once |
| Crystallizer | `SpaceCrystallizer` | null acid replaced by 0 mB (JEI dereferences it) |
| Hydrotreating / reforming | `SpaceFluidChain` | `Triplet<FluidStack>` with Forge keys |
| Cracking | `SpaceFluidChain` | `CrackRecipes.makeRecipe` |
| Solidification | `SpaceSolidification` | writes `SolidificationRecipes.recipes` directly |
| Crucible | `SpaceCrucible` | ids from 1000, Extended has no `INSTANCE` |
| Hadron collider | `SpaceHadron` | same constructor, private list |
| Cyclotron | `SpaceCyclotron` | recipe copied into all five particle tables |
| Anvil | `SpaceAnvilRecipes` | construction recipes only |

## Fluids

Extended only registers Forge fluids for its own types. The addon ships many more (`COPPERSULFATE`,
`VINYL`, `AMMONIA`, bromides, planetary gases, ...), so `SpaceFluids` creates a Forge fluid on demand
and registers it into `FluidRegistry`. The generated `Fluid` uses the `hbmfluid.*` translation keys and
a tinted water texture, which keeps JEI, tanks, barrels and tooltips working.

Fluid-driven machines (liquefaction, refinery, hydrotreating, reforming, cracking, mixer,
solidification, crystallizer) convert `FluidType` to the Forge fluid through `FluidConvert`.

## Intentionally dropped content

These machines do not exist in Extended, so their recipes and blocks are skipped instead of crashing:

- PUREX, blast furnace (replaced by the steel furnace, which works on `Mats`), rotary furnace,
  pyro oven, electrolyser, magic recipes.
- CE flower system (`PlantEnums`) — the addon's flowers require the old block system.
- CE bedrock-ore item system (`ItemBedrockOreNew`) — mixture of `MixinConfigPlugin` filtering and
  version guards.
- RBMK outgasser recipes (Extended ships an unrelated RBMK-only machine).

## Verifying a port

`tools/CompatReport.java` scans a built jar and prints every `com.hbm.*` reference that neither the
addon nor the installed Extended jar provides. Run it with ASM on the classpath:

```bash
javac -cp asm-9.3.jar -d tools tools/CompatReport.java
java -cp "tools;asm-9.3.jar" CompatReport build/libs/NTM-Space-1.12.2-<ver>.jar \
     libs/_NTM-Extended-1.12.2-3.0.3.jar path/to/ntm-ce-dev.jar
```

The remaining references are dead code paths (mixins that are filtered out, unregistered siege
entities, unused compatibility stubs). If a new entry appears near gameplay code, treat it as a bug.
