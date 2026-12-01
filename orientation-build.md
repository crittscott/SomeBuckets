<!-- FIXED HEADER: not content. Do not edit, trim, or count toward the size limit. -->
> **Orientation snapshot, not a specification.** Describes the code as it currently is; the code wins on any disagreement. See CLAUDE.md Â§ Orientation files.
<!-- END FIXED HEADER -->

# Some Buckets â€” build orientation

The shared build and its platform pins are described in build-guide.md and gradle/platform.properties. This file describes only the mod's additions for Minecraft 1.20.1.

## Mod-owned inputs

gradle.properties owns the mod identity, artifact version, optional protection dependency versions, and resource-template values specific to this mod. The root mod.gradle defines configureNativeDataGeneration. Each module's mod.gradle owns its additional dependencies, source roots, data runs, and access rules.

## Native loot generation

Forge generate native loot modifiers from the common reward manifest into their src/generated/resources directories. Archive and source-archive tasks depend on runData. Data runs depend on GameTest classes because Loom advertises the support mod during launch. The isolated common/src/datagenLauncher/java source set supplies the JDK-only launcher. Archive tasks select fresh generated loot modifiers and exclude the processed baseline and .cache contents, so processResources remains a launch prerequisite.

Forge removes the unused dataClient template from its launch-injector configuration. 

## Optional protection integrations

Fabric compiles against optional Architectury API and Common Protection API from Architectury and Nucleoid Maven. Neither is bundled or required.

## Access rules and GameTests

No build-environment snapshot is maintained; modkit owns the managed files and the companions above hold the mod additions.

## Forge development module

Forge development runs group common's main source set with the loader in the same Loom main mod. common is removed from developmentForge's inherited configurations while remaining on the compile classpath and in the production Shadow transform. Some Buckets shares package names between common and Forge, so loading them as separate development modules fails module resolution. Forge also declares Fabric Loader compile-only for the environment annotations on shared client classes; it bundles no Fabric runtime.
