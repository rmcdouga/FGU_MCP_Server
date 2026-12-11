#!/usr/bin/env bash
# acp-tap.sh: log ACP JSON-RPC traffic and start the agent with a minimal environment.
# The log contains file contents and command output. Keep it private and delete it after use.
set -euo pipefail
LOG_DIR="${HOME}/.acp-tap"
mkdir -p "$LOG_DIR" && chmod 700 "$LOG_DIR"
STAMP="$(date +%Y%m%d-%H%M%S)"
AGENT="/opt/homebrew/bin/copilot"   # absolute path to the pinned agent binary

exec env -i \
  HOME="$HOME" PATH="/usr/local/bin:/usr/bin:/bin:/opt/homebrew/bin" LANG="${LANG:-C.UTF-8}" TERM=dumb \
  bash -c 'tee -a "$1/in-$2.jsonl" | "$3" --acp | tee -a "$1/out-$2.jsonl"' \
  _ "$LOG_DIR" "$STAMP" "$AGENT"