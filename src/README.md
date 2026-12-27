# Source layout (W-001 → W-1.0)

[中文版说明](README.zh-CN.md)

## Layout

- `src/main/java/weave/` — framework core.
  - `core/` — public facade/registry (`WeaveFramework`), ordered transform
    pipeline (`TransformPipeline`), generated-member naming convention
    (`GeneratedMemberNames`).
  - `registry/` — immutable accessor/invoker/interceptor binding records.
  - `internal/` — ASM-backed transformers (accessor, invoker, interceptor,
    combined HEAD, call-site redirect / modify-argument) and bytecode emit
    helpers; not part of the public API.
  - `intercept/` — hook kinds, callback shape, host-side dispatcher and
    immutable observation records.
  - `loading/` — loader hook, transforming loader, class bytes source, reload
    identity and support marker.
  - `validity/` — gate contract and the ASM-backed validity gate.
  - `descriptor/`, `registration/`, `transform/`, `accessor/`, `invoker/` —
    model contracts retained from W-003.
- `src/demo/java/weave/demo/` — plain scaffold POJOs, unchanged from W-002:
  - `DemoTargetPlain` — instance field, private method, public return, overridable method.
  - `DemoTargetStateful` — mutable counter + ordered side-effect log.
  - `DemoTargetInheritance` — superclass/subclass hierarchy.
  - `DemoTargetStatic` — static field and static method.
- `src/demo/java/weave/synthetic/` — W-1.0 synthetic MC-mod-like target
  (`SyntheticModItem`) and the standalone verification runner
  (`SyntheticVerificationRunner`).
- `src/test/java/weave/harness/` — placeholder characterization test classes,
  one per framework surface. Javadoc lists planned assertions; method bodies
  are empty TODOs.

## Status

- Core pipeline: compiled clean under the JDK 17 baseline (`--release 17`
  `-Xlint:all`) via `scripts/check.sh`; exercised end-to-end against the
  synthetic target in an isolated loader by the runner (43/43 observations,
  including the 8-thread concurrency probe).
- Demo POJOs: compiled and runtime-smoke-tested (JDK 17, 18/18 smoke checks
  green); no Weave transform is applied to them.
- Planned harness assertions: **NOT EXECUTED**. The placeholder classes compile,
  but no JUnit assertion has been loaded or run.
- Deferred: WRAP nested-call wrap, `@ModifyVariable`, field-access redirect,
  shadow bindings, `@WrapOperation`, real Minecraft/mod-loader runtime,
  reload redefinition.
- Planned assertions, surfaces, and demo-target mapping live in
  `docs/orchestration/W-001-HARNESS-CONTRACT.md`.
