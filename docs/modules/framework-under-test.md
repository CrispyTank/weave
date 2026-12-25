# Module: Framework Under Test (Weave)

## FOR
- The JVM Mixin / class-injection framework, authored from scratch in this tree: transformer
  pipeline, injection / interception points, accessor / invoker behavior, class-loading and
  reload semantics, target-class bytecode integrity after transformation.
- Characterization of correct behavior for each exposed surface.

## NOT FOR
- Other unrelated workspaces on the machine.
- Upstream provenance reconciliation (no upstream source exists for this project; ADR-0002).

## Components
- Framework source: `src/main/java/weave/` (authored here; W-1.0 core pipeline landed).
- Demo targets: `src/demo/java/weave/demo/`; synthetic target + runner:
  `src/demo/java/weave/synthetic/`; harness skeletons: `src/test/java/weave/harness/`.
- Surface contract: `docs/orchestration/W-001-HARNESS-CONTRACT.md`.

## Evolution

### Active
- W-1.1: adapter seam to the real custom loader; real Minecraft/mod target verification.
- Harness suite: turn the placeholder skeleton assertions into executed tests behind the gate.

### Deferred / Obsolete
- Bytecode-transform dependency: ASM 9.7 vendored in W-1.0 (BSD-3-Clause); Javassist /
  ByteBuddy not used.
