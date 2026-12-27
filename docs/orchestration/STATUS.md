# Orchestration Status

## Environment facts (verified 2026-12-23)

- OS: Ubuntu 22.04 (jammy), Linux x86_64, shell `/bin/bash`.
- Java: OpenJDK 11.0.33 JRE on PATH; no `javac`, `mvn`, `gradle` on PATH.
- Off-PATH JDK: Temurin JDK 17.0.21.1 exists at
  `/home/user/jdk/jdk-17.0.21.1+2/`; not on PATH, `JAVA_HOME` unset, not adopted.
- Network: Maven Central 200, GitHub 200, Adoptium API 200; Ubuntu archive root 403 but
  `dists/jammy/Release` 200 (partially reachable).
- Tools: git 2.34.1, tmux present.
- Source provenance: no Weave tree in this session; other chat workspaces hold unrelated
  projects and are out of scope.

## W-001 re-audit (verified 2026-12-23, execution session)

> Fresh probes run by execution agent W-001. Every line below is tied to a captured command in
> `docs/orchestration/W-001-FINDINGS.md`.

### OS / shell
- Ubuntu 22.04.5 LTS (jammy), kernel 6.6.95.bck.4-rc6-amd64, x86_64; shell `/bin/bash` 5.1.16.
- git 2.34.1; tmux `/usr/bin/tmux`. Worktree is **not** a git repository (`git rev-parse` → fatal).

### Java toolchain
- Default Java on PATH: `/usr/bin/java` → `/usr/lib/jvm/java-11-openjdk-amd64/bin/java`;
  `java -version` → OpenJDK 11.0.33.1 (JRE). JVM `bin/` contains only `java jjs keytool
  pack200 rmid rmiregistry unpack200` — **no `javac`**.
- PATH compilers/build tools: `javac`, `mvn`, `gradle`, `ecj`, `kotlinc`, `scala`,
  `scalac`, `clojure` → all **not found** (`which`/`type` return exit 1).
- `JAVA_HOME` is unset; `~/.m2` and `~/.gradle` do not exist.
- Off-PATH Temurin JDK 17 install at `/home/user/jdk/jdk-17.0.21.1+2/`; its
  `bin/javac -version` → `javac 17.0.21.1`. Not on PATH, not used to build anything in this
  session. JDK acquisition / toolchain selection remains deferred (W-DEFER-001).
- Bytecode libraries: bounded `find` under `/home/user` for `asm-*.jar`, `javassist-*.jar`,
  `byte-buddy*.jar`, `sponge-mixin*.jar` → **no hits**.

### Network (fresh HTTP status, 12s timeout)
| Endpoint | Probe | Status |
| --- | --- | --- |
| Maven Central | `https://repo1.maven.org/maven2/` | 200 |
| Maven Central artifact | `https://repo1.maven.org/maven2/org/ow2/asm/asm/` | 200 |
| GitHub | `https://github.com/` | 200 |
| Adoptium API | `https://api.adoptium.net/v3/info/available_releases` | 200 |
| Ubuntu archive root | `https://archive.ubuntu.com/ubuntu/` | 403 |
| Ubuntu archive release file | `http(s)://archive.ubuntu.com/ubuntu/dists/jammy/Release` | 200 |

Note: Ubuntu archive root is 403 but the jammy Release file fetches 200; treat the mirror as
partially reachable, not fully blocked.

## Principal decisions (2026-12-24)

- **Posture (ADR-0002):** Weave is authored from scratch in this tree; no upstream repository
  URL or archive will be supplied, and provenance reconciliation is out of scope.
- **Toolchain baseline (ADR-0003):** Java 17 baseline (`--release 17`, bytecode v61); must
  run on JDK 17 and newer. The off-PATH Temurin JDK 17.0.21.1 at
  `/home/user/jdk/jdk-17.0.21.1+2/` is the adopted baseline compiler for this sandbox; the
  PATH Java 11 JRE is not a supported runtime. W-DEFER-001 is closed.
- 2026-12-27 — W-1.1 recon refresh on loader 2.0.0 `53ba8d9`
  (`docs/orchestration/W-1.1-LOADER-RECON.md`): offline joint `build.sh` compiles clean and
  `TestSuite` reports 234 CHECK OK / 0 fail; SPI and adapter unchanged; vendor sources match this
  tree at pinned commit `9fd209a`; new loader-side layers are version profiles, cross-loader API
  shims, Kotlin entrypoint resolver and offline Kotlin vendor. Real weave-pipeline injection against
  a real MC target remains pending; legacy Forge out of scope.
- 2026-12-24 — 1.0 scope (ADR-0004): loader-agnostic core; ASM 9.7 vendored at
  `libs/asm-9.7.jar` (BSD-3-Clause, sha1 `073d7b3086e14beb604ced229c302feff6449723`);
  1.0 verified against a synthetic MC-mod-like target. Real mod-loader runtime injection is
  deferred to W-1.1 pending the real Minecraft/mod environment.
