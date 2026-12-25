# W-003 Findings — Framework core skeleton under the JDK 17+ baseline

Date: 2026-12-24 · Worktree `/home/user/Doubao/chats/38461821059222274`.
Round: author dependency-free core model/contract types, compile gate, contract alignment.
Verification probes re-run independently; review is by an internal cold-context subagent.

## Scope honored

- In scope: core model/contract types under `src/main/java/weave/`, `scripts/check.sh`, contract
  alignment in `W-001-HARNESS-CONTRACT.md`, this findings doc.
- Out of scope (W-004): bytecode rewriting, ASM/Javassist/ByteBuddy integration, JUnit runner
  configuration, running transforms against real targets, network dependency fetch.
- No commit/push/merge/deploy/delete/external action was taken; code was authored in this tree
  (ADR-0002); nothing was copied from unrelated workspaces.

## Premises verified (probes, observed)

| # | Probe | Observed |
| --- | --- | --- |
| P1 | `ls src/main/java/weave` before authoring | absent (`rc=2`; no `src/main` existed); no existing core to clobber |
| P2 | `/home/user/jdk/jdk-17.0.21.1+2/bin/javac -version` | `javac 17.0.21.1` (Temurin 17.0.21.1+2) |
| P3 | off-PATH `java -version` | `openjdk version "17.0.21.1"`; PATH `java -version` remains OpenJDK 11.0.33.1 JRE (cannot run v61 classes) |
| P4 | `grep -rn "^import " src/` before authoring | no external imports in existing demo/test sources |

## What changed

### Core model/contract types — `src/main/java/weave/` (28 Java files, 8 packages)

All types are plain Java 17 records / interfaces / enums. They declare the API surface and
semantics; Javadoc on every package (`package-info.java`) states they are model/contract types
only, not working transforms. No type here rewrites bytes, accesses a member, invokes a method,
installs a hook, or verifies a class.

| Contract surface | Authored types |
| --- | --- |
| Registration / target matching | `registration.MixinRegistration`, `TargetMatcher`, `TargetType`, `MixinPhase` |
| Transform pipeline | `transform.Transformer`, `TransformContext`, `TransformResult` |
| Accessor descriptor | `accessor.AccessorDescriptor`, `AccessorRole`; shared `descriptor.MemberLocation` |
| Invoker descriptor | `invoker.InvokerDescriptor`; shared `descriptor.MemberLocation` |
| Interception | `intercept.HookKind`, `InterceptorCallback`, `InterceptionContext`, `InterceptionOutcome` |
| Loading / reload | `loading.LoaderHook`, `ReloadIdentity`, `ReloadSupport` |
| Validity gate | `validity.ValidityGate`, `ValidityResult` |

Semantics captured in the model:
- Registration: stable id, phase (`BEFORE_TARGET` / `AFTER_TARGET`), fine `order` (lower applies
  earlier), matcher predicate over `TargetType`.
- Pipeline: ordered per-position context; each transformer sees the target once per load; a
  declined result carries the original bytes unchanged; a later position observes the earlier
  position's output.
- Accessor: field name, `INSTANCE`/`STATIC`, `GETTER`/`SETTER` role.
- Invoker: method name, location, JVM descriptor, return/argument descriptors, exception-
  propagation marker.
- Interception: hook kind `HEAD` / `RETURN_MODIFY` / `CANCEL` / `WRAP`; functional callback
  shape; outcome carries cancel / return-modify flags.
- Loading/reload: pre-first-load `LoaderHook`; reload identity (loader, internal name, token);
  `SUPPORTED` / `UNSUPPORTED` reload marker.
- Validity: pass/fail with ordered reasons; gate ordering rule stated on `ValidityGate` (behavior
  assertions run only after the gate passes for that target).

### Compile gate — `scripts/check.sh` (executable)

- Pins the JDK 17 baseline compiler explicitly; overridable via `WEAVE_JDK_HOME`, `JAVAC`, `JAVA`.
- Compiles `src/main/java`, `src/demo/java`, `src/test/java` to a private `mktemp -d` dir under
  `/tmp` with `--release 17 -Xlint:all`; the dir is removed on exit. No class file is written under
  the source tree or any delivery bundle.
- Exits non-zero when the compiler is missing, no sources are found, or compilation/lint fails.

### Contract alignment — `W-001-HARNESS-CONTRACT.md`

- Added a surface → authored-core-model mapping table and a per-surface "Authored model (W-003)"
  line. All seven planned tests remain **NOT EXECUTED**; no assertion has been loaded or run.
- Prerequisite 1 updated to record that the core model/contract types landed in W-003.

## What was actually run (commands + observed output)

### Compile gate (clean)

```
$ ./scripts/check.sh
check.sh: worktree=/home/user/Doubao/chats/38461821059222274
check.sh: javac=/home/user/jdk/jdk-17.0.21.1+2/bin/javac
javac 17.0.21.1
check.sh: compiling 39 source(s) -> /tmp/weave-check.rDky8A
check.sh: compile clean (--release 17 -Xlint:all).
EXIT=0
```

39 sources = 28 new core + 4 demo targets + 7 harness skeletons. `-Xlint:all` clean; no warnings
or notes reported by the compiler.

### Negative probe (non-zero on compile failure)

A temporary deliberately-broken file `src/main/java/weave/NegativeProbe.java` was added, the gate
was run, then the file was removed:

