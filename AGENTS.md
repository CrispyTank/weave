# Weave Test & Hardening — Agent Guide

Multi-agent test/hardening engagement for the Weave JVM Mixin / class-injection framework.

## Discipline (highest blast radius first)

- Commits stay local; only with explicit per-action approval do push/merge/deploy/delete/
  external messages/PRs happen. Do not add AI signature lines.
- Secrets, internal hostnames/IPs, topology go only to the gitignored `ACCESS.local.*`
  pair and an external vault; never into committed tree, traces, logs, or outbound messages.
- Behavior changes need approval; do not refactor opportunistically or reformat unrelated code.
- Execution and review are different agents; reviewer is read-only, cold-context, returns
  evidence + severity + verdict.
- Never claim a tool/repo/command succeeded unless it was actually run and checked.
- Stop and report when out of scope or facts are missing; do not invent source or results.
- The principal reviews the Weave source: keep code plainly named, commented where non-obvious,
  and free of hidden behavior, obfuscation, or undocumented coupling to loader internals.

## Scope

- FOR: framework core authored from scratch under `src/main/java/weave/`, test harness,
  characterization/regression tests, reproductions, prepared issue drafts, review ledger,
  governance docs (ADR-0002).
- NOT FOR: other unrelated workspaces on this machine; upstream provenance reconciliation.

## Orchestration

- Orchestrator: writes self-contained goals, dispatches, monitors, adjudicates.
- Execution agent: implements, self-tests against Done-when criteria, reports evidence.
- Reviewer: internal cold-context subagent, read-only, returns evidence + severity + verdict;
  must not modify code.
- No `omp` dependency — unavailable in this environment.

## Delivery

- Per-round bundle and one-time stable docs (LICENSE, security assessment, manual) follow
  `docs/orchestration/DELIVERY.md`. README/source refresh each round; stable docs upload once.

## Self-test and fix loop

- Every change goes through: reproduce with a probe + observed value → locate root cause →
  fix → re-test green. No unfixed defect is handed off as a verbal note.
- Compile with the adopted JDK 17 baseline
  (`/home/user/jdk/jdk-17.0.21.1+2/bin/javac`, `--release 17`); baseline must run on JDK 17
  and newer (ADR-0003). Build outputs stay out of the source tree and delivery zip.

## Build and test

- Baseline JDK 17 toolchain: `/home/user/jdk/jdk-17.0.21.1+2/`. PATH Java 11 JRE cannot run
  v61 classes. Maven / Gradle are not on PATH; see `docs/orchestration/STATUS.md`.
