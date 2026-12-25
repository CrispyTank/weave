# W-003 Cold-Context Review — Framework core skeleton under JDK 17+ baseline

new-blocking: 0 | major: 0 | minor: 0 | nit: 0 | verdict: ship

Reviewed at: worktree is NOT a git repository (`git rev-parse HEAD` → fatal: not a git
repository); no tip sha exists. Reviewed set = files listed below, snapshot mtimes
2026-12-24 20:35–20:40 (+0800). Reviewer: internal cold-context subagent; read-only. No
reviewed file was modified, committed, installed against, or contacted externally.

## Reviewed file set (mtime, bytes, sha256)

Core model/contract sources — `src/main/java/weave/` (28 files, 8 packages; 20 types + 8
package-info):

| File | mtime (local) | bytes | sha256 |
| --- | --- | --- | --- |
| `src/main/java/weave/accessor/AccessorDescriptor.java` | 2026-12-24 20:36:00 | 666 | c6dfeaf24f10ab05245cb1fd987e520a0f434dde3d5925231f6e1ca1e500b0d4 |
| `src/main/java/weave/accessor/AccessorRole.java` | 2026-12-24 20:35:59 | 293 | 4e5a3671d1922c74e1d12f8e5885fe83dbe8b4242b39bc389ed42992accbb9b6 |
| `src/main/java/weave/accessor/package-info.java` | 2026-12-24 20:35:58 | 374 | 08d702112d646fd7aa43c2a846e0a9dba9fb90595280139f2f6d0e68a4dd96d6 |
| `src/main/java/weave/descriptor/MemberLocation.java` | 2026-12-24 20:35:23 | 573 | 9cc8245b5db091cb66d2282f2975251939af11f5677241069c3d010f3d6c76ba |
| `src/main/java/weave/descriptor/package-info.java` | 2026-12-24 20:35:21 | 495 | 8019a20cd968c9f695c2b6eaa116842cd35e3e6095a033b16283b1eeede173c9 |
| `src/main/java/weave/intercept/HookKind.java` | 2026-12-24 20:36:08 | 560 | ec9465bcb1c593dc0d2bce7b05c9a52522b18052b36316949ef618584551b859 |
| `src/main/java/weave/intercept/InterceptionContext.java` | 2026-12-24 20:36:10 | 986 | 6a6c9ca64f2f78def8d3e24f52c1f8564ef0b2bec568db6ddbf01c1a80973919 |
| `src/main/java/weave/intercept/InterceptionOutcome.java` | 2026-12-24 20:36:13 | 1770 | 9356b8e67a432623dfb5394bc2d8007de1a847d946ccaa873161cdedeb1b3d30 |
| `src/main/java/weave/intercept/InterceptorCallback.java` | 2026-12-24 20:36:15 | 735 | 53081cf344dfc95ac367cbe50930bd8cf1be5d1f904ad059dd9b95b2a89dcaf5 |
| `src/main/java/weave/intercept/package-info.java` | 2026-12-24 20:36:07 | 402 | 262aae345f5193644349168479614b006e2914bb871b29f95ee2bb311f2748de |
| `src/main/java/weave/invoker/InvokerDescriptor.java` | 2026-12-24 20:36:04 | 1387 | 863fba4d5a58650aea406f4065997664cfaf9db1abf884c6954bc43dd9d643e9 |
| `src/main/java/weave/invoker/package-info.java` | 2026-12-24 20:36:01 | 343 | 1b17f22f51cf36836f8d0f2a906a685091c3c7723f99ec49cbce03550d3569f5 |
| `src/main/java/weave/loading/LoaderHook.java` | 2026-12-24 20:36:20 | 616 | 5892678469d43cf8d74b8ce51f95bfc22b47148942255ca81b5ced964b708de5 |
| `src/main/java/weave/loading/package-info.java` | 2026-12-24 20:36:18 | 436 | fe851fd2145e85207e5707c702d2c57e366c6a5796a805f0bd2dbbb0010030a7 |
| `src/main/java/weave/loading/ReloadIdentity.java` | 2026-12-24 20:36:24 | 923 | abad1a0e5f75f2c034b74ea072030734af9f3d5f912c1249cdefe64f4462828c |
| `src/main/java/weave/loading/ReloadSupport.java` | 2026-12-24 20:36:22 | 480 | 12021690abc8bcb0985476f31db8a97de58111583d2d36d11a3a212683de8dbf |
| `src/main/java/weave/registration/MixinPhase.java` | 2026-12-24 20:35:31 | 503 | cdff41b71b07159f03329b0a1f9c200d24c9e1092f95eb9222ac85f87548fc6d |
| `src/main/java/weave/registration/MixinRegistration.java` | 2026-12-24 20:35:34 | 945 | 6b524469026ca6082e8fcc770a51aaf0541e2f647cf48cce7b4d05e2de6ad29e |
| `src/main/java/weave/registration/package-info.java` | 2026-12-24 20:35:26 | 490 | 72864d2751292640f87bca3c16482a46286e4ddf78ed095506fc8a6affb7f954 |
| `src/main/java/weave/registration/TargetMatcher.java` | 2026-12-24 20:35:30 | 736 | 364d5313ca2a00d529a4f3eb5566222d2ef18868dacdd4843f411ac83c6fe771 |
| `src/main/java/weave/registration/TargetType.java` | 2026-12-24 20:35:28 | 715 | 117737154e6168933ea8f43454479895cb445b0dc1a895251b37929d69808690 |
| `src/main/java/weave/transform/package-info.java` | 2026-12-24 20:35:46 | 447 | bdf9f1da42fc1eb4e415a51323cb91e1d2f4d08ff957bd5232720635d0ec0d29 |
| `src/main/java/weave/transform/TransformContext.java` | 2026-12-24 20:35:49 | 1065 | 22647701220740d12a7bf93e7dc5cf195a828e76d447056f5805bf38340f51be |
| `src/main/java/weave/transform/Transformer.java` | 2026-12-24 20:35:54 | 1129 | b936cd67383d1db18502fe570c6664a5dfce2fa79527bf4ae91b787f5b4ec465 |
| `src/main/java/weave/transform/TransformResult.java` | 2026-12-24 20:35:52 | 1560 | aad3c88f974e5a970cee1c88d5458235fd023d9d2da2c88f2810b3133404fc90 |
| `src/main/java/weave/validity/package-info.java` | 2026-12-24 20:36:27 | 403 | 4fec0af7fe120adf6da0821f2fd35c64d6636ee2f22df535db8b81a1a7623a53 |
| `src/main/java/weave/validity/ValidityGate.java` | 2026-12-24 20:36:32 | 875 | a94846e4aff2a7588086466aeb9c7324c18aad5ea253679a045bab283a3811c3 |
| `src/main/java/weave/validity/ValidityResult.java` | 2026-12-24 20:36:29 | 1082 | 4bbe2590c6ae15281f11a3235fdbc6c1deb14242f7d033d7311b1065789752af |

