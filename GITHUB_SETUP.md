# Publishing to GitHub

This directory is the ready-to-publish source tree (no `.git` folder is included).
It builds into `NTM-Space-1.12.2-0.1.0-beta.jar` and requires the HBM Extended runtime jar, which is
intentionally not committed.

## 1. Create the repository

Create an empty repository on GitHub (no README, no .gitignore), then from this folder:

```powershell
git init -b main
git add .
git commit -m "NTM:Space-Extended Edition 0.1.0-beta"
git remote add origin https://github.com/Nickel28-a/NTM-Space-Extended-Edition.git
git push -u origin main
```

If Git is not installed, upload the contents of
`space_ext/release/NTM-Space-Extended-source-0.1.0-beta.zip` through the GitHub web interface
("Add file -> Upload files", then commit).

## 2. Before building from a fresh clone

Provide the HBM Extended runtime jar in `libs/`:

```text
libs/_NTM-Extended-1.12.2-3.0.3.jar
```

or pass it explicitly:

```powershell
.\gradlew.bat build -PntmRuntimeJar="C:\path\to\_NTM-Extended-1.12.2-3.0.3.jar"
```

The normal jar appears in `build/libs/NTM-Space-1.12.2-0.1.0-beta.jar`. No post-processing step is
needed: the compatibility bridges are part of the sources.

## 3. Publish the release

- Tag: `v0.1.0-beta`, title: `NTM:Space-Extended Edition 0.1.0-beta`.
- Mark it as a **pre-release** (early beta).
- Attach `NTM-Space-1.12.2-0.1.0-beta.jar` and `SHA256SUMS.txt` from `space_ext/release/`.
- Paste the contents of `RELEASE_NOTES.md` as the release body.
- CurseForge: the same jar, with the changelog from `CHANGELOG.md`.

## 4. GitHub Actions

The workflows in `.github/workflows` are **manual-only** (`workflow_dispatch`) because the build needs
the external HBM Extended jar (about 60 MB, not committable). To use them, provide the jar in the
runner environment (for example, download it in a step before `./gradlew build`) or keep using the
local build + manual upload flow described above.
