new-blocking: 0 | major: 0 | minor: 2 | verdict: ship

Reviewed at: worktree is NOT a git repository (`git rev-parse` → fatal); no tip sha exists.
Reviewed set (mtime, sha256) below. Review timestamp: 2026-12-24 (Asia/Shanghai).
Reviewer: internal cold-context subagent, read-only. The reviewer did not write any reviewed
file, did not commit, installed nothing, and contacted no external service. Cheap probes were
re-run independently against the current worktree; baseline numbers in `W-002-FINDINGS.md`
were treated as claims, not evidence.

## Reviewed file set (mtime | sha256)

| File | mtime | sha256 |
| --- | --- | --- |
| src/demo/java/weave/demo/DemoTargetInheritance.java | 2026-12-24 07:19:19 | a58bb965487cddb19006bd6053471f63bc42f89bf448bf26634e2c7bf50fb942 |
| src/demo/java/weave/demo/DemoTargetPlain.java | 2026-12-24 07:19:16 | 04abdfbe01ab693743c6aca4c6eae24d27e72f3ac60edc09cc400ca58d5d2c51 |
| src/demo/java/weave/demo/DemoTargetStateful.java | 2026-12-24 07:19:17 | cfca86229d6bb6aa862f1e3184a64d29a234012301862505f6f0d8ebda9f5f9d |
| src/demo/java/weave/demo/DemoTargetStatic.java | 2026-12-24 07:19:18 | 3dc14b05444d609ecc5f6c260c411834bc3e73898b48edaa6a65f9c382679b71 |
| src/test/java/weave/harness/AccessorTest.java | 2026-12-24 07:19:24 | 69b0cdbff5cd4d41b969ab502fbb5b91b41b0e990984a7f58cd3e0cbc68ed9ab |
| src/test/java/weave/harness/BytecodeValidityTest.java | 2026-12-24 07:19:24 | a7544888533b6a22da66906249db427573b793f87f9cc806a8c0c15b5bc09d3b |
| src/test/java/weave/harness/ClassLoadingReloadTest.java | 2026-12-24 07:19:24 | b34f907de1f5f9a03b8dc044fec6b979aca83161840e7dd2789de8007be49f3f |
| src/test/java/weave/harness/InvokerTest.java | 2026-12-24 07:19:24 | f80e151f9b876118d9eb38c40883f561a9edb632f794fd000875f851fb439d6a |
| src/test/java/weave/harness/MethodInterceptionTest.java | 2026-12-24 07:19:24 | 7aacb109c963b88badf595d15c37de7d2ec9ddb53a5d7efbbeee8cc99ba0bc63 |
| src/test/java/weave/harness/TargetAccessTest.java | 2026-12-24 07:19:24 | 1e67f5cde6345680a2acd5f06fd06b15de52468758ccf9efca2e75a03a00ed18 |
| src/test/java/weave/harness/TransformerPipelineTest.java | 2026-12-24 07:19:28 | a8497406010cf7714e7a0761193935a9975b2eadf11fd44973680f1d2247229b |
| src/README.md | 2026-12-24 07:19:34 | 1b5325e797f7d760ef032411f083ea4f076390e0333a922a4a3a396d26f90abc |
| docs/modules/harness.md | 2026-12-24 07:19:35 | b31cdac449fbcd4d7cf5f11383b8c975a58bfb9658b912e00656547096f3b6da |
| README.md | 2026-12-24 07:28:33 | 8885338dafa1ca3c3a716bbf3278936e18d09d89101af33b29db8e135d2e08ea |

Reference read (not modified): docs/orchestration/W-001-HARNESS-CONTRACT.md
(sha256 3674f1928fc2a8c0b2cacb861f0b32305ad935964f5f23533075cff9857e9338),
docs/orchestration/W-002-FINDINGS.md
(sha256 04c4cd151d43bc451cce889f0791d4b2bae2db3631b76802998af2c92f436ae9).

## Independent probes re-run this review

