# W-002 Self-Test and Fix Report

Date: 2026-12-24 · Worktree `/home/user/Doubao/chats/38461821059222274`.
Round: self-test bug hunt + fix loop under the standing "test bugs and fix yourself"
requirement. Verification probes re-run independently; review is by an internal cold-context
subagent.

## Probes run (observed)

| # | Probe | Observed |
| --- | --- | --- |
| T1 | `javac -d /tmp/weave-build @/tmp/weave-sources.txt` (off-PATH JDK 17.0.21.1) | exit 0; 11 sources → 12 classes (incl. `DemoTargetInheritance$Child`) |
| T2 | Package declaration vs directory layout, all 11 Java files | 0 mismatches |
| T3 | Markdown relative links, all `**/*.md` | 0 broken links |
| T4 | Contract test-class names ↔ files on disk; contract demo targets ↔ files on disk | 0 mismatches |
| T5 | Runtime smoke runner (`SmokeRunner`) against compiled demo targets, JDK 17 JRE | 18/18 PASS, exit 0 |
| T6 | Markdown code-fence balance, all docs | 0 unbalanced fences |
| T7 | Stale-claim grep: "not compiled or executed in W-001", "no JDK on PATH", "no test class compiled" | reproduced defects before fix; 0 after fix |

## Defects reproduced and fixed

### D1 — Demo target Javadoc claimed the classes were never compiled/executed

- Evidence: `src/demo/java/weave/demo/*.java` comments stated "not compiled or executed in
  W-001 (no JDK on PATH)". T1/T5 show the demos compile and pass runtime smoke checks in
  W-002; the comment was factually stale after the off-PATH JDK 17 verification probe.
- Root cause: W-001 wording was not updated when the W-002 compile/smoke probe ran.
- Fix: replaced the stale sentence in all 4 demo classes with "compiled and
  runtime-smoke-tested in W-002 (off-PATH JDK 17); no Weave transform has been applied".

### D2 — Test placeholder comments claimed the classes were never compiled

- Evidence: `src/test/java/weave/harness/*.java` status comments stated "not compiled or run
  in W-001" / "no test class here has been compiled, loaded, or run". T1 shows the
  placeholder classes compile; only the assertions remain unexecuted.
- Root cause: same stale-round wording; compile success was not reflected.
- Fix: unified status to "assertions NOT EXECUTED. Placeholder compiles (W-002, off-PATH JDK
  17); no assertion has been loaded or run" across all 7 test skeletons.

### D3 — Scaffold/module/root README repeated the stale "not compiled" status

- Evidence: `src/README.md:21`, `docs/modules/harness.md:27`, `README.md:15` stated planned
  tests were not compiled and implied no JDK available for compile.
- Fix: updated to distinguish demo targets (compiled + smoke green) from test assertions
  (not executed); noted the off-PATH JDK 17 was used only for verification, not toolchain
  adoption.

## Retest after fixes

- T1 compile: exit 0, 12 classes produced.
- T5 smoke: 18/18 PASS, exit 0.
- T2/T3/T4/T6/T7: 0 problems; stale-claim grep returns none.

## Post-review re-review (cold-context reviewer)

- Verdict: ship, 0 blocking / 0 major / 2 minor (`W-002-REVIEW.md`).
- Minor R1: `W-001-HARNESS-CONTRACT.md` status legend said "compiled? no", contradicting the
  T1 compile probe. Fixed: legend now states the placeholder skeleton compiles under the W-002
  JDK 17 probe, while the planned assertion method is absent, unloaded, and not executed.
- Minor R2: the prior dist zip README predated the refreshed worktree README. Fixed by
  repacking the bundle after the README refresh.
- Retest after R1/R2: compile exit 0 (`-Xlint:all` clean), smoke 18/18 PASS, layout / links /
  fences / contract-vs-disk 0 problems, stale-claim and secret scans clean.

## What was NOT verified

- No Weave framework transform, accessor, invoker, interception, or bytecode-validity path
  has been exercised; framework source is still ABSENT from searched scope.
- No real test runner (JUnit) is configured; T5 is a standalone smoke runner, not the planned
  harness suite.
- Dependencies (ASM/Javassist/ByteBuddy) remain unresolved; supply-chain review pending.
- The off-PATH JDK 17 has not been assessed for build/runtime adoption (W-DEFER-001).
