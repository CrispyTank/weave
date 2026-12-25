# W-001 Findings

Date: 2026-12-23 · Worktree `/home/user/Doubao/chats/38461821059222274`.

## What was done

1. Read goal, governance, ADR-0001, active context, and module docs before acting.
2. Ran provenance recon over the session worktree, sibling chat dirs, `~/work`, and
   `~/.doubao`; recorded probes, hits, positive controls, and an `ABSENT` conclusion in
   `W-001-PROVENANCE.md`.
3. Audited the local Java/toolchain and network; appended fresh facts to `STATUS.md`
   (append only; prior verified entries retained).
4. Scaffolded `src/test/` and `src/demo/` with plain POJO targets and placeholder test
   skeletons; wrote the harness surface contract in `W-001-HARNESS-CONTRACT.md` and
   matching notes in `docs/modules/harness.md` and `framework-under-test.md`.
5. No framework production code was invented; no code was copied from unrelated workspaces;
   no git push/merge/PR/deletion/external action was taken.

## What was actually run (commands + observed output)

| Probe | Observed result |
| --- | --- |
| `uname -a` / `cat /etc/os-release` | Ubuntu 22.04.5 LTS jammy, kernel 6.6.95…amd64, x86_64 |
| `bash --version` | GNU bash 5.1.16(1) |
| `git --version` / `which tmux` | git 2.34.1; tmux `/usr/bin/tmux` |
| `java -version` | OpenJDK 11.0.33.1 (JRE), `/usr/lib/jvm/java-11-openjdk-amd64/bin/java` |
| `which javac mvn gradle ecj kotlinc` | all not found (exit 1) |
| `ls /usr/lib/jvm/java-11-openjdk-amd64/bin/` | `java jjs keytool pack200 rmid rmiregistry unpack200` only; no `javac` |
| `type -a javac mvn gradle ecj kotlinc scala scalac clojure` | not found for each |
| `ls /home/user/.m2 /home/user/.gradle` | both do not exist |
| `/home/user/jdk/jdk-17.0.21.1+2/bin/javac -version` | `javac 17.0.21.1` (Temurin 17.0.21.1+2); not on PATH, `JAVA_HOME` unset |
| `find /home/user -iname 'asm-*.jar' -o -iname 'javassist-*.jar' -o -iname 'byte-buddy*.jar' -o -iname 'sponge-mixin*.jar'` | zero hits |
| `which omp` | not found |
| `git rev-parse --is-inside-work-tree` | fatal: not a git repository |
| `find <roots> -iname '*weave*'` | empty |
| `find <roots> -iname '*mixin*'` | hits under `/home/user/work/horizon` (control) |
| `find <roots> -name '*.java'` | 351 (OpenZen oz), 417 (horizon), 24 (apk/sdk), 10 (nxemu) — unrelated |
| `find <roots> -name pom.xml -o -name build.gradle*` | only `oz/build.gradle`, `oz/settings.gradle` |
| `grep -rilE '\bweave\b|Weave' <roots>` | own session docs + session metadata + one Android "weaver" substring |
| Network: Maven Central root + `/org/ow2/asm/asm/` | 200 / 200 |
| Network: GitHub | 200 |
| Network: Adoptium API | 200 |
| Network: Ubuntu archive root / `dists/jammy/Release` | root 403; Release 200 (http and https) |

Full probe detail and root list: `W-001-PROVENANCE.md`; toolchain/network table:
`STATUS.md` (W-001 re-audit section).

## What was NOT verified (do not treat as passing)

- No Java compilation, no class load, no test execution, no assertion observed. Every
  planned test in `W-001-HARNESS-CONTRACT.md` is **NOT EXECUTED**.
- No Weave framework behavior was exercised; no source exists in searched scope to exercise.
- Bytecode validity after any transform was not checked (no transform, no verifier run).
- The off-PATH Temurin JDK 17 was only version-probed; it was not used to build or run
  anything, and its bytecode-target/toolchain compatibility with the harness was not assessed.
- Provenance outside the four listed roots was not searched.
- Reachable mirrors were not actually fetched from; only HTTP status was captured.

## Unexpected discoveries

- An off-PATH Temurin JDK 17 install exists at `/home/user/jdk/...`; the prior baseline
  fact "no JDK on disk" is imprecise. PATH-default Java is JRE-only, but a compiler exists
  outside PATH.
- The machine holds unrelated Mixin/ASM/injection-adjacent code (OpenZen `asm.patchify`
  agent, Horizon Rust + MC mixin benchmarks, nxemu, APK/RE). These are unrelated prior
  projects and were kept out of this tree.
- Ubuntu archive returns 403 at the root but 200 for the jammy Release file; the mirror is
  partially reachable rather than fully blocked.

## Open risks

- If Weave source/URL is supplied later, demo targets and contract assertions may need to
  align to the real public/internal surface names.
- Adopting the off-PATH JDK 17 would revisit the W-DEFER-001 deferral; this needs an
  orchestrator/principal decision before any build tooling is configured.

## Triage

> Triage note (W-001 review): the two MAJOR rows below are engagement/sandbox **context
> conditions** that block the next workstream, not defects in the W-001 delivery.

| Severity | Issue | Evidence pointer |
| --- | --- | --- |
| MAJOR (context condition) | No Weave source located in searched scope; characterization cannot target a real framework. Blocks next workstream; not a delivery defect. | `docs/orchestration/W-001-PROVENANCE.md` (ABSENT line) |
| MAJOR (context condition) | No compiler/build runner on PATH (JRE-only Java 11); scaffold cannot be compiled or tests run. Blocks test execution; not a delivery defect. | `docs/orchestration/STATUS.md` W-001 audit; `which javac mvn gradle` → not found |
| MAJOR | Off-PATH JDK 17 contradicts prior "no JDK on disk" baseline; adoption decision deferred to orchestrator. | `STATUS.md` audit; `/home/user/jdk/jdk-17.0.21.1+2/bin/javac -version` → 17.0.21.1 |
| MINOR | Ubuntu archive partially reachable (root 403, Release 200); earlier "403" note is partial. | `STATUS.md` network table |
| MINOR | No ASM/Javassist/ByteBuddy/mixin jars on disk; dependencies must resolve from Maven Central when toolchain lands. | bounded `find` zero hits in `STATUS.md` audit |
| MINOR | Maven Central / GitHub / Adoptium reachable (200) but not exercised for dependency fetch. | `STATUS.md` network table |
