# ADR-0003: Toolchain Baseline — JDK 17 and Above

Status: accepted

Date: 2026-12-24

## Context

The PATH-default Java is a JRE-only OpenJDK 11.0.33; no compiler or build runner is on PATH.
An off-PATH Temurin JDK 17.0.21.1 exists at
`/home/user/jdk/jdk-17.0.21.1+2/` and was used only as a compile/smoke probe in W-002. The
principal decided on 2026-12-24: the JDK must support 17 and above.

## Decision

1. Source and bytecode baseline is **Java 17**: compile with `--release 17` (bytecode version
   61), and the framework must run on JDK 17 and any newer JDK; no feature or API below/above
   the 17 baseline is silently assumed without a recorded reason.
2. The off-PATH JDK 17.0.21.1 is adopted as the baseline build/compile toolchain for this
   sandbox. It is no longer a verification-only probe. The PATH Java 11 JRE cannot run
   version-61 classes and is not a supported runtime.
3. Any build script or recorded command must pin the JDK 17 toolchain explicitly; `JAVA_HOME`
   and PATH assumptions are not relied on.
4. Bytecode transformation dependencies (ASM / Javassist / ByteBuddy) are not yet resolved;
   their version and license posture are recorded as a separate open decision when the core
   transform pipeline needs one.

## Consequences

- W-DEFER-001 (toolchain adoption) is closed by this decision; no open-ended "JDK adoption"
  deferral remains.
- Compiled build outputs stay out of the source tree and delivery zip.
- If a later JDK 18–21 language/runtime feature is considered, its compatibility with the 17
  baseline must be stated explicitly before use.
