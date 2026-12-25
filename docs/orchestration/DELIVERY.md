# Delivery Protocol

Standing rule (set by principal, 2026-12-23). Each production round runs under a sub-agent
created by the orchestrator; completed work is delivered to the current device.

## Per-round bundle

| Artifact | First delivery | Subsequent rounds |
| --- | --- | --- |
| Source archive (code + scaffold) | ✅ | ✅ refreshed every round |
| README / 说明文件（状态、布局、变更） | ✅ | ✅ refreshed every round |
| Usage manual / 使用方法 | ✅ | Told in reply each round; file included once |
| License file | ✅ once | ❌ not re-uploaded |
| Security assessment file | ✅ once | ❌ not re-uploaded |
| Other stable project docs | ✅ once | ❌ not re-uploaded |

## Rules

- Production work is dispatched to sub-agents; the orchestrator does not write product code.
- Every delivery reply states how to build/use the delivered artifact (usage method), and
  points to the source bundle and refreshed README.
- Stable documents (LICENSE, security assessment, one-time manuals) are generated once; later
  bundles reference them rather than re-sending copies.
- License: Weave custom license (hand-written, ~1000 Chinese characters), set on explicit
  principal instruction 2026-12-25; MIT was the earlier default. The current bundle must carry
  this LICENSE even though the license file otherwise ships once.
- Source delivered to the current device through the standard artifact channel; no push/PR/
  external message without explicit per-action approval.
- No artifact is claimed delivered unless it was packaged and handed over in this session.

## First-bundle checklist

- [ ] Source archive (zip) of the worktree, excluding `.tmp-tool-results/`, `reference/`,
      `dist/`, `ACCESS.local.*`, `*.class`, `target/`, `build/`, `.gradle/`, build outputs.
- [ ] `README.md` (current status, layout, how to use).
- [ ] `LICENSE` (Weave custom license, hand-written).
- [ ] `SECURITY-ASSESSMENT.md` (trust boundary, sandbox posture, dependency posture, secrets
      handling, reviewer mode, residual risks).
- [ ] Usage manual entry in the reply (build/run steps; mark unverified where the toolchain
      has not executed it).
