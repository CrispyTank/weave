# GOAL — W-1.0: Reusable core pipeline (ASM), verified on a synthetic MC-mod-like target (implementation)

> Owner: internal execution subagent. Worktree `/home/user/Doubao/chats/38461821059222274`.
> Reviewer: internal cold-context subagent, read-only, returns evidence / severity / verdict.
> Commits stay LOCAL; push/merge/deploy/delete/external messages need explicit per-action
> principal approval. No `omp` dependency.

Tier: deep (new working transform pipeline, public API surface, loader seam)

## Context (read first)

- Discipline: `/home/user/Doubao/chats/38461821059222274/AGENTS.md`
- Decisions: ADR-0002 (from scratch), ADR-0003 (JDK 17+ baseline), ADR-0004 (1.0 scope).
- Existing model contracts: `src/main/java/weave/` (registration, transform, accessor,
  descriptor, invoker, intercept, loading, validity). Build on these types; do not repurpose
  their recorded semantics.
- Vendored dependency: `libs/asm-9.7.jar` (ASM 9.7, BSD-3-Clause, sha1
  `073d7b3086e14beb604ced229c302feff6449723`). It is the only third-party dependency in 1.0.
- Baseline compiler: `/home/user/jdk/jdk-17.0.21.1+2/bin/javac`, `--release 17`. PATH Java 11
  JRE cannot run v61 classes.
- Existing: 4 demo POJOs + 7 harness skeletons compile clean and smoke 18/18; these must remain
  green.

Ground truth (verified 2026-12-24): `./scripts/check.sh` exit 0 over 39 sources; ASM jar present
and sha1 matches Central; no Minecraft jar, mod loader, or `.m2`/`.gradle` cache exists locally.

Value gate: the current tree declares contracts but has no working transform. 1.0 lands a reusable
pipeline that registers accessors/invokers/interceptors by descriptor and actually applies them
to a target bytes in an isolated loader, proven by a real probe against a synthetic MC-mod-like
class. Preflight: `sha1sum libs/asm-9.7.jar` => `073d7b3086e14beb604ced229c302feff6449723`;
`./scripts/check.sh` => exit 0.

## Premises (VERIFY — do not trust)

- [ ] PREMISE: ASM jar present and intact. verify=`sha1sum libs/asm-9.7.jar` => count/sha1 match Central value above.
- [ ] PREMISE〔ADR-0004, hard〕: 1.0 acceptance is the synthetic-target in-sandbox pipeline; do
      not claim Minecraft or mod-loader compatibility, and do not fetch other dependencies.
- [ ] PREMISE〔ADR-0003, hard〕: all Java compiles `--release 17`, runs on JDK 17; no
      JDK 18+ language feature assumed as runtime.

## Task / Deliverables

