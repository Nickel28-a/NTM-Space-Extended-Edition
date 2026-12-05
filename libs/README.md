# Build dependencies - NOT Minecraft installation files

This folder is used **only when building the addon from source**. Nothing here goes into Minecraft.

- Players install **one file**: `NTM-Space-1.12.2-<version>.jar` from the
  [Releases page](https://github.com/Nickel28-a/NTM-Space-Extended-Edition/releases) - it goes into
  `.minecraft/mods` together with HBM's NTM Extended Edition. Do **not** copy this `libs/` folder
  anywhere.
- Developers keep these jars here so Gradle can compile the project.

## What is in this folder

| File | Purpose |
|---|---|
| `ce-compat.jar` | NTM:CE classes that Extended no longer ships (compile-time compatibility layer) |
| `jei_1.12.2-4.16.1.301.jar` | JEI API used by the recipe integration |
| `jvmdowngrader-java-api-...jar` | Java 8 downgrader API used by the build |
| `legacy_completion-0.1.5.jar` | Auxiliary build dependency |
| `_NTM-Extended-1.12.2-3.0.3.jar` | **You must add it yourself** - the HBM Extended runtime jar |

## Required manual step before building

Put the HBM Extended runtime jar in this folder:

```text
_NTM-Extended-1.12.2-3.0.3.jar
```

It is about 60 MB and intentionally ignored by Git (external mod dependency), so a fresh clone does
not contain it. Alternatively point Gradle at it:

```powershell
.\gradlew.bat build -PntmRuntimeJar="C:\path\to\_NTM-Extended-1.12.2-3.0.3.jar"
```
