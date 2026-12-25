# Module: Test Harness

## FOR
- A runnable harness that loads a target class, runs Weave transforms, and asserts observable
  behavior (method dispatch, field/accessor access, injection order, bytecode validity).
- Characterization tests, regression tests, and reproductions used to prepare GitHub issues.
- Minimal demo target classes needed to exercise the harness without a real application.

## NOT FOR
- Framework production implementation.
- Deployment or CI publication pipeline.

## Components
- `src/test/` (scaffold, pending toolchain decision)
- Demo target classes (to be compiled with an available JDK)

## W-001 scaffold notes (2026-12-23)

- Scaffold created under `src/test/java/weave/harness/` and `src/demo/java/weave/demo/`;
  layout overview in `src/README.md`.
- Demo targets: `DemoTargetPlain`, `DemoTargetStateful`, `DemoTargetInheritance`,
  `DemoTargetStatic` (plain POJOs, no framework code).
- Planned test skeletons: transformer pipeline, method interception, accessors, invokers,
  target access, class-loading/reload, bytecode validity.
- Surface → planned assertion → demo-target mapping is recorded in
  `docs/orchestration/W-001-HARNESS-CONTRACT.md`.
- Demo targets compiled and runtime-smoke-tested in W-002 (off-PATH JDK 17); planned test
  assertions are NOT EXECUTED — placeholder classes compile, but no assertion has been loaded
  or run, and no Weave source exists yet to exercise against. Do not treat any skeleton method
  as passing.

## Evolution

### Active
- Scaffold harness contract; record toolchain feasibility in this sandbox. — Status: active

### Deferred / Obsolete
- None yet.
