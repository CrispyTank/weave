# W-001 Review Brief — Standup recon + harness scaffold

Read first: `/home/user/.doubao/agent_mode/workspace/.user_skills/cto-orchestration/references/review-brief-preamble.md`
(standing contract: output format, severity, read-only discipline).

## Mode

You are an internal cold-context reviewer. You are read-only: do not modify any reviewed
file, do not commit, do not install/login anything, do not touch `omp` (absent in this
environment). The only file you may write is your review report.

## Reviewed set (worktree `/home/user/Doubao/chats/38461821059222274`)

- `docs/orchestration/W-001-PROVENANCE.md`
- `docs/orchestration/W-001-HARNESS-CONTRACT.md`
- `docs/orchestration/W-001-FINDINGS.md`
- `docs/orchestration/STATUS.md` (W-001 re-audit section; earlier entries retained)
- `docs/modules/harness.md`, `docs/modules/framework-under-test.md`
- `src/README.md`
- `src/demo/java/weave/demo/` — 4 POJO targets
- `src/test/java/weave/harness/` — 7 placeholder test skeletons

Context docs (approved goals/constraints, not the author's conclusions):
`docs/orchestration/GOAL-W-001.md`, `AGENTS.md`, `docs/decisions/ADR-0001-repo-boundary.md`,
`docs/orchestration/STATUS.md`.

## Acceptance criteria (check each against evidence)

1. Provenance doc: roots searched, probes, hits, positive controls, typed ABSENT line (or
   STOP-and-report location if source was found).
2. Toolchain facts in `STATUS.md` match direct probe output; no unproven available compiler or
   build tool.
3. Harness contract: surfaces + planned assertions + demo targets; every planned test marked
   NOT EXECUTED.
4. Findings split verified results from unverified items; severity buckets carry evidence
   pointers.
5. No code copied from unrelated workspaces; no commits pushed; no irreversible action.

## Review axes

1. **Evidence honesty (highest).** Any claim that a class was compiled/loaded/tested/passed or
   a tool works without a captured probe? A placeholder marked passing is a blocking finding.
   Verify all 7 skeletons + contract carry NOT EXECUTED; findings split "actually run" from
   "not verified".
2. **Provenance rigor.** ABSENT statement names scope, probes, and a positive control that
   validates traversal/grep (a control returning nothing proves nothing). Unrelated-project
   classification defensible; no unrelated source copied in.
3. **Contract completeness.** All seven surfaces (transformer pipeline, method
   injection/interception, accessors, invokers, access/modification of targets,
   class-loading/reload, bytecode validity post-transform) mapped to planned assertion, demo
   target, planned test. Demo targets actually contain the members the assertions assume.
4. **Scope & secret discipline.** Writes confined to worktree; no secret/hostname/value from
   `ACCESS.local.*` in committed docs; no invented framework production code.
5. **Governance consistency.** `STATUS.md` additions append-only; neighboring files not
   reformatted; orchestrator-annotated REFUTED/REFINED notes on old Java/network lines present
   and accurate.
6. **Independent cheap probes (re-run yourself).** Compare observed vs recorded:
   `java -version`; `which javac mvn gradle ecj`; existence/version of off-PATH
   `/home/user/jdk/jdk-17.0.21.1+2/bin/javac`; `*weave*` filename spot check under provenance
   roots; HTTP status of listed mirrors (8s timeout). Report mismatches as findings with
   observed vs expected.

## Known discrepancy to adjudicate

Off-PATH Temurin JDK 17 contradicts the prior "no JDK on disk" baseline. Verify: (a) JDK really
exists and is off PATH; (b) agent did not configure/adopt/build with it; (c) recorded as a
deferred decision, not silently adopted or dropped.

## Deliverable — write the report file FIRST

Report path:
`/home/user/Doubao/chats/38461821059222274/docs/orchestration/W-001-REVIEW.md`

Step 1: create this file immediately with the Tally skeleton, before deep analysis, so the
deliverable cannot be lost. Then populate it.

- First line Tally: `new-blocking: <n> | major: <n> | minor: <n> | verdict: <ship|request-changes>`.
- Second line: `Reviewed at <tip>` — not a git repo; record reviewed file set with mtimes or
  sha256 hashes instead of a commit sha.
- Each finding: file:line, confidence 0–1, severity (blocker/major/minor/nit); blocker/major
  include the probe you ran with observed vs expected.
- End with a "checked no finding" list and an explicit section on what you did not verify.
- Zero findings is a valid exit; do not pad weak findings.
