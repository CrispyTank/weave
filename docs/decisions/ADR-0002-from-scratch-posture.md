# ADR-0002: From-Scratch Posture — Weave Is Authored Here, Not Reconciled From Upstream

Status: accepted

Date: 2026-12-24

## Context

ADR-0001 assumed a possible upstream Weave source tree to locate and reconcile. The principal
clarified on 2026-12-24: Weave is a from-scratch project; no repository URL, archive, or
upstream checkout will be supplied. The framework is authored in this worktree rather than
recovered from another workspace.

## Decision

1. No external provenance reconciliation workstream remains in scope. The "source not found"
   conclusion in `W-001-PROVENANCE.md` records the sandbox state at that time; it does not
   block framework development going forward.
2. Framework production code is authored in this tree under `src/main/java/weave/`, alongside
   the existing harness under `src/test/` and demo targets under `src/demo/`.
3. Unrelated workspaces on the machine remain out of scope and must not be copied into the
   tree.
4. The framework's public/internal surface contract in `W-001-HARNESS-CONTRACT.md` is the
   planned surface set; as the implementation lands, contract names and demo mappings are
   updated to match the authored API.

## Consequences

- Absence of upstream source is no longer a blocker; the earlier W-003 "obtain source" goal
  is repurposed to "author framework core skeleton under the JDK 17+ baseline" (ADR-0003).
- Evidence honesty still applies: no transformation, accessor, invoker, or interception path
  may be claimed working until it is actually compiled, loaded, and exercised by a probe.
- Core transformation logic stays under adversarial cold-context review; automatic changes are
  limited to tests and small fixes without human sign-off.
