#!/usr/bin/env bash
# Grep the whole tree for any leftover "sheahorn" reference.
# Covers tracked text files; run from the project root.
set -euo pipefail

grep -rn 'sheahorn' . \
    --include='*.java' \
    --include='*.xml' \
    --include='*.properties' \
    --include='*.md' \
    --include='*.sh' \
    --include='*.html' \
    --exclude-dir='.git' \
    --exclude-dir='target' \
    2>/dev/null || true
