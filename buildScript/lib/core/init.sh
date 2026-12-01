#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=common.sh
source "$SCRIPT_DIR/common.sh"

FETCH_ARGS=()
INIT_ARGS=()
for arg in "$@"; do
  case "$arg" in
    --skip-fetch|--local) FETCH_ARGS+=("--skip-fetch") ;;
    --force-tools)        INIT_ARGS+=("--force-tools") ;;
    -h|--help)
      echo "Usage: $(basename "$0") [--skip-fetch] [--force-tools]"
      exit 0
      ;;
    *) die "Unknown option: $arg" ;;
  esac
done

bash "$SCRIPT_DIR/get_source.sh" "${FETCH_ARGS[@]}"

[ -f "$LIBCORE_DIR/go.mod" ] || die "libcore/go.mod not found at $LIBCORE_DIR"
bash "$LIBCORE_DIR/init.sh" "${INIT_ARGS[@]}"
