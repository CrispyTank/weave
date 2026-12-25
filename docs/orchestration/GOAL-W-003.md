# GOAL — W-003: Framework core skeleton under JDK 17+ baseline (implementation)

> Owner: internal execution subagent. Worktree `/home/user/Doubao/chats/38461821059222274`.
> Reviewer: internal cold-context subagent, read-only, returns evidence / severity / verdict.
> Commits stay LOCAL; push/merge/deploy/delete/external messages require explicit per-action
> principal approval. No `omp` dependency; it is unavailable in this environment.

Tier: deep (new core API/interface surfaces)

## Context (read first)

- Rules: `/home/user/Doubao/chats/38461821059222274/AGENTS.md`
- Posture: ADR-0002 (authored from scratch here); Toolchain: ADR-0003 (JDK 17+ baseline).
- Surface contract: `docs/orchestration/W-001-HARNESS-CONTRACT.md` (seven surfaces).
- Existing demo targets: `src/demo/java/weave/demo/`; existing harness skeletons:
  `src/test/java/weave/harness/`; do not break their compile.
- Baseline compiler: `/home/user/jdk/jdk-17.0.21.1+2/bin/javac`, `--release 17`. PATH Java
  11 JRE cannot run v61 classes; do not rely on PATH/JAVA_HOME.

Ground truth (verified 2026-12-24): `src/main/java/weave/` does not exist yet; 11 sources
under `src/demo` + `src/test` compile clean with JDK 17 and 18/18 demo smoke checks pass.

Value gate: harness plan exists but the framework has no authored API; this goal lands the
minimal dependency-free core types the seven contract surfaces map onto, so W-004 can attach
a real transform pipeline. Preflight: `ls src/main/java/weave 2>/dev/null` => ABSENT (no
existing core to clobber); `/home/user/jdk/jdk-17.0.21.1+2/bin/javac -version` => 17.0.21.1.

## Pre-triage hypotheses (verify, don't trust)

- H1: A pure Java 17 records/interfaces/enums core model can be expressed without any
  bytecode library; actual class rewriting is deferred to W-004.
- H2: The seven contract surfaces group into registration/matching, transform pipeline,
  accessor, invoker, interception, loading/reload, validity-gate model types.

## Premises (VERIFY — do not trust)

- [ ] PREMISE: Worktree has no `src/main/java/weave/` to preserve. verify=`ls /home/user/Doubao/chats/38461821059222274/src/main/java/weave 2>/dev/null` => count=0 rc=1
- [ ] PREMISE〔ADR-0003, hard, non-degradable〕: all delivered Java must compile on the JDK 17
      baseline (`--release 17`) and stay compatible with JDK 17 and newer.
- [ ] PREMISE〔ADR-0002, hard〕: this code is authored here; do not copy from unrelated
      workspaces on the machine.

## Task / Deliverables

1. **Core model types under `src/main/java/weave/`** (dependency-free: no ASM/Javassist/
   ByteBuddy/JUnit import yet). Cover the seven contract surfaces as interfaces, records, or
   enums that express the API surface and semantics in plain Java:
   - Registration / target matching: mixin registration, declared phase/order, matcher
     predicate over target type.
   - Transform pipeline: transformer interface, per-load-once semantics, decline-leaves-
     bytes-unchanged result, ordered transform context.
   - Accessor descriptor: field name, instance/static, getter/setter role.
   - Invoker descriptor: method name, instance/static, descriptor/return/args, exception
     propagation marker.
   - Interception: hook kind (head / return-modify / cancel / wrap), handler callback shape.
   - Loading/reload: loader hook registration, reload identity, unsupported-reload marker.
   - Validity gate: pass/fail result with reasons; ordering rule that behavior assertions run
     only after the gate passes.
   Names and packages must be defensible Java 17; javadoc states each type is a model/contract
   only, not a working transform.
2. **Check script** `scripts/check.sh`: executable; resolves the JDK 17 toolchain explicitly
   (path above, overridable via env), compiles `src/main`, `src/demo`, `src/test` to a `/tmp`
   output dir with `--release 17 -Xlint:all`, returns non-zero on any compile/lint failure.
   No build output may be written under the source tree or delivery zip.
3. **Contract alignment**: update `W-001-HARNESS-CONTRACT.md` mappings where the authored
   API names replace placeholder descriptions; keep every planned test marked NOT EXECUTED.
4. **Findings**: `docs/orchestration/W-003-FINDINGS.md` with what changed, what was actually
   run (commands + observed exit/output), design decisions and reasons, unverified items.

## Done when (evidence-bound)

- [ ] `src/main/java/weave/` types exist; `scripts/check.sh` runs from the worktree and exits
      0 compiling main+demo+test under `--release 17 -Xlint:all` clean.
- [ ] No external bytecode library or JUnit import appears in main sources; no claim that a
      transform/accessor/invoker/interception path was executed or produces working code.
- [ ] Demo smoke still 18/18 against the unchanged demo targets; existing harness skeletons
      still compile.
- [ ] Contract doc names match the authored API; all planned assertions remain NOT EXECUTED.
- [ ] Findings record independent probe outputs; ABSENT claims carry scope, probe, and
      positive control.

## Guardrails

- Scope = core model/contract types + check script + contract alignment. Out of scope: actual
  bytecode rewriting, ASM/Javassist/ByteBuddy integration, JUnit runner configuration,
  running transforms against real targets, network dependency fetching (all W-004).
- Do not delete or weaken existing harness tests/demo targets; do not reformat unrelated files.
- No secret/hostname/value from `ACCESS.local.*` in committed files; redact any local path
  that is not a recorded toolchain baseline.
- If a required decision is missing and would change the API/scope/acceptance, stop and report
  `NEEDS-CLARIFICATION` rather than guessing.
- Reproduce before fixing; root cause in findings; retest green before delivery.
