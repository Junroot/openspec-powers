#!/usr/bin/env bash
# Build the eval workspace in the current (empty) directory.
# Usage: scaffold.sh FIXTURE CHANGE CURRENT_PATH APPROVE TOOL_DIR   ("-" means none)
set -euo pipefail

fixture=$1 change=$2 current_path=$3 approve=$4 tool_dir=$5
here=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
repo=$(dirname "$here")

# The scaffold writes ~/.mavenrc below; never replace a real one (every later Maven build would pick it up).
if [ -e "$HOME/.mavenrc" ] || [ -L "$HOME/.mavenrc" ]; then
  echo "scaffold: $HOME/.mavenrc already exists; refusing to overwrite it (run the scaffold with a throwaway HOME)" >&2
  exit 1
fi

cp -R "$here/fixtures/$fixture/." .
rm -rf target

if [ "$change" != "-" ]; then
  mkdir -p "openspec/changes/$change"
  cp -R "$here/changes/$fixture/$change/." "openspec/changes/$change/"
fi

mkdir -p .mvn
# The Kotlin compile daemon writes under the real user's ~/Library and binds a port, which the run's OS sandbox
# denies; compile in process instead (Java builds ignore the property).
printf '%s\n' '-o' '-Dmaven.repo.local=.m2/repository' "-Dmaven.repo.local.tail=$tool_dir/m2" \
  '-Dkotlin.compiler.daemon=false' > .mvn/maven.config

# mvn sources ~/.mavenrc: pin the JDK, and make Mockito attach as an agent with a tmpdir the sandbox allows.
mockito=$(find "$tool_dir/m2/org/mockito/mockito-core" -name 'mockito-core-*.jar' ! -name '*-sources.jar' ! -name '*-javadoc.jar' 2>/dev/null | sort | tail -n 1 || true)
if [ -z "$mockito" ]; then
  echo "scaffold: no mockito-core jar under $tool_dir/m2/org/mockito/mockito-core (run preflight to warm the toolchain)" >&2
  exit 1
fi
{
  printf 'export JAVA_HOME=%s/jdk\n' "$tool_dir"
  printf '%s\n' "export JAVA_TOOL_OPTIONS=\"\${JAVA_TOOL_OPTIONS:+\$JAVA_TOOL_OPTIONS }-javaagent:$mockito -Djava.io.tmpdir=\$TMPDIR\""
} > "$HOME/.mavenrc"

export GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null
git init -q
git add -A
git -c user.name=eval -c user.email=eval@example.invalid commit -q -m "Initial commit"

if [ "$approve" = "1" ]; then
  # Approval needs a research summary and a passing review of the current files, so the scaffold writes both.
  note=$(python3 "$repo/scripts/osp_cli.py" research-start "openspec/changes/$change" | head -n 1)
  printf '\n## Summary\n\nNone found: seeded for evaluation.\n' >> "$note"
  review=$(python3 "$repo/scripts/osp_cli.py" review-start "openspec/changes/$change" --new)
  printf 'Verdict: pass\n' >> "$review"
  python3 "$repo/scripts/osp_cli.py" approve "openspec/changes/$change" >/dev/null
fi
if [ "$current_path" != "-" ]; then
  python3 "$repo/scripts/osp_cli.py" set-current "$change" --path "$current_path" --root . >/dev/null
fi
