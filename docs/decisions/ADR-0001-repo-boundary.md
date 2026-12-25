# ADR-0001: Repository Boundary — Weave Test & Hardening Engagement

Status: partially superseded (clause 2 superseded by ADR-0002; clauses 1, 3, 4 stand)

Date: 2026-12-23

## Context

Weave is described as a from-scratch JVM Mixin / class-injection framework. This session
exists to test and harden it under a multi-agent orchestration loop (orchestrator / execution
agent / cold-context reviewer). No Weave source tree, repository URL, or archive was supplied
to this session; the project workspace started empty. Other workspaces on the machine hold
unrelated projects and must not be treated as Weave.

## Decision

1. This repository first reconciles source provenance: locate any provided Weave source,
   document its layout, and only then characterize behavior. If no source is supplied, the
   first deliverable is a test harness scaffold plus a written contract of framework surfaces
   under test — not a fabricated implementation.
2. ~~The repository holds: test harness, characterization/regression tests, review ledger,
   prepared issue drafts, and governance docs. Framework production code lives elsewhere
   until provenance is confirmed.~~ Superseded by ADR-0002: the framework is authored in this
   tree from scratch.
3. Orchestration follows `cto-orchestration`: orchestrator writes goals and adjudicates;
   execution agent implements and self-tests; reviewer is cold-context, read-only, returns
   evidence + severity + verdict. Execution and review are always different agents.
4. Irreversible actions (git push, merge, deploy, deletion, external messages, opening GitHub
   PRs) require explicit per-action authorization from the principal.

## Consequences

- Until provenance is confirmed, no claim of "tests executed against Weave" may appear; only
  evidence of what was actually run in this sandbox is admissible.
- Core transformation logic must be human-reviewed; automatic PRs are limited to test cases
  and small fixes.