Script, contract, findings, refreshed docs:

| File | mtime (local) | bytes | sha256 |
| --- | --- | --- | --- |
| `scripts/check.sh` | 2026-12-24 20:36:51 | 1869 | d988933f6869f9b7be2efc8575ce30225942a03490b2d8269c06a957e5b5e33b |
| `docs/orchestration/W-001-HARNESS-CONTRACT.md` | 2026-12-24 20:38:00 | 8976 | 0a7e2f0251ad8bb7b48455219f8986194f3d81c9834fb5d82ceb71298a76d4bd |
| `docs/orchestration/W-003-FINDINGS.md` | 2026-12-24 20:40:23 | 10124 | 391224d49517983e15f940c3160bd5d3fd0835e7c646ed4ad78eb31a49182006 |
| `README.md` | 2026-12-24 20:39:29 | 3658 | 0ac00a68a6c8be85e311e24e46a8df7286cefc15f184e33ed82355e83c61c3c6 |
| `src/README.md` | 2026-12-24 20:39:19 | 2101 | 739e477988bf9d06b585643f1bda0c9dee8140227c42717305857f78178e02b3 |
| `docs/ACTIVE_CONTEXT.md` | 2026-12-24 20:39:58 | 2294 | c69ac4153549d45e67151a07ba72508d2c5b2d332ca2fdd8f10ff7228ba65386 |
| `docs/INDEX.md` | 2026-12-24 20:40:01 | 1350 | eed20271eb985ab49c4f972c11f71b35b834abf9bd542ef9e82ba8bbc90f4a20 |

