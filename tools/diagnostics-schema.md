# Structured stage diagnostics: schema 1

`diagnostics.py` is a standard-library-only Python collector called by the staged runner. It reads saved evidence and emits `<stage>-findings.json` and `<stage>-brief.txt`. It does not run builds, edit source, accept findings, or read/write diagnostic baselines. Python 3.10 or newer is required, matching the formatter's existing Python prerequisite.

## Stage artifact

| Field | Meaning |
| --- | --- |
| `schema` | Integer `1`. |
| `run`, `stage` | Runner attempt ID and stage name. |
| `nativeExitCode` | Actual tool exit code before report validation. |
| `failed` | Native failure, missing/incomplete required report, or fresh structured test failure. Review/fingerprint validity is enforced separately by the runner. |
| `compilerCoverage` | `unknown`: compiler log silence does not establish which units compiled. |
| `coverage` | Declared analyzer reports and observed test reports, with status and context. |
| `findings` | Individual compiler/runtime/Gradle observations, PMD violations, CPD groups, test failures and collection errors. |
| `legacyNewDiagnostics` | Existing runner baseline comparison, or `null` without a baseline. This is not a comparison of structured analyzer findings. |
| `analyzerBaselineComparison` | `not-performed`: finding-level baseline comparisons are a later stage of the tooling work. |

A finding has `id`, `tool`, `kind`, `severity`, `rule`, `module`, `sourceSet`, `task`, `file`, `line`, `column`, `message`, and `evidence`. Unknown values are `null`. `evidence.path` points to the original log or XML report; log evidence also has a line number. IDs identify exact evidence records in this artifact and are not persistent finding identities or approvals.

Compiler observations retain bounded continuation details (source excerpt, caret and symbol/location context) and the raw diagnostic line. Task/module/source-set context comes from observed task headers and may be unknown; it is not a compilation-coverage receipt. Standalone uppercase runtime warnings are distinguished from javac warnings. Raw logs retain all original output.

PMD violations also carry priority, end line and tool version where supplied. CPD groups carry every location, token/line counts, exact/approximate mode, tool version and code fragment. Test failures carry class/name and failure kind. A report that cannot be read or validated creates `kind: report-error`, never an empty clean result. A collector process failure produces a minimal failed artifact and a collector-log reference through the runner.

## Expected analyzer reports

The Gradle `analysisReportPlan` task writes `build/reports/analysis-manifest.json` before PMD/CPD tasks, including when an analyzer subsequently fails. The runner supplies `-PmodkitAnalysisRun=<attempt>`; a missing manifest or mismatched run ID is an explicit failure.

The manifest has `schema: 1`, `run`, and `reports`. Each report declares `tool` (`pmd`/`cpd`), `task`, `module`, `sourceSet`, `mode`, `version`, `sourceCount`, `required`, and checkout-relative `path`. A source count greater than zero requires a report. Empty source sets have `required: false` and coverage `no-sources`; old reports for those sets are ignored. Duplicate paths, escaping paths, unsupported tools, and contradictory required/source-count declarations fail collection.

A required report must exist, have been written during this stage, have the expected XML root, and contain parseable findings without processing/configuration errors. The current analyzer tasks force execution; timestamp freshness is appropriate to that contract. Supporting cached analyzer output will require explicit reuse evidence rather than silently accepting old reports.

Report coverage is `reported`, `no-sources`, `error`, or `unknown`. `reported` means a fresh, structurally valid report was read, not that it contained no findings. PMD and CPD findings remain advisory. Processing/configuration errors and required-report failures fail the stage even when Gradle returned zero.

Fresh JUnit/GameTest XML is read from the runner's existing report locations. Old failures are not replayed. A missing optional test report has `unknown` coverage; it does not establish that tests ran or passed. This change adds no new test-report production contract and does not infer passed-test counts from missing XML.

## Compact brief

The brief reports native/report status, finding counts, at most eight failure observations with evidence and bounded context, at most six legacy-new diagnostics (or compiler warning previews without a baseline), and at most six analyzer findings. It names omitted entries and points to the full findings artifact through the runner. Failed stages also include the last eight log lines. Each displayed value is bounded; the entire file is capped at 12,000 characters. Full log and structured findings remain on disk. A nonzero native exit with no recognized error is explicitly unclassified.

The legacy `<stage>-diagnostics.json`, `<stage>-new.json`, baseline comparison and Assess behavior remain in place. Structured report errors are also added to the legacy index. Individual PMD/CPD findings are not silently added to or accepted by that baseline.

## Tests

- `python tests/diagnostics.tests.py`: saved/synthetic evidence, namespaces, positive/empty findings, missing/stale/malformed/incomplete reports, run IDs, compiler loader context, test failures, bounded briefs and baseline non-mutation; no Gradle.
- `./tests/validation-runner.tests.ps1`: gating, receipts, collector invocation and missing report failures through fake Gradle.
- `./tests/analysis-manifest.tests.ps1`: the actual report-plan task in an isolated Java-only Gradle fixture, offline with an available wrapper distribution; no Minecraft plugins, compilation, PMD/CPD execution or analyzer dependency resolution.
