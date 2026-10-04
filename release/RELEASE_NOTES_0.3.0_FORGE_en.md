# EMI Highlights Plus 0.3.0 — Forge Release Notes

- Release type: Stable
- Status: Release candidate; residual-risk approval and final C3 checks are pending.
- Release date: Not published; set on publication
- Previous version: 0.2.1 (NeoForge 1.21.1; a different loader build)

## Overview

This release brings EMI Recipe Tree / Crafting Mode required-material highlights to Sophisticated Storage / Backpacks, ProjectE Table / Tablet, AE2 Terminal / Wireless Terminal, and Refined Storage Crafting Grid / Wireless Grid screens on Minecraft 1.20.1 with Forge.

## Highlights

- Required materials are highlighted in cyan in supported Sophisticated Storage / Backpacks, ProjectE Table / Tablet, AE2 Terminal / Wireless Terminal, and Refined Storage Crafting Grid / Wireless Grid screens.
- Items displayed in the storage screen are not counted as player inventory.

## Supported Environment

- Minecraft: 1.20.1
- Loader: Forge 47.4.0 (verified; metadata accepts 47.4.0 and newer)
- Java: 17
- Side: Client only
- Tested environment: Minecraft 1.20.1, Forge 47.4.0, Java 17, EMI 1.1.24, with Sophisticated Storage / Backpacks
- Additional accepted integrations: ProjectE PE1.0.1, AE2 15.4.9, Refined Storage 1.12.4.

## Dependencies

- Required: EMI 1.1.24 or newer (client)
- Optional: Sophisticated Core with Storage / Backpacks, ProjectE PE1.0.1, AE2 15.4.9, and Refined Storage 1.12.4. Install only the integrations you use; other versions of the latter three are outside the fixed-version integration contract.

## Who Should Update

Use this file only for Minecraft 1.20.1 with Forge. Existing users of the NeoForge 1.21.1 build should continue using the NeoForge file for that profile.

## Installation and Update

1. Install the required EMI version in a Minecraft 1.20.1 Forge client profile.
2. Add only the optional Mods whose supported screens you use.
3. Place `emi_highlights_plus-forge-1.20.1-0.3.0.jar` in the client profile's `mods` folder. Do not install it on a dedicated server.
4. Enable EMI Crafting Mode for a recipe, then open a supported screen.

## Breaking Changes and Migration

This is the first Forge release. The client config includes per-integration switches for Sophisticated, ProjectE, AE2, and Refined Storage. No world-data migration is required.

## Known Issues

- Project Expansion is not integrated. See Known Issues for the intermittent Zeta startup incident; its relationship to this Mod remains undetermined.
- Dedicated-server installation and operation are unsupported and untested.
- Only the environment listed above has been verified; see [Known Issues](KNOWN_ISSUES_FORGE_1.20.1_en.md).

## Download and Support

- Download: Pending publication approval
- Issues and support: https://github.com/CIRCLESTAR0523/emi-highlights-plus/issues
- Artifact: `emi_highlights_plus-forge-1.20.1-0.3.0.jar`
- Size: 77,234 bytes
- SHA-256: `3FF33EBB11CA36C7C84A630302EC2B9ED7EFE88629DD5DD21D638C786F20AC02`

## Acknowledgements

EMI Highlights Plus is an unofficial EMI add-on and is not affiliated with or endorsed by Mojang or Microsoft.
