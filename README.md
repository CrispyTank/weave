# Weave — JVM Mixin / Class-Injection Test & Hardening

Test and hardening engagement for **Weave**, a from-scratch JVM Mixin /
class-injection framework authored in this tree (ADR-0002). This repository
holds the reusable core pipeline, the synthetic verification target and
runner, the test harness scaffold, characterization-test plans, review
ledger, and governance records.

## Current status (W-2.1)

- **Core:** a reusable, descriptor-driven ASM pipeline under `src/main/java/weave/`:
  public facade/registry, ordered transform pipeline, accessor / invoker /
  HEAD / RETURN_MODIFY / CANCEL / THROW / REDIRECT / MODIFY_ARG transformers,
  validity gate, and loader hook. HEAD hooks also apply to constructors (`<init>`).
  Bindings are registered by matcher + descriptor; adding a new target does
  not require editing transformer internals.
- **Verified:** the pipeline runs end-to-end against the synthetic target
  `weave.synthetic.SyntheticModItem` in an isolated loader. The standalone
  runner reports 43/43 observations (single-thread accessor/invoker/interception
  + an 8-thread concurrent registration/load/use probe; once-per-load confirmed).
  The observation log is bounded (oldest evicted past capacity, configurable);
  THROW hooks catch an escaping exception and the callback may rethrow it
  unchanged or swallow it with a replacement return.
  REDIRECT skips a matched internal call and returns the callback's replacement;
  MODIFY_ARG proceeds with the callback-adjusted argument to the original call.
  Bindings resolve in a deterministic phase → order → registration-ID order;
  multiple HEAD hooks on one method fire in declared order; call-site stubs are
  synthetic static methods that take the receiver as an explicit first argument,
  so an external-object receiver stays type-compatible; a MODIFY_ARG binding
  against an interface call is declined gracefully.
- **Toolchain:** JDK 17 baseline per ADR-0003 (`/home/user/jdk/jdk-17.0.21.1+2/`,
  `--release 17`); the PATH Java 11 JRE is not a supported runtime. The only
  third-party dependency is the vendored ASM 9.7 jar (BSD-3-Clause).
- **Harness:** 7 placeholder characterization-test skeletons + 4 plain POJO
  demo targets. The demo POJOs still smoke 18/18; the planned harness assertions
  remain NOT EXECUTED (placeholder classes compile, but no JUnit assertion has
  been loaded or run).
- **Deferred:** WRAP nested-call wrap; `@ModifyVariable` local-variable hook;
  field-access redirect; shadow bindings; `@WrapOperation`; MODIFY_ARG on
  interface (`INVOKEINTERFACE`) calls; SafeClassWriter common-superclass
  resolution from a byte source (currently falls back to `Object`); real
  Minecraft / Fabric / NeoForge / Forge runtime injection; reload redefinition.
  No Minecraft or mod-loader compatibility is claimed.
- **W-1.1 integration:** the adapter seam is jointly verified against the principal's custom
  loader (repo `CrispyTank/we_loader`, loader 2.0.0 `53ba8d9`): offline joint build compiles clean
  and the loader's built-in suite reports 234 CHECK OK / 0 fail against this tree's vendored core.
  The SPI and adapter are unchanged; real MC-target injection through this pipeline is still
  unverified. See `docs/orchestration/W-1.1-LOADER-RECON.md`.
- **Review:** W-001 cold review **ship**; W-002 cold re-review **ship**; W-003
  cold review **ship**; W-1.0 cold review **PASS-WITH-MINORS**, minors fixed and
  retested green. Reviewer is an internal cold-context subagent, read-only.

## Layout

