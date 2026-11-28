#!/usr/bin/env bash
set -euo pipefail

for engine in .agents .claude; do
  for skill in pdh pdh-update; do
    link="$engine/skills/$skill"
    expected="../../pdh/skills/$skill"
    if [ ! -L "$link" ] || [ "$(readlink "$link")" != "$expected" ] || [ ! -f "$link/SKILL.md" ]; then
      echo "Invalid PDH skill link: $link" >&2
      exit 1
    fi
  done
done