| # | Probe | Command / setup | Observed |
| --- | --- | --- | --- |
| T1 | Compile all sources | `/home/user/jdk/jdk-17.0.21.1+2/bin/javac -d /tmp/weave-review-build @/tmp/weave-review-sources.txt` (11 sources, off-PATH JDK 17.0.21.1) | exit 0; 12 `.class` files (incl. `DemoTargetInheritance$Child`); no diagnostics |
| T5 | Runtime smoke vs independently derived expectations | standalone runner compiled against the T1 output, run on the JDK 17 JRE; expected values derived from the demo sources, not copied from prior runner | 18/18 PASS, exit 0 (`CHECKS=18 FAILURES=0`) |
| T2 | Package declaration vs directory layout | per-file `package` vs path after `src/<scope>/java/` | 0 mismatches |
| T3 | Markdown relative links | regex `[text](path)` over all `**/*.md`, resolve against file dir, exclude http/mailto/anchor | 0 broken links |
| T4 | Contract names vs disk | 7 planned test classes, 4 demo targets checked against `src/` | all present; disk test set = contract set 1:1 |
| T6 | Code-fence balance | count of leading ``` per `.md` | 0 unbalanced |
| T7 | Stale-claim grep | reviewed source + the three D3 docs | no stale "not compiled / never compiled / no JDK" live status claim |
| — | Lint | `javac -Xlint:all` over the 11 sources | exit 0, no warnings |
| — | Placeholder integrity | grep test skeletons for `assert`, `@Test`, JUnit import | only Javadoc/TODO hits; no real assertion or test annotation |
| — | Secret scan | `ACCESS.local.env` contents; grep source/docs for secret/hostname/token | env file holds a comment only; no secret value present to leak; bundle excludes `ACCESS.local.*` |

## Findings

### MINOR-1 — Contract status legend still states "compiled? no", contradicting the T1 compile probe

- file:line: `docs/orchestration/W-001-HARNESS-CONTRACT.md:113`
- confidence: 0.60
- severity: minor
- Observed: the legend defines `NOT EXECUTED` as "class/method compiled? no. Loaded? no.
  Assertion observed? no." T1 re-run this review compiles all 11 sources (exit 0, 12 classes),
  so the seven placeholder skeleton classes now compile even though their planned assertion
  methods do not exist and nothing has been loaded or run by a test runner. The first bullet
  overstates reality against the captured compile probe.
- Expected: the legend should distinguish "placeholder class compiles; planned assertion method
  is absent, not loaded, not executed" from the earlier JRE-only state, mirroring the wording
  already applied to the seven test skeletons and the three D3 docs.
- Scope note: this reference file was not listed in the W-002 fix set (D1–D3); the gap is the
  same stale-compile-status defect class as D1–D3, missed in the reconciliation. No planned
  assertion is claimed to have passed.

### MINOR-2 — Delivery bundle README predates the refreshed worktree README (packaging freshness)

- file:line: `dist/weave-w002-20261224.zip` (packaged `README.md` entry, 2842 bytes vs worktree
  2865 bytes; only `README.md` differs between archive and worktree).
- confidence: 0.70
- severity: minor
- Observed: the archive's `README.md` still carries the pre-refresh review-process wording.
  Per `docs/orchestration/DELIVERY.md:10-11`, the source archive and README are refreshed every
  round; the bundle appears to have been packed before the final worktree README edit
  (README mtime 2026-12-24 07:28, archive entry earlier).
- Expected: repack the source bundle after the README refresh so the delivered archive matches
  the current worktree.
- Scope note: source `.java` entries in the archive match the worktree; the discrepancy is the
  README snapshot only. The reviewer did not repack (read-only).

## Checked with no finding

- **D1 demo comments.** All four `src/demo/java/weave/demo/*.java` Javadoc lines state the class
  was "compiled and runtime-smoke-tested in W-002 (off-PATH JDK 17); no Weave transform has
  been applied." This matches T1 (compile exit 0) and T5 (18/18 smoke). No demo target claims a
  framework transform ran.
- **D2 test status.** All seven `src/test/java/weave/harness/*.java` skeletons state "assertions
  NOT EXECUTED. Placeholder compiles (W-002, off-PATH JDK 17); no assertion has been loaded or
  run." No skeleton claims a test passed, was loaded, or was executed.
- **D3 docs distinguish demo vs test.** `src/README.md:19-22`, `docs/modules/harness.md:27-30`,
  `README.md:15-17` separate compiled + smoke-green demo targets from NOT-EXECUTED placeholder
  assertions; no doc conflates the two.
- **Off-PATH JDK framing.** The JDK 17 at `/home/user/jdk/jdk-17.0.21.1+2` is described in
  `README.md:12-14`, `src/README.md:19-20`, and `docs/modules/harness.md:27` as a
  verification-only probe, not toolchain adoption; adoption remains deferred (W-DEFER-001).
- **Smoke values match source.** Independently derived expectations: Plain `getMessage=hello`,
  `compute=15`, `describe=plain`; Stateful increments 1/2/3, history `inc:1;inc:2;inc:3;`,
  current 3, reset → current 0 / history ``; Static bump 1/2, count 2; Inheritance base
  name `base`/baseValue 1, Child name `child`/inherited baseValue 1/childValue 2. All 18 matched
  the live run; README/`src/README` "18/18" claims are supported by T5.
- **Link / layout / contract consistency.** T2 0 package mismatches; T3 0 broken links; T4 seven
  contract test classes and four demo targets all on disk, 1:1; T6 0 unbalanced fences; every
  Javadoc `{@link}` target (`weave.demo` and the four `DemoTarget*` classes) exists on disk.
- **No false-green.** Grep over the reviewed source and D3 docs finds no claim that an unexecuted
  assertion passed, that the harness suite ran, or that any framework transform was exercised.
- **Secret / hostname discipline.** `ACCESS.local.env` contains only a comment; `ACCESS.local.*`
  is gitignored and absent from the archive. No password, token, API key, internal hostname, or
  local secret value appears in committed source or reviewed docs.
- **Stale historical hits only.** The only matches for the T7 stale phrases outside the reviewed
  source are in `docs/orchestration/W-002-FINDINGS.md` and the review brief, which quote the old
  wording as defect evidence; these are records, not live status claims.
- **No third-party review tooling used.** No unavailable third-party review tool was installed or
  invoked; no external service was contacted.

## What this review did not verify

- No Weave framework transform, accessor, invoker, interception, or bytecode-validity path was
  exercised; framework source remains absent from the searched scope (consistent with
  `W-002-FINDINGS.md:55-61`).
- T5 is a standalone smoke runner against plain POJOs; the planned JUnit harness suite has not
  been configured or run. Placeholder classes compile, but no assertion method was loaded or
  executed by a test runner.
- Bytecode libraries (ASM / Javassist / ByteBuddy) remain unresolved; supply-chain review is
  pending and was not re-searched this round.
- The bundle's contents were diffed against the worktree file-by-file; a byte-level hash audit
  of every archive entry, and archive repacking, were not performed (read-only review).
- Network reachability of mirrors was not re-probed; no artifact was fetched.
- Whether the deferred JDK adoption decision (W-DEFER-001) is acceptable as a build/runtime
  toolchain is out of scope for this review.
