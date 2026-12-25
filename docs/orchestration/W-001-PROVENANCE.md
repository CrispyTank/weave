# W-001 Provenance Recon

Date: 2026-12-23 · Execution agent, worktree `/home/user/Doubao/chats/38461821059222274`.

## Purpose

Determine whether any source for the "Weave" JVM Mixin / class-injection framework exists
on this machine in the session scope, before any harness or characterization work depends
on it. Per ADR-0001, unrelated projects on the machine are out of scope; their code must not
be opened into this tree or copied here.

## Roots searched

| Root | Notes |
| --- | --- |
| `/home/user/Doubao/chats/38461821059222274` | This session worktree (governance docs only) |
| `/home/user/Doubao/chats/*` | Other chat workspaces (11 sibling dirs) |
| `/home/user/work` | Persistent work directory (`horizon`, `sdk`, a patch, a markdown note) |
| `/home/user/.doubao` | Agent runtime metadata for this session |

Out of scope (not searched for source): `/opt`, `/usr`, `/home/user` subtrees not listed
above, and any other mount. Bytecode-library jar lookups were bounded to `/home/user`
(see toolchain audit in `STATUS.md`).

## Probes and observed output

### P1 — Filename glob for `*weave*` (case-insensitive)
- Command:
  `find /home/user/Doubao/chats /home/user/work /home/user/.doubao -iname '*weave*'`
- Observed hits: **none** (exit 0, empty list).

### P2 — Filename glob for `*mixin*` (positive control for traversal)
- Command:
  `find /home/user/Doubao/chats /home/user/work /home/user/.doubao -iname '*mixin*'`
- Observed hits: files under `/home/user/work/horizon/...` only (Rust source, MC mixin
  benchmark java, mixin config json). No `weave`-named file.
- Control result: the `find` traversal reaches real files, so a P1 empty result is not a
  broken-probe artifact.

### P3 — Java sources `*.java`
- Command: `find <roots> -name '*.java'`
- Observed Java source counts by directory:
  | Directory | `*.java` count | Classification |
  | --- | --- | --- |
  | `/home/user/Doubao/chats/38457203285775874/oz` | 351 | Unrelated: OpenZen MC mod + `asm.patchify` Java agent. `settings.gradle` → `rootProject.name = 'OpenZen-1.21.11-NeoForge'`. |
  | `/home/user/work/horizon` | 417 | Unrelated: Rust Cargo workspace (`Cargo.toml`, `crates/`); Java appears only in MC mixin benchmarks/tools. |
  | `/home/user/Doubao/chats/38460272046065154` | 24 | Unrelated: APK/reverse-engineering + bundled Android platform sdk. |
  | `/home/user/Doubao/chats/38461156824589314` | 10 | Unrelated: nxemu emulator skeleton zips/source. |

  No Java source declares itself the Weave framework.

### P4 — Maven / Gradle build files
- Command:
  `find <roots> \( -name pom.xml -o -name build.gradle -o -name build.gradle.kts -o -name settings.gradle \)`
- Observed hits: `/home/user/Doubao/chats/38457203285775874/oz/build.gradle`,
  `.../oz/settings.gradle` only (the unrelated OpenZen project). No build file names a
  Weave module.

### P5 — Content grep for the token `weave`
- Command:
  `grep -ril --include='*.java' --include='*.rs' --include='*.md' --include='*.xml' --include='*.gradle' --include='*.kts' --include='*.toml' --include='*.json' -E '\bweave\b|Weave' <roots>`
- Observed hits:
  - This worktree's own governance docs (`AGENTS.md`, `docs/...`, `ACCESS.local.md`) —
    control hit proving the grep reaches text; these are session docs, not source.
  - `/home/user/.doubao/agent_mode/workspace/.sessions/38461821059222274/...` — this
    orchestration session's assignment/board metadata, not source.
  - `/home/user/Doubao/chats/38460272046065154/sdk/plat/android-35/data/res/values/config.xml`
    — match is the substring "weaver" in "gatekeeper / weaver credentials" (line 1527);
    unrelated Android platform resource.
- Control result: grep returns real matches; the only project-source matches are unrelated
  substrings, not Weave declarations.

### P6 — Sparse sibling chat dirs
- Command: `find <sparse dir> -maxdepth 3` for the 7 dirs holding only state.
- Observed: each contains `.tmp-tool-results/` (shell history) or `.playwright-cli/`
  session state; no source, build file, or archive.

## Positive controls summary

| Control | Probe | Result |
| --- | --- | --- |
| Filename traversal works | P2 `*mixin*` | Real files returned under `work/horizon` |
| Content grep works | P5 | Matches in this worktree's own docs returned |
| Empty-result trust | P1 `*weave*` | Empty despite working traversal (P2 control) |

## Provenance conclusion

`ABSENT: Weave / JVM Mixin / class-injection framework source — scope:
/home/user/Doubao/chats/38461821059222274, /home/user/Doubao/chats/*, /home/user/work,
/home/user/.doubao — probe: `find ... -iname '*weave*'`, `find ... -name '*.java'`,
`find ... -name pom.xml/build.gradle*`, content grep `\bweave\b|Weave` — positive control:
P2 filename mixin hits and P5 doc-content hits both confirmed probes functional; no Weave
source located in searched scope.`

No Weave source was found in the searched roots. The only Mixin/ASM/Java-injection code
present belongs to unrelated prior projects (OpenZen NeoForge mod, Horizon Rust/MC
benchmarks, nxemu, APK/RE work), which are out of scope and were not copied into this tree.
Framework source location remains **TBD**; if a Weave archive or repo URL is supplied in a
later workstream, provenance must be re-reconciled against that explicit input.

> Post-scaffold note (W-001 review): filename searches for `*weave*` now also return this
> project's own package dirs `src/demo/java/weave` and `src/test/java/weave`. These are the
> scaffold's own namespace, not framework source; the ABSENT conclusion above concerns Weave
> framework source only.
