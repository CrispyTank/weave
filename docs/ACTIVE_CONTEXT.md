# Active Context — Weave Test & Hardening

Last rewritten: 2026-12-27

> This file is SNAPSHOT, not a journal. Rewritten (never appended) at every workstream close,
> capped at ~60 lines. History lives in git; closed-workstream detail is archived.

## Current Focus

W-2.1 review-hardening on the ASM-backed core (synthetic MC-mod-like target in an isolated
loader, ADR-0004). A cold code review flagged three issues, all fixed and retested: (1) bindings
resolve by a deterministic phase → order → registration-ID tie-break instead of relying on
concurrent registration order; (2) multiple HEAD hooks on one method are grouped into one
combined visitor and fire in declared order, fixing the prepend reversal that previously made
later-applied HEAD callbacks run first; (3) call-site stubs are synthetic static methods that
take the receiver as an explicit first argument, so an external-object receiver stays
type-compatible rather than being bound to the stub's `this`; a MODIFY_ARG binding against an
`INVOKEINTERFACE` call is declined gracefully instead of failing in stub generation. Earlier
rounds delivered the bounded observation log, THROW hook, REDIRECT / MODIFY_ARG interceptors,
and constructor HEAD hooks. Runner reports 43/43 observations, 8-thread concurrency probe green;
gate compiles clean on `--release 17 -Xlint:all`.
W-1.1 adapter integration is jointly verified against the loader repo
(`github.com/CrispyTank/we_loader`, loader 2.0.0 main `53ba8d9`): offline build.sh compiles WE +
weave clean and `TestSuite` reports 234 CHECK OK / 0 fail. SPI/adapter unchanged; vendor sources
match this tree at pinned `9fd209a`. Real Minecraft runtime injection through the weave pipeline
remains unverified.

## Live / Waiting Workstreams

| Workstream | State | Waiting on |
| --- | --- | --- |
| W-1.0 core pipeline | Closed, pushed to GitHub main | None |
| Bounded log + THROW hook | Closed, gate 0 / runner green | Real MC jar/mod target |
| REDIRECT / MODIFY_ARG + constructor HEAD | Closed, gate 0 / runner green | Real MC jar/mod target |
| Review hardening: tie-break, HEAD order, static receiver stub, interface decline | This round, gate 0 / runner 43/43 | Real MC jar/mod target |
| N5 SafeClassWriter parent resolution | Open, not started | ClassBytesSource-backed superclass map without host class loading |
| ModifyVariable / WrapOperation / shadow / field redirect | Open, not started | Target bytecode slots and field-access matching |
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

- 2026-12-27 — W-1.1 recon on loader 2.0.0 `53ba8d9`: upstream-pinned build source
  `9fd209a`; new loader-side version profiles (semantic-key obf resolution by gameVersion),
  Fabric/NeoForge self-written API shims, Kotlin entrypoint resolver, offline Kotlin vendor;
  JVM transformers resolve names through the active profile and still do not route through the
  weave pipeline. License attribution remains Weave Custom License; vendor LICENSE byte-identical.
- 2026-12-24 — ADR-0004: 1.0 loader-agnostic core, ASM 9.7 vendored (`libs/`), synthetic-target
  acceptance; WRAP deferred; real mod-loader runtime in W-1.1.
- 2026-12-24 — ADR-0002 from scratch; ADR-0003 JDK 17+ baseline; W-DEFER-001 closed.
- Surfaces: WE-native, Fabric, NeoForge; legacy Forge out of scope. Mixins may conflict; core is
  multithreaded and conflict-isolated; code reviewable, plainly named, no hidden behavior.
