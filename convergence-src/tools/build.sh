#!/bin/bash
# Build custom mods: tools/build.sh <mod>...   Needs JDK 21 or newer. On Windows run it from Git Bash.
# Paths come from the instance location; set PRISM_DATA if the repo is not inside Prism's instances folder.
set -e
SRC="$(cd "$(dirname "$0")/.." && pwd)"
INST="$(dirname "$SRC")"
MODS="${PACK_MODS:-$INST/minecraft/mods}"  # in a git worktree: the live instance's mods folder
P="${PRISM_DATA:-$(dirname "$(dirname "$INST")")}/libraries"
SEP=":"; native() { cat; }
if command -v cygpath >/dev/null; then
  SEP=";"; native() { cygpath -m -f -; }
  MODS="$(cygpath -m "$MODS")"; SRC="$(cygpath -m "$SRC")"; INST="$(cygpath -m "$INST")"; P="$(cygpath -m "$P")"
fi
NF="$P/net/neoforged/neoforge/21.1.268"
for need in "$NF/neoforge-21.1.268-client.jar" "$MODS"/create-1.21.1-*.jar; do
  [ -f "$need" ] || { echo "missing: $need (launch the instance once in Prism first)" >&2; exit 1; }
done
# order matters: the patched NeoForge client has to come before the plain Minecraft jar
CP="$( { printf '%s\n' "$NF"/neoforge-21.1.268-{client,universal}.jar "$P"/net/minecraft/client/1.21.1-*/client-1.21.1-*-srg.jar \
           "$MODS"/create-1.21.1-*.jar
         find "$P" -name '*.jar' ! -name '*installer*' ! -path '*/net/minecraft/client/*' ! -path '*/neoforge/21.1.268/*' \
           ! -path '*fancymodloader*/10.*' ! -path '*fancymodloader*/4.0.44*'; } | native | tr '\n' "$SEP")"
# Create's own classes extend Ponder's, which ships inside the Create jar. MixinExtras ships inside NeoForge
JIJ="$(mktemp -d)"; (cd "$JIJ" && for j in "$MODS"/create-1.21.1-*.jar "$NF"/neoforge-21.1.268-universal.jar; do jar --extract --file "$j" META-INF/jarjar; done)
command -v cygpath >/dev/null && JIJW="$(cygpath -m "$JIJ")" || JIJW="$JIJ"
for j in "$JIJW"/META-INF/jarjar/*.jar; do CP="$CP$SEP$j"; done
ARGS="$(mktemp)"; trap 'rm -rf "$ARGS" "$JIJ"' EXIT
cd "$SRC"
for m in "$@"; do
  rm -rf "$m/classes"; mkdir -p "$m/classes"
  # argument file: the classpath is longer than Windows allows on a command line
  # optional "$m/deps": globs of mod jars (in minecraft/mods) this mod compiles against
  XCP=""; [ -f "$m/deps" ] && while read -r g; do case "$g" in
    "") ;;
    connector:*) for j in "$INST"/minecraft/.cache/connector/${g#*:}; do XCP="$XCP$j$SEP"; done ;;  # a Fabric mod as Connector rewrote it at the last launch
    inside:*) j="${g#inside:}"; (cd "$JIJ" && jar --extract --file "$(echo "$MODS"/${j%%:*})" META-INF/jars META-INF/jarjar); for k in "$JIJW"/META-INF/jar*/${j#*:}; do XCP="$XCP$k$SEP"; done ;;  # a jar inside a mod jar
    *) for j in "$MODS"/$g; do XCP="$XCP$j$SEP"; done ;;
  esac; done < <(tr -d '\r' < "$m/deps")
  # optional "$m/stubs": classes only to compile against, they do not go into the jar
  if [ -d "$m/stubs" ]; then ST="$JIJW/stubs-$m"; mkdir -p "$ST"; javac --release 21 -proc:none -nowarn -d "$ST" $(find "$m/stubs" -name '*.java'); XCP="$XCP$ST$SEP"; fi
  { printf -- '-cp "%s"\n' "$XCP$CP"; find "$m/src" -name '*.java' | sed 's/.*/"&"/'; } > "$ARGS"
  javac --release 21 -proc:none -nowarn -encoding UTF-8 -d "$m/classes" "@$(command -v cygpath >/dev/null && cygpath -m "$ARGS" || echo "$ARGS")"
  cp -r "$m/res/." "$m/classes/"
  (cd "$m/classes" && jar --create --file "../$m.jar" .)
  echo "built $m.jar"
done
