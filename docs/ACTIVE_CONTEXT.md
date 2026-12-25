# Active Context — Weave Test & Hardening

Last rewritten: 2026-12-25

> This file is SNAPSHOT, not a journal. Rewritten (never appended) at every workstream close,
> capped at ~60 lines. History lives in git; closed-workstream detail is archived.

## Current Focus

W-1.0 closed: reusable ASM-backed core pipeline verified on a synthetic MC-mod-like target in an
isolated loader (ADR-0004); 27/27 runner observations, 8-thread concurrency probe, 18/18 POJO
smoke; cold review PASS-WITH-MINORS, minors fixed and retested green. W-1.1 adapter integration is
jointly verified against the loader repo (`github.com/CrispyTank/we_loader`): its build.sh
compiles WE + vendored weave clean and `TestSuite` reports 103 CHECK OK, including adapter mount,
once-per-load transform, gate pass, callback observation, stage order, close release, and injector
isolation. Real Minecraft runtime injection remains unverified.

## Live / Waiting Workstreams

| Workstream | State | Waiting on |
| --- | --- | --- |
| W-1.0 core pipeline | Closed, pushed to GitHub main | None |
| W-1.1 loader integration | Joint build/adapter verified in loader repo | Real MC jar/mod target; cross-surface mixin behavior conflicts |
| Harness suite | Proposed | Core API + pipeline; assertions behind the validity gate |

## Standing Constraints

- Execution and review are different agents; reviewer is read-only, cold-context, returns
  evidence + severity + verdict, and must not modify code.
- Self-test/fix loop: reproduce with probe + observed value → root cause → fix → retest green.
- Only verified evidence is admissible; never claim a tool/repo/command succeeded unless run and
  checked. No Minecraft/loader compatibility claim until verified in that runtime.
- Irreversible actions need explicit per-action principal approval.
- No `omp` dependency; it is unavailable in this environment.
- Delivery bundle and one-time stable docs follow `docs/orchestration/DELIVERY.md`.

## Recent Decisions

- 2026-12-25 — W-1.1 recon on remote loader repo: concrete SPI (`WeaveInjector`,
  `InjectorRegistry`, `InjectContext`, `ClassByteTransformer`) and loader-side `WeaveAdapter`
  already wired; facade signatures match; vendored weave main sources identical to this tree.
  Drift: loader vendor copy predates the custom license / contributors file; re-vendor on next bundle.
- 2026-12-24 — ADR-0004: 1.0 loader-agnostic core, ASM 9.7 vendored (`libs/`), synthetic-target
  acceptance; WRAP deferred; real mod-loader runtime in W-1.1.
- 2026-12-24 — ADR-0002 from scratch; ADR-0003 JDK 17+ baseline; W-DEFER-001 closed.
- Surfaces: WE-native, Fabric, NeoForge; legacy Forge out of scope. Mixins may conflict; core is
  multithreaded and conflict-isolated; code reviewable, plainly named, no hidden behavior.
