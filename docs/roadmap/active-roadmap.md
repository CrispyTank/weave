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

## W-1.2: Bounded observation log + THROW exception hook

Status: implemented, closed, gate clean / runner green

Capability: Framework under test · Test harness

Components:
- `src/main/java/weave/intercept/` (bounded dispatcher, `THROW` hook kind)
- `src/main/java/weave/internal/InterceptorTransformer.java` (THROW try/catch emitter)
- synthetic target + runner under `src/demo/`

Acceptance Criteria:
- Observation log is bounded: oldest entry evicted past capacity; capacity readable and settable;
  non-positive capacity rejected; reset clears count and log.
- THROW hook wraps the target body in a try/catch `Throwable`; the generated handler dispatches the
  escaping throwable to the registered callback; passThrough rethrows it unchanged; a
  return-modify outcome swallows it and returns the replacement value.
- Verified end-to-end on the synthetic target in an isolated loader; concurrency probe stays green.

Open: N5 SafeClassWriter common-superclass resolution from a `ClassBytesSource`-backed superclass
map without forcing host class loading; SafeClassWriter currently falls back to `Object`.

## W-2.1: Review hardening — deterministic order, HEAD chaining, static receiver stub

Status: implemented, gate clean / runner 43/43

Capability: Framework under test · Test harness

Components:
- `src/main/java/weave/core/TransformPipeline.java` (phase → order → binding-ID tie-break; HEAD grouping)
- `src/main/java/weave/internal/CombinedHeadTransformer.java` (single-pass HEAD visitor)
- `src/main/java/weave/internal/CallSiteInterceptorTransformer.java` (static stub, explicit receiver, interface decline)
- synthetic target, collaborators and runner under `src/demo/`

Acceptance Criteria:
- Bindings with equal phase and order resolve by binding ID, so the chain order is deterministic
  regardless of concurrent registration order.
- Multiple HEAD hooks bound to the same method fire in declared (priority) order; the prepend
  reversal that placed the later-applied callback first is fixed.
- REDIRECT / MODIFY_ARG stubs are synthetic static methods; the receiver is an explicit first
  argument, keeping an external-object receiver type-compatible instead of binding it to the stub
  `this`.
- A MODIFY_ARG binding against an `INVOKEINTERFACE` call returns a declined result and leaves the
  original bytes unchanged, rather than throwing during stub generation.
- New probes cover: external-object REDIRECT receiver/argument capture, external static
  MODIFY_ARG, graceful interface-call decline, and same-method HEAD order + ID tie-break.

Open: MODIFY_ARG on interface calls remains declined (not implemented); the other deferred
injectors listed under W-2.0 stay deferred.

## W-2.0: Call-site interceptors + constructor HEAD

Status: implemented, gate clean / runner 37/37

Capability: Framework under test · Test harness

Components:
- `src/main/java/weave/internal/CallSiteInterceptorTransformer.java` (REDIRECT / MODIFY_ARG stubs)
- `src/main/java/weave/intercept/` (dispatcher `onRedirect` / `onModifyArg`, `REDIRECT`, `MODIFY_ARG`)
- `src/main/java/weave/core/WeaveFramework.java` (call-interceptor registration)
- synthetic target + runner under `src/demo/`

Acceptance Criteria:
- REDIRECT matches an internal invoke by owner/name/descriptor; a generated stub carries the call
  descriptor, the matched invoke is rewritten to the stub, and the stub returns the callback's
  replacement while the original call is skipped.
- MODIFY_ARG matches the same way; the stub dispatches one matched argument to the callback, then
  calls the original target with the adjusted argument.
- HEAD hooks apply to constructors (`<init>`); the constructor entry hook fires during
  instantiation.
- Verified end-to-end on the synthetic target in an isolated loader; concurrency probe stays green.

Open / deferred:
- N5 SafeClassWriter common-superclass resolution from a `ClassBytesSource`-backed superclass map;
  writer currently falls back to `Object`.
- `@ModifyVariable` local-variable hook, field-access redirect, shadow bindings, `@WrapOperation`;
  interface-call redirect; a formal MixinConfig batch-registration model (phase + order already
  provide ordering).

## W-1.1: Integrate Weave pipeline with the principal's custom cross-loader

Status: joint build/adapter verified in loader 2.0.0 (`53ba8d9`); real MC runtime pending

Capability: Framework under test

Components:
- `src/main/java/weave/`, recon `docs/orchestration/W-1.1-LOADER-RECON.md`; loader-side adapter
  lives in `io.weloader.integrate.weave` in the loader repo.

Context: the principal's own mod loader (https://github.com/CrispyTank/we_loader), hand-written,
surfaces WE-native, Fabric, NeoForge; legacy Forge out of scope. Concrete SPI
(`WeaveInjector`, `InjectorRegistry`, `InjectContext`, `ClassByteTransformer`) and
`WeaveAdapter` are wired and unchanged in the 2.0.0 drop. Joint offline `build.sh` compiles clean;
`TestSuite` reports 234 CHECK OK / 0 fail (adapter mount, once-per-load transform, gate pass,
callback, stage order, close release, injector isolation, FLK entrypoint probe, version-profile
probe, provenance and Mod Menu probes). Vendor sources match this tree at pinned `9fd209a`;
license/contributor drift resolved. New loader-side layers (version profiles, cross-loader API
shims, Kotlin entrypoint resolver, offline Kotlin vendor) do not call into the weave pipeline.
Mixins may conflict; the core is multithreaded and conflict-isolated; code stays readable and
reviewable.

Open: real Minecraft jar/mod target for runtime injection through the weave pipeline; cross-surface
behavior-level mixin conflict check; loader-side JVM transformers verified headless by the loader
repo but not exercised against a real mod target through this framework.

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