1. **Reusable core implementation under `src/main/java/weave/`** (generic, not hardcoded to one
   class), with thread-safe concurrency (principal requirement to prevent concurrent write
   conflicts):
   - A public facade/registry: register accessors, invokers, and interceptors against target
     matchers/descriptors; expose the loader hook; hand the ordered pipeline to a loader.
   - Pipeline honoring the existing `Transformer`/`TransformContext`/`TransformResult`
     semantics: registrations apply by phase then fine order; each target is transformed once
     per load; a declined registration leaves bytes unchanged; a later position sees the
     earlier output.
   - ASM-backed transformers implementing, by descriptor:
     - Accessor: generated getter/setter for a private field, instance and static.
     - Invoker: generated call to a private method, instance and static, preserving return and
       argument passing; exceptions propagate per descriptor marker.
     - Interception: `HEAD` observes entry arguments; `RETURN_MODIFY` replaces the returned
       value; `CANCEL` prevents the original body from running and returns the documented
       default/modified value. `WRAP` is deferred — keep the contract, mark NOT EXECUTED; do
       not stub a redirect.
   - Validity gate implementation: parse/define transformed bytes in a throwaway loader; report
     pass/fail with reasons; behavior path runs only after a pass.
   - Loader hook: a class loader that runs registered transformers on class bytes before
     definition; records reload identity per existing `ReloadIdentity`/`ReloadSupport`.
   - **Concurrency safety (write-conflict prevention)**:
     - Registration/pipeline state publishes safely for concurrent `register(...)`; no race on
       the registration list/map; phase-then-order resolution is deterministic and visible to
       all threads.
     - A target is transformed once per load identity under concurrent class loading; no double
       transform, no byte-array aliasing where a later stage could mutate bytes another reader
       holds; identity/transform cache guarded.
     - The framework holds no unsynchronized shared mutable state; target instance state lives
       on the target. Accessor/invoker/interceptor code adds no shared mutable framework field.
     - Choose a simple, reviewable synchronization strategy (e.g. immutable registration
       snapshots + guarded caches); document the choice in findings.
   - **Mixin conflict isolation (target env: Fabric / NeoForge / Forge / loader's own API)**:
     every mixin is bound to its target + descriptor; two registrations do not share mutable
     state. Generated accessor/invoker/injector members use namespaced generated names that do
     not collide with existing members or with each other. A non-matching registration leaves
     bytes untouched; pipeline application order is deterministic (phase then fine order).
     Behavioral mixin-vs-mixin conflicts observed in a real mod runtime are W-1.1 verification,
     not claimed in 1.0.
2. **Synthetic MC-mod-like target** under `src/demo/java/weave/synthetic/`: a plain class with a
   private instance field, a private static field, a private instance method, a private static
   method, and a public observable/cancelable method (mirroring a mod item/use handler).
3. **Verification runner** (`src/demo` main class, reusable probe): load the transformed
   synthetic target in an isolated class loader; exercise and observe:
   - accessor read/write instance + static;
   - invoker call instance + static;
   - HEAD observes arguments; RETURN_MODIFY replaces return; CANCEL suppresses the body's side
     effect;
   - gate passes before behavior assertions run.
   - Concurrency probe: a set of threads registers against and loads/uses the synthetic target
     concurrently in an isolated loader; assert no race, no double transform, and every observed
     value matches expected. Record thread count, and the once-per-load guard evidence.
   Record each observed value vs expected.
4. **Build / scripts**:
   - `scripts/check.sh` compiles main+demo+test with the ASM jar on the classpath,
     `--release 17 -Xlint:all` clean; outputs to a private `/tmp` dir removed on exit.
   - `scripts/run-synthetic.sh`: compile (if needed) and run the synthetic verification with
     ASM jar + compiled classes on the classpath under the JDK 17 runtime; non-zero on any failed
     observation; build outputs stay out of the tree.
5. **Docs**:
   - `docs/orchestration/W-1.0-FINDINGS.md`: what changed, commands + observed outputs, design
     decisions and reasons, ABSENT claims with scope/probe/positive control, unverified items.
   - `docs/THIRD_PARTY_NOTICES.md`: ASM 9.7 BSD-3-Clause attribution and URL.
   - Update `W-001-HARNESS-CONTRACT.md` / README to reflect implemented vs NOT EXECUTED surfaces.

## Done when (evidence-bound)

- [ ] `./scripts/check.sh` exit 0, `--release 17 -Xlint:all` clean; ASM jar on compile classpath.
- [ ] `./scripts/run-synthetic.sh` exit 0; runner reports every listed accessor/invoker/head/
      return-modify/cancel observation matching expected; gate ran before behavior.
- [ ] Concurrent probe passes: multiple threads register and load/use the target concurrently;
      no race/double transform; registration ordering and once-per-load hold under concurrency.
- [ ] Existing 4 demo POJOs still smoke 18/18; 7 harness skeletons still compile; their planned
      assertions remain NOT EXECUTED.
- [ ] No other third-party dependency appears; no build output, `.class`, or local secret in the
      tree; no Minecraft/mod-loader compatibility claim in any committed doc.
- [ ] Public API works from descriptors: adding a new target must not require editing transformer
      internals.

## Guardrails

- Scope = 1.0 core pipeline + synthetic target + verification. Out of scope: WRAP implementation,
  real Minecraft or mod-loader runtime, JUnit suite, any other network dependency, any push/PR/
  external action.
- Do not delete or weaken existing demo POJOs / harness skeletons; do not reformat unrelated files.
- Self-test loop: reproduce a failure with a probe + observed value, root-cause, fix, retest
  green before delivery.
- If a required decision would change the API/scope/acceptance, stop and report
  `NEEDS-CLARIFICATION` rather than guess.
- Secrets/hostnames stay out of committed files; redact any local path that is not the recorded
  baseline toolchain.
