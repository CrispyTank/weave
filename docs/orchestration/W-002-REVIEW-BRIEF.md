# W-002 Review Brief — Self-test and fix loop (D1–D3)

Read first: `/home/user/.doubao/agent_mode/workspace/.user_skills/cto-orchestration/references/review-brief-preamble.md`
(standing contract: output format, severity, read-only discipline).

## Mode

You are an internal cold-context reviewer. You did not write any reviewed artifact. You are
read-only: do not modify any reviewed file, do not commit, do not install anything, do not
touch `omp`. The only file you may write is your review report. Return evidence, severity,
and verdict.

## Reviewed set (worktree `/home/user/Doubao/chats/38461821059222274`)

W-002 fixes to re-review:

- D1: `src/demo/java/weave/demo/*.java` — comments updated from "not compiled/executed in
  W-001" to "compiled and runtime-smoke-tested in W-002; no Weave transform applied".
- D2: `src/test/java/weave/harness/*.java` — status updated to "assertions NOT EXECUTED;
  placeholder compiles (W-002, off-PATH JDK 17); no assertion loaded or run".
- D3: `src/README.md`, `docs/modules/harness.md`, `README.md` — stale "not compiled" status
  reconciled; demo targets distinguished from test assertions.

Reference: `docs/orchestration/W-002-FINDINGS.md` (probes T1–T7, defects D1–D3, retest
results). Contract: `docs/orchestration/W-001-HARNESS-CONTRACT.md`.

## Acceptance checks

1. Comments now match verified reality: demo targets compile + pass smoke; test assertions are
   NOT EXECUTED. No source or doc claims an unexecuted test passed.
2. The off-PATH JDK 17 is described as a verification probe only, not toolchain adoption.
3. Scaffold Java still compiles; demo smoke behavior still matches the documented values.
4. No secret/hostname/value from `ACCESS.local.*` appears in committed files.
5. Doc links still resolve; package declarations still match directory layout; contract
   class/target names still match disk.

## Independent probes to re-run yourself

- Compile all `src/**/*.java` with
  `/home/user/jdk/jdk-17.0.21.1+2/bin/javac -d /tmp/weave-review-build`; record exit code.
- Re-run the smoke checks against compiled demo targets; compare to the 18 expected values in
  `W-002-FINDINGS.md` T5.
- Re-run link, package-layout, and contract-vs-disk consistency checks.
- Grep source/docs for stale claims: "not compiled or executed in W-001", "no JDK on PATH",
  "no test class here has been compiled".

## Deliverable

Report path:
`/home/user/Doubao/chats/38461821059222274/docs/orchestration/W-002-REVIEW.md`

- First line Tally: `new-blocking: <n> | major: <n> | minor: <n> | verdict: <ship|request-changes>`.
- Second line: reviewed file set with mtimes/hashes (not a git repo).
- Each finding: file:line, confidence 0–1, severity; blocker/major include the probe you ran
  with observed vs expected.
- End with a "checked no finding" list and an explicit section on what you did not verify.
- Zero findings is a valid exit; do not pad weak findings.
