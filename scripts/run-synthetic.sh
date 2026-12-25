#!/usr/bin/env bash
#
# W-1.0 synthetic-target verification: compile main + demo sources under the
# JDK 17 baseline with the vendored ASM jar on the classpath, then run the
# SyntheticVerificationRunner against the synthetic MC-mod-like target in an
# isolated loader. Non-zero exit on any failed observation.
#
# Build outputs go to a private /tmp dir removed on exit; nothing is written
# under the source tree or any delivery bundle.

set -euo pipefail

WORKTREE="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

: "${WEAVE_JDK_HOME:=/home/user/jdk/jdk-17.0.21.1+2}"
JAVAC="${JAVAC:-$WEAVE_JDK_HOME/bin/javac}"
JAVA="${JAVA:-$WEAVE_JDK_HOME/bin/java}"
ASM_JAR="$WORKTREE/libs/asm-9.7.jar"

if [[ ! -x "$JAVAC" ]]; then
    echo "run-synthetic.sh: javac not found or not executable: $JAVAC" >&2
    exit 2
fi
if [[ ! -x "$JAVA" ]]; then
    echo "run-synthetic.sh: java not found or not executable: $JAVA" >&2
    exit 2
fi
if [[ ! -f "$ASM_JAR" ]]; then
    echo "run-synthetic.sh: ASM jar not found: $ASM_JAR" >&2
    exit 2
fi

echo "run-synthetic.sh: worktree=$WORKTREE"
echo "run-synthetic.sh: javac=$JAVAC"
"$JAVAC" -version

OUT="$(mktemp -d /tmp/weave-synth.XXXXXX)"
trap 'rm -rf "$OUT"' EXIT

mapfile -t SOURCES < <(find \
    "$WORKTREE/src/main/java" \
    "$WORKTREE/src/demo/java" \
    -name '*.java' -type f | sort)

if [[ ${#SOURCES[@]} -eq 0 ]]; then
    echo "run-synthetic.sh: no Java sources found under src/main, src/demo." >&2
    exit 2
fi

echo "run-synthetic.sh: compiling ${#SOURCES[@]} source(s) -> $OUT"
"$JAVAC" --release 17 -Xlint:all -cp "$ASM_JAR" -d "$OUT" "${SOURCES[@]}"

echo "run-synthetic.sh: running synthetic verification"
"$JAVA" -cp "$ASM_JAR:$OUT" weave.synthetic.SyntheticVerificationRunner
