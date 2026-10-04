# EMI Highlights Plus Forge 1.20.1 — Known Issues
Version: 0.3.0 / Updated: 2026-10-04

## KNOWN-FORGE-001 Integration scope
ProjectE PE1.0.1, AE2 15.4.9, and Refined Storage 1.12.4 integrations are restricted to these fixed versions. Other versions may not enable their integration. Project Expansion is outside this release's scope. All target Mods are optional; you do not need to install all of them.

## KNOWN-FORGE-002 Dedicated servers
Dedicated-server installation and operation are unsupported and untested. Install on clients only. Server support is not planned.

## KNOWN-FORGE-003 Intermittent Zeta startup failure
The acceptance environment experienced one startup failure during Zeta event registration for Quark / Supplementaries. Restarting with the same JAR and configuration reached the main world, where the supported screens passed acceptance. If this occurs, close the game and try one restart. If it repeats, report the crash log and Mod list. Do not delete saves or Mods.
The cause, frequency, permanent resolution, and relationship to this Mod remain undetermined. This is not a guarantee that this Mod is unrelated. [Zeta #70](https://github.com/VazkiiMods/Zeta/issues/70) reports a similar symptom but does not establish an identical cause. Treat it as a startup-impacting incident and reevaluate release readiness if it recurs.

The verified baseline is Minecraft 1.20.1 / Forge 47.4.0 / Java 17 / EMI 1.1.24. Compatibility with every Modpack combination is not guaranteed.