Corroborating set (compiled + smoke exercised; unchanged from W-002 baseline):

| File | mtime (local) | bytes | sha256 |
| --- | --- | --- | --- |
| `src/demo/java/weave/demo/DemoTargetInheritance.java` | 2026-12-24 07:19:19 | 724 | a58bb965487cddb19006bd6053471f63bc42f89bf448bf26634e2c7bf50fb942 |
| `src/demo/java/weave/demo/DemoTargetPlain.java` | 2026-12-24 07:19:16 | 897 | 04abdfbe01ab693743c6aca4c6eae24d27e72f3ac60edc09cc400ca58d5d2c51 |
| `src/demo/java/weave/demo/DemoTargetStateful.java` | 2026-12-24 07:19:17 | 890 | cfca86229d6bb6aa862f1e3184a64d29a234012301862505f6f0d8ebda9f5f9d |
| `src/demo/java/weave/demo/DemoTargetStatic.java` | 2026-12-24 07:19:18 | 631 | 3dc14b05444d609ecc5f6c260c411834bc3e73898b48edaa6a65f9c382679b71 |
| `src/test/java/weave/harness/AccessorTest.java` | 2026-12-24 07:19:24 | 938 | 69b0cdbff5cd4d41b969ab502fbb5b91b41b0e990984a7f58cd3e0cbc68ed9ab |
| `src/test/java/weave/harness/BytecodeValidityTest.java` | 2026-12-24 07:19:24 | 1131 | a7544888533b6a22da66906249db427573b793f87f9cc806a8c0c15b5bc09d3b |
| `src/test/java/weave/harness/ClassLoadingReloadTest.java` | 2026-12-24 07:19:24 | 1104 | b34f907de1f5f9a03b8dc044fec6b979aca83161840e7dd2789de8007be49f3f |
| `src/test/java/weave/harness/InvokerTest.java` | 2026-12-24 07:19:24 | 892 | f80e151f9b876118d9eb38c40883f561a9edb632f794fd000875f851fb439d6a |
| `src/test/java/weave/harness/MethodInterceptionTest.java` | 2026-12-24 07:19:24 | 974 | 7aacb109c963b88badf595d15c37de7d2ec9ddb53a5d7efbbeee8cc99ba0bc63 |
| `src/test/java/weave/harness/TargetAccessTest.java` | 2026-12-24 07:19:24 | 1046 | 1e67f5cde6345680a2acd5f06fd06b15de52468758ccf9efca2e75a03a00ed18 |
| `src/test/java/weave/harness/TransformerPipelineTest.java` | 2026-12-24 07:19:28 | 931 | a8497406010cf7714e7a0761193935a9975b2eadf11fd44973680f1d2247229b |

Source counts: main 28 (20 types + 8 `package-info.java`), demo 4, test 7; total 39 sources.

## Findings

**None.** No blocking, major, minor, or nit finding raised this round. No prior-round finding
is re-confirmed as new.

## Independent probes re-run (observed vs expected)

