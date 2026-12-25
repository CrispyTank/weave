# Active Context — Weave Test & Hardening

Last rewritten: 2026-12-24

> This file is SNAPSHOT, not a journal. Rewritten (never appended) at every workstream close,
> capped at ~60 lines. History lives in git; closed-workstream detail is archived.

## Current Focus

W-1.0 implemented: reusable ASM-backed core pipeline verified on a synthetic MC-mod-like target
in an isolated loader (ADR-0004); 27/27 runner observations, 8-thread concurrency probe,
18/18 POJO smoke preserved. Cold review returned PASS-WITH-MINORS; minors fixed and retested
green. The 1.0 bundle remains. W-1.1 recon is done on the
WE Loader 1.0.0-dev snapshot delivered early; adapter code waits on the loader injector-SPI
decision and the open questions below.

## Live / Waiting Workstreams

| Workstream | State | Waiting on |
| --- | --- | --- |
| W-1.0 core pipeline | Implemented, review minors closed | 1.0 bundle packaging |
| W-1.1 custom-loader adapter | Recon done, code pending | Next loader drop SPI signatures; Forge meaning; real MC/mod target |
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

- 2026-12-24 — ADR-0004: 1.0 loader-agnostic core, ASM 9.7 vendored (`libs/`), synthetic-target
  acceptance; WRAP deferred; real mod-loader runtime in W-1.1.
- 2026-12-24 — W-003 core model/contract + gate closed; cold review ship (0/0/0/0); EN/ZH docs.
- 2026-12-24 — ADR-0002 from scratch; ADR-0003 JDK 17+ baseline; W-DEFER-001 closed.
- 2026-12-24 — W-1.1 target: principal's hand-written loader supporting Fabric, NeoForge,
  Forge, and its own mod API. Snapshot recon: entry points, per-mod `ModClassLoader`, five
  lifecycle stages, WE/FABRIC/NEOFORGE sources; SPI reserved in contract only, no concrete
  injector interface in code yet. Loader side confirmed it reserves the injector SPI: Weave adapter
  implements the injector interface → mounts to a LoadStage → plugs into the classloading chain;
  loader-side glue finishes after the Weave source bundle arrives. Open: Forge meaning; real MC
  target; next loader drop must carry concrete SPI signatures. Mixins may conflict; core must be
  multithreaded and conflict-isolated; code reviewable, plainly named, no hidden behavior.
