#!/usr/bin/env zsh

set -euo pipefail

exec wiremock \
  --port 18766 \
  --bind-address 127.0.0.1 \
  --proxy-all "http://127.0.0.1:18765" \
  --record-mappings