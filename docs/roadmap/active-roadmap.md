# Active Roadmap

## W-001: Standup — provenance recon, toolchain audit, harness scaffold

Status: completed

Capability: Test harness · Framework under test

Components:
- `docs/modules/framework-under-test.md`
- `docs/modules/harness.md`

ADR: ADR-0001

Acceptance Criteria:
- Source provenance reconciled: provided Weave source located, or absence explicitly recorded
  with evidence (paths searched).
- Toolchain audit recorded: compiler/build/runner actually available vs. missing; network
  reachability of mirrors verified by direct probe.
- Harness scaffold + contract of surfaces under test produced; no unexecuted test claimed as
  run.
- Findings triaged into severity buckets and entered in the review ledger.

## W-002: Self-test and fix loop on the scaffold

Status: completed

Capability: Test harness

Components:
- `src/`
- `docs/orchestration/W-002-FINDINGS.md`

Acceptance Criteria:
- Reproducible defects identified with probe evidence; root cause recorded.
- Fixes applied and retested green (compile, smoke, consistency, links).
- Stale "not compiled/executed" claims removed from source and docs.
- Cold re-review: ship, 2 post-review minors fixed and retested (`REVIEW_LEDGER.md`).

## W-003: Author framework core skeleton under the JDK 17+ baseline

Status: completed

Capability: Framework under test

Components:
- `src/main/java/weave/`
- `docs/modules/framework-under-test.md`

Acceptance Criteria:
- Core API/contract types for the seven contract surfaces land under `src/main/java/weave/`,
  compile clean with the JDK 17 baseline (`--release 17`).
- A repeatable build/check script pins the JDK 17 toolchain; build outputs stay out of tree.
- Surface contract and demo mappings updated to the authored API; no working transform is
  claimed until exercised by a probe.

## W-1.0: Reusable core pipeline with ASM, verified on a synthetic MC-mod-like target

Status: implemented, pending cold review

Capability: Framework under test · Test harness

Components:
- `src/main/java/weave/`, `libs/asm-9.7.jar`, synthetic target under `src/demo/`

Acceptance Criteria:
- ASM 9.7 vendored and recorded (ADR-0004); pipeline, descriptors, public facade, loader hook,
  and validity gate implemented in reusable Java 17 code.
- Accessor (instance/static), invoker (instance/static), HEAD / RETURN_MODIFY / CANCEL injection
  verified end-to-end on a synthetic target in an isolated loader; gate passes before behavior.
- Thread-safe under concurrent registration and concurrent loading: guarded caches, once-per-load
  transform, immutable byte snapshots; verified by a multi-threaded probe.
- Real Minecraft/mod-loader injection remains deferred; WRAP stays a NOT EXECUTED contract.

## W-1.1: Integrate Weave pipeline with the principal's custom cross-loader

Status: recon done, adapter code pending principal answers

Capability: Framework under test

Components:
- `src/main/java/weave/`, loader adapter, recon `docs/orchestration/W-1.1-LOADER-RECON.md`

Context: the principal's own mod loader, hand-written, supports four surfaces: Fabric, NeoForge,
Forge, and its own mod API. The 1.0.0-dev snapshot was delivered early and reconed: entry
points, per-mod `ModClassLoader`, five lifecycle stages, WE/FABRIC/NEOFORGE sources; no injector
SPI or class transform hook in code yet. Mixins from these surfaces may conflict; the principal
requires multithreaded, conflict-isolated application. The principal reviews the Weave source, so
the adapter and seam code must be readable, plainly named, and free of hidden behavior.

Open questions: (1) does "Forge" mean NeoForge only, or is legacy Forge planned; (2) is a real
Minecraft jar/mod target available for runtime verification; (3) the next loader drop must carry
the concrete injector interface, registration hook, and classloader proxy signatures. Loader side
confirmed it reserves the injector SPI: Weave adapter implements the injector interface → mounts
to a `LoadStage` → plugs into the classloading chain; loader-side glue finishes after the Weave
source bundle arrives.

Acceptance Criteria:
- Loader adapter binds the W-1.0 loader-agnostic seam to the delivered custom loader; a real mod
  target is injected and observed in that runtime; loader-specific class-loading and mixin
  config shapes are recorded against the delivered source.
- Adapter code and its public interface are reviewable by the principal: clear names, comments
  on non-obvious decisions, no reflection/obfuscation of loader internals beyond what the
  delivered source exposes.

## Closed decisions

- ADR-0002: from-scratch posture; no upstream provenance reconciliation.
- ADR-0003: JDK 17+ baseline; W-DEFER-001 closed.
- ADR-0004: 1.0 scope — loader-agnostic core, ASM 9.7, synthetic-target acceptance.