| # | Probe | Observed | Expected |
| --- | --- | --- | --- |
| P1 | `./scripts/check.sh` from worktree | exit 0; `compiling 39 source(s) -> /tmp/weave-check.pdffFm`; `compile clean (--release 17 -Xlint:all)`; no diagnostics | exit 0, main+demo+test compile clean under `--release 17 -Xlint:all` |
| P2 | Direct `javac --release 17 -Xlint:all` over all 39 sources to a fresh `mktemp -d` under `/tmp` | exit 0; stderr 0 bytes; 32 `.class` files emitted (docs-only `package-info.java` units emit no class under JDK 17 javac unless annotated — confirmed against a minimal standalone fixture; this is standard javac behavior, not a defect) | clean compile, no lint warnings/notes |
| P3 | Post-gate tree check | `find . -name '*.class'` → 0; leftover `/tmp/weave-check.*` dirs → 0 (script trap removed its `mktemp -d`) | no build output under source tree; output dir cleaned on exit |
| P4 | Import scan over `src/main/java` | `java.util.List` ×3; `weave.descriptor.MemberLocation` ×2; no other imports | only `java.util.*` + internal `weave.*` |
| P5 | Name/identifier scan over `src/main/java` for `asm`, `javassist`, `byte-buddy`/`bytebuddy`, `junit`, `sponge`, `org.objectweb`, `net.bytebuddy`, `org.junit` | zero hits | no third-party bytecode library or test-framework reference in main sources |
| P6 | Reflection / class-loading / invocation / byte-production scan over `src/main/java` | zero hits for `reflect`, `Class.forName`, `getClassLoader`, `loadClass`, `getDeclared*`, `getMethod`, `getField`, `.invoke(`, `newInstance`, `MethodHandles`, `Unsafe`, `new byte`; sole "reflective" hit is Javadoc stating no reflective access happens | no type reflects, loads classes, invokes methods, installs hooks, or produces byte arrays |
| P7 | Standalone smoke runner reconstructed in `/tmp` (demo sources compiled with JDK 17 javac to `/tmp/weave-smoke`; runner compiled against that classpath; executed on JDK 17 JRE) | `smoke: 18/18 PASS`, `SMOKE_EXIT=0`. Observed values: Plain `getMessage=hello`, `compute=15`, `describe=plain`; Stateful inc 1/2/3, history `inc:1;inc:2;inc:3;`, current 3, reset → current 0 / history `""`; Static bump 1/2, count 2; Inheritance base `base`/1, Child `child`/1/2 | 18/18 PASS, exit 0; every value in the review brief matched the live run |
| P8 | Demo target hash comparison vs W-002 recorded hashes (`docs/orchestration/W-002-REVIEW.md`) | 4/4 sha256 match (`a58b…`, `04ab…`, `cfca…`, `3dc1…`) | demo targets unchanged |
| P9 | Contract name ↔ disk mapping | All seven surfaces in `W-001-HARNESS-CONTRACT.md` map to types present on disk: 1 `Transformer`/`TransformContext`/`TransformResult`; 2 `HookKind`/`InterceptorCallback`/`InterceptionContext`/`InterceptionOutcome`; 3 `AccessorDescriptor`/`AccessorRole`/`MemberLocation`; 4 `InvokerDescriptor`/`MemberLocation`; 5 `MixinRegistration`/`TargetMatcher`/`TargetType`/`MixinPhase`; 6 `LoaderHook`/`ReloadIdentity`/`ReloadSupport`; 7 `ValidityGate`/`ValidityResult`. All 20 authored non-package-info types are accounted for; no authored type is unmapped | contract 1:1 with authored types |
| P10 | Test skeleton scan (`src/test/java`) | 7 placeholder classes; zero `assert` calls, zero `@Test`, zero `main(`, zero JUnit import; one `TODO(W-DEFER-001)` each; contract lists all seven as **NOT EXECUTED** | no test-runner wiring; planned assertions remain unexecuted |
| P11 | Placeholder reference inspection (accepted boundary, findings decision 3) | `ClassLoader` appears only as a parameter/record component in `LoaderHook.register`, `ReloadIdentity`, `TransformContext`; opaque `Object` appears only in `InterceptionOutcome.modifiedReturn`. No method is invoked on either reference; no field/member read, no cast, no type probe | model carries placeholder references passively; does not inspect or act on them |
| P12 | Secret / hostname / leakage scan over reviewed sources and docs | zero hits for `password`, `secret`, `token=`, `api_key`, `localhost`, `127.0.0.1`, `http://`; `ACCESS.local.env` holds no values (comment-only); `ACCESS.local.md` states no authenticated service is configured | no secret/hostname/value from `ACCESS.local.*` in reviewed files |
| P13 | Governance/doc cross-check | README cites W-001 tally `0 blocking / 0 major / 2 minor / 1 nit` and W-002 tally `0 blocking / 0 major / 2 minor`; both match the recorded review reports. Findings doc separates actually-run probes from a dedicated "Unverified / deferred to W-004" section; no claim that a core transform/access/invoker/interception/validity path was executed or produces working code | docs honest; no executed-behavior overclaim |

## Checked with no finding

