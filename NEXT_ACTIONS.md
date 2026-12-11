# Immediate Actions - High-Value Files

Based on AST analysis, here are the concrete next steps.

## Summary

- **Files Present:** 2/9 (22.2%)
- **Function parity:** 9/261 matched (target 24) — 3.4%
- **Class/type parity:** 3/25 matched (target 3) — 12.0%
- **Combined symbol parity:** 12/286 matched (target 27) — 4.2%
- **Average inline-code cosine:** 0.13 (function body across 2 matched files)
- **Average documentation cosine:** 0.69 (doc text across 2 matched files)
- **Cheat-zeroed Files:** 1
- **Critical Issues:** 2 files with <0.60 function similarity
- **Needs Review:** 0 files with 0.60-0.84 function similarity
- **Excellent:** 0 files with >=0.85 function similarity

## Priority 1: Fix Incomplete High-Dependency Files

No incomplete high-dependency files detected.

## Priority 2: Port Missing High-Value Files

Critical missing files (>10 dependencies):

No missing high-value files detected.

## Detailed Work Items

Every matched file is listed below with function and type symbol parity.

### 1. __private_api

- **Target:** `privateapi.PrivateApi`
- **Similarity:** 0.26
- **Dependents:** 0
- **Priority Score:** 61807.4
- **Functions:** 9/15 matched (target 9)
- **Missing functions:** `capture_to_value`, `capture_debug`, `capture_display`, `capture_error`, `capture_sval`, `capture_serde`
- **Types:** 3/3 matched
- **Missing types:** _none_

### 2. macros

- **Target:** `Macros [ZERO]`
- **Similarity:** 0.00
- **Dependents:** 0
- **Priority Score:** 10.0
- **Functions:** 0/0 matched (target 15)
- **Missing functions:** _none_
- **Types:** 0/0 matched
- **Missing types:** _none_

## Success Criteria

For each file to be considered "complete":
- **Similarity ≥ 0.85** (Excellent threshold)
- All public APIs ported
- All tests ported
- Documentation ported
- port-lint header present

## Reexport / Wiring Modules

These files match `reexport_modules` patterns in `.ast_distance_config.json`. They are filtered out of
normal priority and missing-file ladders because they are wiring
modules, not direct logic ports. Consult them for call-site routing;
do not treat them as the next implementation target by default.

### Missing

| Source | Expected target | Deps | Source path | Expected path |
|--------|-----------------|------|-------------|---------------|
| `kv.mod` | `kv.Mod` | 0 | `kv/mod.rs` | `kv/Mod.kt` |
| `lib` | `Lib` | 0 | `lib.rs` | `Lib.kt` |

