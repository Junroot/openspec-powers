#!/usr/bin/env bash
# Build the eval workspace in the current (empty) directory.
# Usage: scaffold.sh FIXTURE CHANGE CURRENT_PATH APPROVE TOOL_DIR   ("-" means none)
set -euo pipefail

fixture=$1 change=$2 current_path=$3 approve=$4 tool_dir=$5
here=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
repo=$(dirname "$here")

cp -R "$here/fixtures/$fixture/." .
rm -rf target

if [ "$change" != "-" ]; then
  mkdir -p "openspec/changes/$change"
  cp -R "$here/changes/$fixture/$change/." "openspec/changes/$change/"
fi

mkdir -p .mvn
printf '%s\n' '-o' '-Dmaven.repo.local=.m2/repository' "-Dmaven.repo.local.tail=$tool_dir/m2" > .mvn/maven.config

# mvn sources this file, so builds use the tool dir's JDK whatever PATH or rc files say.
printf 'export JAVA_HOME=%s/jdk\n' "$tool_dir" > "$HOME/.mavenrc"

export GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null
git init -q
git add -A
git -c user.name=eval -c user.email=eval@example.invalid commit -q -m "Initial commit"

if [ "$approve" = "1" ]; then
  python3 "$repo/scripts/osp_cli.py" approve "openspec/changes/$change" --rounds 1 >/dev/null
fi
if [ "$current_path" != "-" ]; then
  python3 "$repo/scripts/osp_cli.py" set-current "$change" --path "$current_path" --root . >/dev/null
fi