- **No working transform claimed.** Every authored type is a plain record / `@FunctionalInterface` / enum; the only executable statements in main sources are record canonical-constructor calls inside static factories (`InterceptionOutcome.passThrough/cancel/modifyReturn`, `TransformResult.declined/transformed`, `ValidityResult.pass/fail`). No constructor or factory mutates external state.
- **Model-only disclaimer visibility.** All 8 packages carry a `package-info.java` model/contract disclaimer; all 20 type Javadocs state "Model/contract record|interface|enum|type only" where a reader first encounters the type.
- **Dependency-free main sources.** Confirmed by P4/P5: no ASM/Javassist/ByteBuddy/JUnit/sponge import or name; demo and test sources carry zero imports at all.
- **Baseline compliance.** `scripts/check.sh` pins the JDK 17 toolchain explicitly (`WEAVE_JDK_HOME` default `/home/user/jdk/jdk-17.0.21.1+2`, overridable via `JAVAC`/`JAVA`), compiles to a private `mktemp -d` under `/tmp`, removes it via `trap ... EXIT`, and exits non-zero on missing compiler, zero sources, or compile/lint failure. PATH Java corroborated as OpenJDK 11.0.33.1 JRE with no `javac` on PATH; the gate does not rely on PATH/JAVA_HOME.
- **Build-output isolation.** 0 `.class` files under the worktree; the two prior-round `dist/*.zip` bundles contain source/Javadoc only, no `.class` files.
- **Scope discipline.** No bytecode rewriting, test-runner wiring, network fetch, or copied code from unrelated workspaces appears in main sources; ADR-0002 (authored from scratch) is consistent with the import/name scan.
- **Accepted boundary upheld.** The `ClassLoader`/opaque `Object` placeholders (findings decision 3) are passive carriers (P11); no inspection or action on them.
- **Deferred-to-W-004 observations, not defects.** Descriptor records do not enforce their Javadoc invariants (e.g. non-empty `MixinRegistration.id`, non-empty `ValidityResult.fail` reasons, byte[]/list reference sharing in `TransformContext`/`TransformResult`); this round's goal is to declare the API surface and semantics, not to enforce them. Enforcement and any defensive copying belong to the W-004 implementation layer; no mutable counter, cache, or registry exists in the core model.
- **Unused `JAVA` resolution in `check.sh`** (line 24) is documented in the header as reserved for later smoke runs; not dead config introduced by oversight.

## What this review did NOT verify

- **Negative-compile probe not reproduced.** The W-003 findings record a deliberately-broken `NegativeProbe.java` run showing the gate exits non-zero on compile failure. Read-only review discipline forbids writing a broken source under `src/main`; the non-zero failure path of the gate was not exercised this round. The gate's failure wiring (`set -euo pipefail`, direct `"$JAVAC"` invocation, exit non-zero on missing compiler/zero sources) was read and present, but the failure exit code itself is taken on the findings record.
- **Original W-002 smoke runner not persisted.** The prior runner was a non-persisted `/tmp` standalone; the exact 18-check partition cannot be reproduced byte-for-byte. My reconstruction grouped checks 3 plain / 8 stateful / 2 static / 5 inheritance; every observable value listed in the review brief was matched live (P7). The grouping, not the behavior, is my own derivation.
- **No core-type behavior was exercised.** The smoke probe covers the four plain POJO demo targets only; no `weave.*` core type was instantiated by a pipeline, loaded against a real target, or driven by a working transformer/accessor/invoker/interceptor/loader/validity gate — consistent with the findings' unverified section.
- **JDK 18–21 runtime compatibility not exercised.** `--release 17` target and Java 17 language features only; newer-JDK execution is unverified, as recorded in W-003 findings.
- **Bytecode-validation dependency choice and license posture** (ASM / Javassist / ByteBuddy / verifier) remain an open W-004 decision; no mirror was fetched during this review, and no supply-chain review of such a dependency applies yet.
- **Provenance vs other on-machine workspaces** was not diffed (out of scope, read-only, ADR-0002); the from-scratch claim is checked against the import/name scan and ADR-0002 text only.
- **Prior-round bundle freshness** (`dist/*.zip` contents vs current worktree README) is a W-002 concern; the W-003 delivery bundle repacking was not in this review's production scope.