```
src/
  main/java/weave/
    core/        # facade/registry, ordered pipeline, generated-member naming
    registry/    # immutable accessor/invoker/interceptor binding records
    internal/    # ASM-backed transformers and bytecode emit helpers
    intercept/   # hook kinds, callback, dispatcher, observations
    loading/     # loader hook, transforming loader, reload identity
    validity/    # gate contract + ASM validity gate
    accessor/ invoker/ descriptor/ registration/ transform/  # model contracts
  demo/java/
    weave/demo/       # plain POJO scaffold targets (unchanged)
    weave/synthetic/  # synthetic MC-mod-like target + verification runner
  test/java/weave/harness/  # placeholder test skeletons (assertions NOT EXECUTED)
scripts/
  check.sh             # compile gate: main+demo+test, ASM jar on classpath, -Xlint:all
  run-synthetic.sh     # compile and run the synthetic verification under JDK 17
docs/
  orchestration/       # goals, findings, review briefs/reports, status, delivery protocol
  decisions/           # ADRs
  modules/             # module FOR / NOT FOR
  THIRD_PARTY_NOTICES.md  # ASM 9.7 BSD-3-Clause attribution
AGENTS.md                  # engagement discipline
SECURITY-ASSESSMENT.md     # security baseline (first delivery)
LICENSE                    # Weave custom license
```

## How to build / use

1. **Compile gate:** run `scripts/check.sh` from the worktree. It pins the JDK
   17 compiler explicitly (override with `WEAVE_JDK_HOME` or `JAVAC`), puts the
   vendored ASM jar on the compile classpath, compiles `src/main`, `src/demo`,
   `src/test` to a private `/tmp` dir with `--release 17 -Xlint:all`, and
   exits non-zero on any compile/lint failure. No build output is written under
   the source tree.
2. **Synthetic verification:** run `scripts/run-synthetic.sh`. It compiles
   main + demo to a private `/tmp` dir and runs `SyntheticVerificationRunner`
   on the JDK 17 JRE. It exits non-zero on any failed observation; the gate
   runs before behavior, and the concurrent probe confirms no race and a
   single transform per load identity.
3. **Demo smoke:** the four plain POJO targets are exercised by a standalone
   `/tmp` smoke probe (18/18 baseline); they contain no framework code.
4. **Review:** changes go through an internal cold-context review; the
   reviewer is read-only and returns evidence + severity + verdict.

### Command quick reference

```bash
# Compile gate (default: off-PATH JDK 17.0.21.1)
./scripts/check.sh

# Synthetic target verification (single-thread observations + 8-thread probe)
./scripts/run-synthetic.sh

# Override the toolchain if another JDK 17+ is present
WEAVE_JDK_HOME=/path/to/jdk17-or-newer ./scripts/check.sh
JAVAC=/path/to/javac ./scripts/check.sh
```

## Concurrency and conflict isolation (1.0)

- Registration uses copy-on-write lists; the pipeline publishes immutable
  snapshots, so concurrent registration cannot race on a shared array.
- The loader guards a per-name transform cache behind the standard
  class-loading lock; a target is transformed once per load identity and the
  stored bytes are a defensive clone.
- Each binding is bound to its own target + descriptor; registrations share no
  mutable state. Generated accessor/invoker members carry the `weave$`
  namespace and decline on name collision instead of overwriting an existing
  member.
- Behavioral mixin-vs-mixin conflicts against real Fabric/NeoForge/Forge/loader
  APIs are W-1.1 verification, not resolved or claimed in 1.0.

## Key documents

- [中文版说明文件](README.zh-CN.md)
- [Contributors](CONTRIBUTORS.md) — all commits authored and committed as `mctlc2333`
- [Third-party notices](docs/THIRD_PARTY_NOTICES.md)
- [Delivery protocol](docs/orchestration/DELIVERY.md)
- [Orchestration status / environment facts](docs/orchestration/STATUS.md)
- [W-1.0 findings](docs/orchestration/W-1.0-FINDINGS.md)
- [Harness surface contract](docs/orchestration/W-001-HARNESS-CONTRACT.md)
- [Review ledger](docs/orchestration/REVIEW_LEDGER.md)
