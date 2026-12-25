# Security Assessment — Weave Test & Hardening (W-001 delivery)

Date: 2026-12-23 · Scope: scaffold, governance docs, harness placeholders in this delivery.
Assessment basis: direct probes recorded in `docs/orchestration/STATUS.md` and
`docs/orchestration/W-001-FINDINGS.md`. This is a first-delivery baseline, not a certification.

## 1. Trust boundary

- This delivery contains **no framework production code**, no executable service, no network
  listener, and no authentication/authorization surface.
- Boundary: the worktree is a local scaffold + governance record; it does not accept input
  from external parties, does not persist user data, and does not call third-party APIs with
  credentials.
- Untrusted code handled: none. Demo targets under `src/demo/` are plain POJOs.

## 2. Secret handling

- `ACCESS.local.md` / `ACCESS.local.env` hold metadata and blank value slots only; they are
  gitignored and excluded from delivery archives. No real secret, token, or password is
  committed.
- No internal hostname, IP, or access value appears in committed docs (secret scan run;
  matches were descriptive text only).

## 3. Dependency posture

- No third-party dependency has been fetched or linked in this delivery.
- Planned bytecode libraries (ASM / Javassist / ByteBuddy / mixin tooling) will resolve from
  Maven Central when the toolchain lands; supply-chain review (artifact provenance, checksums,
  pinned versions) is required before adoption.
- Risk: dependency introduction is deferred, so current supply-chain exposure is minimal.

## 4. Sandbox and runtime posture

- Outbound network is restricted in the sandbox; only read-only HTTP status probes were run
  against Maven Central, GitHub, and Adoptium endpoints.
- No package was installed system-wide, no daemon was started, no deployment was performed.
- Worktree is not a git repository; no commit, push, merge, PR, or external message has been
  sent.

## 5. Reviewer / process risk

- Code review is performed by an internal cold-context subagent that is read-only and must
  not modify code. The reviewer returns evidence, severity, and verdict.
- Scaffold assertions are plans only; the demo targets compile and pass smoke checks, but no
  framework transform has been exercised.

## 6. Residual risks and required follow-up

| Risk | Exposure | Mitigation / follow-up |
| --- | --- | --- |
| Unexecuted scaffold | Test assertions may not run once toolchain lands | Re-run real compile + tests after JDK decision; record captured output |
| Unreviewed toolchain adoption | Off-PATH JDK 17 not assessed for build/runtime fit | Principal/orchestrator decision before adoption (W-DEFER-001) |
| Supply-chain exposure | Future bytecode dependencies not yet reviewed | Pin versions, verify checksums, review provenance before linking |
| Independent review | Defects may escape review | Each change goes through a read-only cold-context review |
| Provenance unknown | Framework source not yet located | Reconcile against any supplied archive/URL before characterization work |

## 7. Verdict

Within its stated scope (scaffold + governance, no executable product surface), the delivery
presents no known high-severity security issue. The main residual risks are unverified tooling
and pending provenance/toolchain decisions, both tracked above and in the roadmap.

## 8. W-1.0 addendum (dependency posture update)

- The W-1.0 core pipeline links exactly one third-party library: the vendored ASM 9.7 jar
  at `libs/asm-9.7.jar` (BSD-3-Clause, SHA-1 `073d7b3086e14beb604ced229c302feff6449723`,
  verified against Maven Central). Attribution and URL are recorded in
  `docs/THIRD_PARTY_NOTICES.md`.
- No other library, test framework, or network dependency is fetched or referenced by
  committed sources. The framework transforms bytes in-process; it does not open a network
  listener, does not call third-party APIs with credentials, and does not persist user data.
- New residual risk: bytecode transformation runs on class bytes supplied through the
  `ClassBytesSource` seam; an untrusted source could supply malformed bytes, which the
  validity gate rejects before definition. Real untrusted-bytecode hardening is out of
  scope for 1.0.
