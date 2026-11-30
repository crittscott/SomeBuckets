# Some Buckets code conventions

- Persisted bucket changes go through `BucketState`, which preserves unrelated NBT and canonicalizes empty contents.
- The identity class `SomeBuckets` starts with `MODID`, then `LOGGER`; other constants follow the shared member-order rules.
- Registration statements in `SomeBucketsForge` are grouped by concern; they are statements, not alphabetically sorted members.
