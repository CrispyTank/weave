# W-003 Review Brief — Framework core skeleton under JDK 17+ baseline

Read first: `/home/user/.doubao/agent_mode/workspace/.user_skills/cto-orchestration/references/review-brief-preamble.md`
(standing contract: output format, severity, read-only discipline).

## Mode

You are an internal cold-context reviewer. You did not write any reviewed artifact. Read-only:
do not modify reviewed files, do not commit, install nothing, contact no external service. The
only file you may write is the review report at
`/home/user/Doubao/chats/38461821059222274/docs/orchestration/W-003-REVIEW.md`. Return evidence,
severity, verdict.

## Reviewed set (worktree `/home/user/Doubao/chats/38461821059222274`)

- `src/main/java/weave/` — 28 Java files, 8 packages (registration, transform, accessor,
  descriptor, invoker, intercept, loading, validity).
- `scripts/check.sh` — compile gate.
- `docs/orchestration/W-001-HARNESS-CONTRACT.md` — surface → authored-model mapping.
- `docs/orchestration/W-003-FINDINGS.md` — recorded probes, decisions, unverified items.
- Refreshed docs: `README.md`, `src/README.md`, `docs/ACTIVE_CONTEXT.md`, `docs/INDEX.md`.

Reference decisions: ADR-0002 (from scratch), ADR-0003 (JDK 17+ baseline). Goal contract:
`docs/orchestration/GOAL-W-003.md`.

## Acceptance checks

1. **No working transform claimed.** Every core type is a model/contract; no type rewrites
   bytes, accesses a member, invokes a method, installs a hook, or verifies a class. Javadoc/
   package-info states this where a reader would encounter it.
2. **Dependency-free main sources.** No ASM/Javassist/ByteBuddy/JUnit/sponge import or name;
   only `java.util.*` and internal `weave.*` imports allowed.
3. **Baseline compliance.** `scripts/check.sh` compiles main+demo+test under
   `--release 17 -Xlint:all` clean; toolchain pinned explicitly; build output stays in /tmp,
   nothing under the source tree.
4. **Evidence honesty.** Findings split actually-run probes from unverified items; no demo
   smoke or placeholder test is claimed executed as a framework test. Contract planned tests
   remain NOT EXECUTED.
5. **Scope discipline.** No bytecode rewriting, no test-runner wiring, no network fetch, no
   copied code from unrelated workspaces; no secret/hostname/value from `ACCESS.local.*`.
6. **Contract alignment.** Contract names map to authored types 1:1 where claimed; demo
   targets unchanged and still 18/18 smoke green.

## Independent probes to re-run yourself

- Run `./scripts/check.sh` from the worktree; record exit code and source count.
- Reconstruct the standalone demo smoke runner in /tmp (expect 18/18 PASS, exit 0); do not
  modify demo sources. Expected values: Plain `getMessage=hello`, `compute=15`, `describe=plain`;
  Stateful inc 1/2/3, history `inc:1;inc:2;inc:3;`, current 3, reset → 0 / ``; Static bump
  1/2, count 2; Inheritance base `base`/1, Child `child`/1/2.
- Import/dependency scan over `src/main/java`; class-leak scan over the tree; scrub scan for
  third-party review tooling references.
- Read every authored type for hidden behavior: mutable state, reflection, class loading,
  byte-array production, side effects outside constructors.

## Known boundary (accept-documented, not a finding)

- The model carries placeholder runtime references (`ClassLoader`, opaque `Object`) for W-004;
  this is recorded in findings design decision 3. Verify the placeholder does not inspect or
  act on the reference.

## Deliverable

Report first line Tally: `new-blocking: <n> | major: <n> | minor: <n> | verdict: <ship|request-changes>`.
Second line: reviewed file set with mtimes/hashes (not a git repo). Each finding: file:line,
confidence 0–1, severity; blocker/major include the probe you ran with observed vs expected.
End with a "checked no finding" list and an explicit section on what you did not verify. Zero
findings is a valid exit; do not pad weak findings.
