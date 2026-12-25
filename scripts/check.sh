#!/usr/bin/env bash
#
# W-003 compile gate: compile framework core, demo targets, and harness
# skeletons under the JDK 17+ baseline (ADR-0003) with -Xlint:all clean.
#
# Scope: compile only. No build output is written under the source tree or any
# delivery bundle; classes go to a private /tmp dir that is removed on exit.
#
# Toolchain resolution (pinned, overridable):
#   WEAVE_JDK_HOME  JDK 17 home containing bin/javac and bin/java
#                   (default: the recorded baseline toolchain)
#   JAVAC           explicit javac executable (overrides WEAVE_JDK_HOME/bin/javac)
#   JAVA            explicit java executable (reserved for later smoke runs)
#
# Exit non-zero if any source is missing, the compiler is unavailable, or the
# compile/lint step fails.

set -euo pipefail

WORKTREE="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

: "${WEAVE_JDK_HOME:=/home/user/jdk/jdk-17.0.21.1+2}"
JAVAC="${JAVAC:-$WEAVE_JDK_HOME/bin/javac}"
JAVA="${JAVA:-$WEAVE_JDK_HOME/bin/java}"

if [[ ! -x "$JAVAC" ]]; then
    echo "check.sh: javac not found or not executable: $JAVAC" >&2
    echo "check.sh: set WEAVE_JDK_HOME or JAVAC to a JDK 17+ compiler." >&2
    exit 2
fi

echo "check.sh: worktree=$WORKTREE"
echo "check.sh: javac=$JAVAC"
"$JAVAC" -version

# Private output dir under /tmp; never inside the source tree.
OUT="$(mktemp -d /tmp/weave-check.XXXXXX)"
trap 'rm -rf "$OUT"' EXIT

mapfile -t SOURCES < <(find \
    "$WORKTREE/src/main/java" \
    "$WORKTREE/src/demo/java" \
    "$WORKTREE/src/test/java" \
    -name '*.java' -type f | sort)

if [[ ${#SOURCES[@]} -eq 0 ]]; then
    echo "check.sh: no Java sources found under src/main, src/demo, src/test." >&2
    exit 2
fi

ASM_JAR="$WORKTREE/libs/asm-9.7.jar"
if [[ ! -f "$ASM_JAR" ]]; then
    echo "check.sh: ASM jar not found: $ASM_JAR" >&2
    exit 2
fi

echo "check.sh: compiling ${#SOURCES[@]} source(s) -> $OUT"
"$JAVAC" --release 17 -Xlint:all -cp "$ASM_JAR" -d "$OUT" "${SOURCES[@]}"

echo "check.sh: compile clean (--release 17 -Xlint:all)."
