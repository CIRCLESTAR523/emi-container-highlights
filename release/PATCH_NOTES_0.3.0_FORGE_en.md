# EMI Highlights Plus 0.3.0 Forge Patch Notes

- Release type: Stable (publication candidate; not yet published)
- Release date: Not published; set on publication
- Previous version: 0.2.1 (NeoForge 1.21.1; first Forge release)
- Supported Minecraft: 1.20.1
- Supported loader: Forge 47.4.0 (verified)
- Supported Java: 17

## Added

- `ADD-001` Added a Forge 1.20.1 client build with EMI required-material highlights for Sophisticated Storage / Backpacks, ProjectE Table / Tablet, AE2 Terminal / Wireless Terminal, and Refined Storage Crafting Grid / Wireless Grid screens.

- `ADD-002` Prioritizes required materials in ProjectE while retaining EMC order within groups; also prioritizes required materials in AE2 and RS.

## Changed

- `CHG-001` Aligned the Forge README, security support statement, changelog, and CI build with Minecraft 1.20.1, Forge, and Java 17.
- `CHG-002` Restricted Forge metadata to Minecraft 1.20.1 and added switches for the included optional integrations.
- `CHG-003` Added the MIT license text to the Forge JAR.

- `CHG-004` Isolates ordinary runtime integration failures per optional integration. This is not a guarantee against fatal JVM errors or every Mod conflict.

## Fixed

- None

## Removed

- None.

## Compatibility and Dependencies

- `COMPAT-001` Requires Minecraft 1.20.1, Forge 47.4.0 or newer, Java 17, and EMI 1.1.24 or newer on the client. Sophisticated Core, Storage, and Backpacks remain optional dependencies for their respective screens. Dedicated-server use is unsupported and untested.

## Configuration and Data

- `DATA-001` The Forge client config contains the global enable switch, Sophisticated, ProjectE, AE2, Refined Storage switches, and debug logging switch. No world data is changed.

## Breaking Changes and Migration

- None. This is the first Forge release; no world-data migration is required.

## Known Issues

- `KNOWN-001` Project Expansion is outside this release's scope. See Known Issues for fixed-version limits and an intermittent Zeta startup incident with undetermined relation to this Mod.
- `KNOWN-002` Dedicated-server installation and operation are unsupported and untested.

## Artifact

- File: `emi_highlights_plus-forge-1.20.1-0.3.0.jar`
- Size: 77,234 bytes
- SHA-256: `3FF33EBB11CA36C7C84A630302EC2B9ED7EFE88629DD5DD21D638C786F20AC02`
