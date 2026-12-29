# Lapis Enchanting

A small Minecraft Forge mod for **Minecraft 26.2 / Forge 65.1.10**.

## Planned gameplay changes

- Lapis lazuli ore drops exactly **1 lapis lazuli**, regardless of Fortune.
- The enchanting table accepts **lapis blocks** as its lapis payment item instead of lapis lazuli.
- The rest of vanilla enchanting (levels, enchantment choices, bookshelves) stays unchanged.

## Build

Requires Java 25 and Gradle. Run:

```bash
gradle build
```

The JAR is written to `build/libs/`. GitHub Actions builds it automatically on pushes and pull requests; download the `lapis-enchanting-forge-26.2` artifact from the Actions run.

> Gameplay hooks are not yet implemented in this initial project scaffold. The build workflow is configured; the mod is not ready to install until those hooks are added and the build is verified.
