#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=common.sh
source "$SCRIPT_DIR/common.sh"

while [ $# -gt 0 ]; do
  case "$1" in
    --target)
      [ $# -ge 2 ] || die "--target requires an argument (e.g. arm64, all)"
      export CORE_TARGET="$(normalize_target "$2")"
      shift 2
      ;;
    --target=*)
      export CORE_TARGET="$(normalize_target "${1#*=}")"
      shift
      ;;
    --debug)
      export CORE_DEBUG=1
      shift
      ;;
    --out)
      [ $# -ge 2 ] || die "--out requires a directory path"
      export CORE_OUT_DIR="$2"
      shift 2
      ;;
    --out=*)
      export CORE_OUT_DIR="${1#*=}"
      shift
      ;;
    -h|--help)
      echo "Usage: $(basename "$0") [--target all|arm64|arm|386|amd64] [--debug] [--out DIR]"
      exit 0
      ;;
    *) die "Unknown option: $1" ;;
  esac
done

bash "$LIBCORE_DIR/build.sh"
