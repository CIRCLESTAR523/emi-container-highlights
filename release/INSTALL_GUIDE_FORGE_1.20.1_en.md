# EMI Highlights Plus — Forge 1.20.1 Installation Guide

## Supported environment

- Minecraft Java Edition 1.20.1
- Minecraft Forge 47.4.0 (the version verified for this release)
- Java 17
- EMI 1.1.24 (required on the client)
- To use Sophisticated storage screens: Sophisticated Core and the corresponding Sophisticated Storage or Backpacks Mod
- File name: `emi_highlights_plus-forge-1.20.1-0.3.0.jar`

This release is for Minecraft clients. Dedicated-server installation and operation are unsupported and untested. Do not treat other Forge versions or Mod combinations as verified.

## Installation

1. Open a Minecraft 1.20.1 / Forge client profile in your launcher.
2. Install EMI in that same client profile.
3. To use Sophisticated screens, also install Sophisticated Core and the relevant Sophisticated Storage or Backpacks Mod. These are not required dependencies for the Mod as a whole.
4. Place the release JAR in that profile's `mods` folder and launch the game. Do not install a JAR built for another loader or keep duplicate copies of this Mod.

Enable EMI Crafting Mode for a recipe, then open a supported Sophisticated Storage or Backpacks screen. Missing recipe materials are highlighted in cyan. Items merely shown in the storage screen are not counted as items in the player's inventory.

## Configuration

The first launch creates `config/emi_highlights_plus-client.toml`.

- `[client] enabled = true`: enables this Mod's highlights (default). Setting it to `false` disables this Mod's highlights for every slot in its supported screens.
- `sophisticatedStorageEnabled`: toggles the Sophisticated Storage adapter.
- `sophisticatedBackpacksEnabled`: toggles the Sophisticated Backpacks adapter.

## Scope and limitations

This build also integrates with ProjectE PE1.0.1, AE2 15.4.9, and Refined Storage 1.12.4. All target Mods are optional; Project Expansion is not included. Do not install it on a dedicated server. See [Known Issues](KNOWN_ISSUES_FORGE_1.20.1_en.md) for current limitations.

Fixed optional integration versions: ProjectE PE1.0.1, AE2 15.4.9, Refined Storage 1.12.4. Use `projectEEnabled`, `ae2Enabled`, and `refinedStorageEnabled` to toggle them individually. Close Minecraft before installing, updating, or removing the JAR. When updating, remove the old JAR and keep only one copy of this Mod. Removal requires no world-data migration. Downgrades have not been verified.
