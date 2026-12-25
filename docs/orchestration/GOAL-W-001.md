# GOAL W-001 — Standup: provenance recon, toolchain audit, harness scaffold (research + scaffold)

> Owner: execution agent (internal subagent). Worktree: `/home/user/Doubao/chats/38461821059222274`.
> Reviewer: internal cold-context subagent, read-only, returns evidence + severity + verdict.
> No commits are pushed; all changes stay local.
> Tier: light (recon + scaffold; no new decision surface, gate, or interface shipped).
> Goal-Review: SKIPPED — light tier per cto-orchestration §2.

## Context (read first)

- Governance: `AGENTS.md`, `docs/decisions/ADR-0001-repo-boundary.md`,
  `docs/orchestration/STATUS.md` (verified environment facts), `docs/ACTIVE_CONTEXT.md`.
- Weave is described as a from-scratch JVM Mixin / class-injection framework. No source tree,
  repo URL, or archive was supplied to this session. Other workspaces on this machine hold
  unrelated projects and are out of scope.
- This sandbox runs JRE-only Java 11; no compiler/build tool is confirmed on PATH.

## Premises this goal rests on (VERIFY — do not trust)

- [ ] PREMISE: No Weave source is present under the searched roots. Verify with the actual
  probe below; record an `ABSENT:` typed line with scope and a positive control if one is
  available. If Weave source IS found, STOP and report its location instead of scaffolding.
- [ ] PREMISE: The sandbox Java is JRE-only. Verify `which javac mvn gradle ecj` and search
  disk for a compiler; record observed output.

## Task / Deliverables

1. **Provenance recon**
   - Search this session workspace, `/home/user/Doubao/chats/*`, `/home/user/work`, and
     `/home/user/.doubao` for any Weave / JVM Mixin / class-injection source: names
     `*weave*`, Java sources, `pom.xml`, `build.gradle`.
   - Distinguish unrelated projects; do not open or copy their code into this tree.
   - Produce `/home/user/Doubao/chats/38461821059222274/docs/orchestration/W-001-PROVENANCE.md`
     with: roots searched, probe commands, observed hits, positive controls, and the final
     provenance conclusion (located at X / absent from scope).

2. **Toolchain audit**
   - Record actual state: `java -version`, `which javac mvn gradle`, compiler search on disk,
     presence of ASM/Javassist jars, and direct network probes to Maven Central, GitHub,
     Adoptium, Ubuntu archive (HTTP status only).
   - Write results into `docs/orchestration/STATUS.md` environment facts (append only, do not
     overwrite verified entries) and summarize in the findings file.
   - Do **not** download/install a JDK in this goal; that is deferred (W-DEFER-001).

3. **Harness scaffold**
   - Scaffold directory layout under `src/test/` and `src/demo/` (empty or stub Java sources
     are acceptable; do not invent Weave implementation code).
   - Produce `docs/modules/harness.md` additions and `docs/orchestration/W-001-HARNESS-CONTRACT.md`:
     a list of framework surfaces a JVM Mixin / injection framework would expose (transformer
     pipeline, method injection/interception, accessors, invokers, access/modification of
     targets, class-loading/reload, bytecode validity post-transform), each with a planned
     characterization assertion and the demo target it would run against.
   - Map planned tests to surfaces; mark each test as NOT EXECUTED until a JDK is available.

4. **Findings report**
   - Write `/home/user/Doubao/chats/38461821059222274/docs/orchestration/W-001-FINDINGS.md`
     with: what was done, what was actually run (commands + observed output), what was NOT
     verified, unexpected discoveries, and open risks. Triage any observed issue into
     BLOCKER / MAJOR / MINOR with one-line evidence.

## Done when (evidence-bound)

- [ ] Provenance doc exists with roots searched, probes, hits, positive controls, and a typed
      ABSENT line (or a STOP-and-report location if source was found).
- [ ] Toolchain facts in `STATUS.md` match direct probe output; no unproven claim of an
      available compiler or build tool.
- [ ] Harness contract lists surfaces + planned assertions + demo targets; every planned test
      is explicitly marked NOT EXECUTED.
- [ ] Findings file separates verified results from unverified items; severity buckets carry
      evidence pointers.
- [ ] No code copied from unrelated workspaces; no commits pushed; no irreversible action taken.

## Guardrails

- Scope: recon, audit, scaffold, contract, findings in this tree.
- Out of scope: framework implementation, JDK installation, modifying other workspaces, any
  push/merge/PR/deletion/external message.
- Do not claim a test ran, a build succeeded, or a tool works unless it was executed in this
  session with captured output. Absence claims must be typed with scope and probe.
- If facts change the goal, acceptance, or permissions: STOP and report
  `NEEDS-CLARIFICATION:` rather than guessing.
- No refactors, no format churn on neighboring files. Secrets stay out of committed docs.
