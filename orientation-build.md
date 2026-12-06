<!-- FIXED HEADER: not content. Do not edit, trim, or count toward the size limit. -->
> **Orientation snapshot, not a specification.** Describes the code as it currently is; the code wins on any disagreement. See CLAUDE.md § Orientation files.
<!-- END FIXED HEADER -->

# Some Buckets — build orientation

The shared build and its platform pins are described in build-guide.md and gradle/platform.properties. This file describes only the mod's additions for Minecraft 26.3.

## Mod-owned inputs

gradle.properties owns the mod identity, artifact version, optional protection dependency versions, and resource-template values specific to this mod. The root mod.gradle defines configureNativeDataGeneration and extends the shared GameTest setup. Each module's mod.gradle owns its additional dependencies, source roots, data runs, and access rules.

## Native loot generation

Forge and NeoForge generate native loot modifiers from the common reward manifest into their src/generated/resources directories. Archive and source-archive tasks depend on runData. Data runs depend on GameTest classes because Loom advertises the support mod during launch. The isolated common/src/datagenLauncher/java source set supplies the JDK-only launcher. Archive tasks select fresh generated loot modifiers and exclude the processed baseline and .cache contents, so processResources remains a launch prerequisite.

Forge removes the unused dataClient template from its launch-injector configuration. NeoForge uses clientData(). Native data runs use common's processed resources. 

## Optional protection integrations

Fabric uses non-transitive Common Protection API from Nucleoid Maven for compilation and development runtime. It is neither bundled nor required in production.

## Access rules and GameTests

Forge retains its mod-owned accesstransformer.cfg. verifyCommonAccessMirror, attached to check, compares its required common entries with the common access widener. The mod registers its dotted common Mixin filename with Loom and the production Shadow manifest.

Forge production and GameTest sources use the EventBus validator annotation processor; development runs enable strict EventBus checks.

Forge and NeoForge development launches register common's main source set as part of the main mod and remove the separate development-common inheritance. Common shares packages with the loader implementations and has no ExpectPlatform stubs; the unified mod membership makes its classes and declared Mixin resources available together. Compilation and production Shadow dependencies remain separate.

Forge and NeoForge GameTests additionally load common/src/gametest/registered-tests. Their disposable world is run/gametestserver/gametestworld; the mod extends the shared cleanup to clear it before each test run. Fabric uses the shared run/world setup.

The mod still uses javax.annotation.Nullable, so mod.gradle adds JSR 305 compile-only annotations alongside the shared JSpecify annotations.

No build-environment snapshot is maintained; modkit owns the managed files and the companions above hold the mod additions.