```
$ ./scripts/check.sh   (with broken probe)
.../NegativeProbe.java:2: error: <identifier> expected
public class NegativeProbe { this is not java; }
4 errors
NEG_EXIT=1
$ rm -f src/main/java/weave/NegativeProbe.java
$ ./scripts/check.sh   (clean rerun)
check.sh: compiling 39 source(s) -> /tmp/weave-check.bxdVvW
check.sh: compile clean (--release 17 -Xlint:all).
POS_EXIT=0
```

Confirms the gate propagates compiler failure as a non-zero exit; clean tree afterward.

### Demo smoke regression (18/18)

The W-002 smoke runner was a non-persisted `/tmp` standalone; it was reconstructed in `/tmp` for
this regression as an observable-behavior probe over the four unchanged demo targets (3 plain + 8
stateful + 5 inheritance + 2 static checks = 18). Sources compiled to a `/tmp` dir with the JDK 17
baseline; the runner was executed on the JDK 17 JRE:

```
$ /home/user/jdk/jdk-17.0.21.1+2/bin/javac --release 17 -Xlint:all -d /tmp/weave-smoke <demo+test sources>
$ /home/user/jdk/jdk-17.0.21.1+2/bin/javac --release 17 -Xlint:all -cp /tmp/weave-smoke -d /tmp/weave-smoke SmokeRunner.java
$ /home/user/jdk/jdk-17.0.21.1+2/bin/java -cp /tmp/weave-smoke SmokeRunner
smoke: 18/18 PASS
SMOKE_EXIT=0
```

Demo targets were not modified; the smoke result matches the W-002 18/18 baseline. The smoke probe
lives in `/tmp`, is not part of the source tree or delivery bundle, and is not a framework test.

### Dependency / import scan

- `grep -rhn "^import " src/main/java` → only `java.util.List` and `weave.descriptor.MemberLocation`.
- Scan for `asm`, `javassist`, `byte-buddy`/`bytebuddy`, `junit`, `sponge` under `src/main/java`
  → zero hits. No third-party library and no test-framework import appears in main sources.
- `find src -name '*.class'` → 0; no build output leaked into the tree.

## Design decisions and reasons

1. **Records for descriptors, interfaces for contracts, enums for closed vocabularies.**
   Descriptors are immutable data (records); pipeline/loader/handler/gate contracts are
   `@FunctionalInterface`s; phase, role, location, hook kind, reload support are closed enums.
   This keeps the surface plain Java 17 with no mutable state and no external dependency.
2. **Shared `MemberLocation` instead of duplicating INSTANCE/STATIC in accessor and invoker.**
   Both descriptors describe a member and need the same instance/static vocabulary; one shared
   enum avoids drift.
3. **Model-only references to runtime objects.** `TransformContext` and `ReloadIdentity` carry a
   `ClassLoader` reference, and `InterceptionOutcome` carries an opaque `Object` return value.
   These are placeholders for the W-004 implementation; the model does not inspect or act on them.
4. **No behavior or verification in the core.** Validity, matching, access, invocation, and
   interception are declared as contracts only; per the goal, no claim is made that any path was
   executed or produces working code.
5. **Check script keeps a strict `/tmp` output dir.** Per ADR-0003 and the delivery rules, compiled
   classes never enter the source tree or a bundle; the output dir is removed on exit.

## ABSENT claims (scope, probe, positive control)

- **Absent: bytecode rewriting / working transform in main sources.** Scope:
  `src/main/java/weave/`. Probe: read of every authored type + import scan; no ASM/Javassist/
  ByteBuddy import, no class-file byte array is produced or consumed by an implementation.
  Positive control: the 4 demo POJO sources under `src/demo` compile and run unchanged (18/18
  smoke), confirming the core added no transform path to the targets.
- **Absent: JUnit / test-runner wiring in main sources.** Scope: `src/main/java/weave/`. Probe:
  import/name scan for `junit` → zero hits. The 7 harness skeletons under `src/test` remain empty
  TODO placeholders; no assertion method exists.
- **Absent: executed framework behavior.** Scope: this round. No core type was instantiated by a
  working pipeline; the only executed code is the plain-POJO demo smoke probe.

## Unverified / deferred to W-004

- No transformer, accessor, invoker, interception hook, loader hook, or validity gate has a
  working implementation; none has been loaded or exercised against a real target.
- Bytecode-validation dependency (ASM / Javassist / ByteBuddy) and its license posture remain an
  open decision; no mirror was fetched from this round.
- The reconstructed smoke probe covers public observable behavior of the four demo targets only;
  it does not exercise the new core types (there is no pipeline to drive them yet).
- Harness skeletons still compile as placeholders; their planned assertions are NOT EXECUTED.
- JDK 18–21 runtime compatibility has not been exercised; the `--release 17` target and source use
  only Java 17 language features, but newer-JDK execution is unverified.

## Cold review and gate closure (2026-12-24)

- Cold re-review verdict: ship, 0 blocking / 0 major / 0 minor / 0 nit
  (`docs/orchestration/W-003-REVIEW.md`). Reviewer independently re-ran the compile gate,
  smoke regression, import/dependency scan, and contract mapping; no findings.
- Negative-compile failure path reproduced after review: a temporary broken source made the
  gate exit 1 (4 compile errors); removed, clean rerun exit 0 over 39 sources; 0 `.class` files
  leaked into the tree.

## Open risks

- W-004 must map these contracts onto a real transform pipeline; names here may be refined when the
  first working transformer lands. Any API change that changes this surface will be recorded in the
  contract doc before implementation.
