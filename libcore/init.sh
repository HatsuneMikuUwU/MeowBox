#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=../buildScript/lib/core/common.sh
source "$SCRIPT_DIR/../buildScript/lib/core/common.sh"

FORCE_TOOLS="${CORE_FORCE_TOOLS:-0}"
for arg in "$@"; do
  case "$arg" in
    --force-tools) FORCE_TOOLS=1 ;;
    -h|--help)
      echo "Usage: $(basename "$0") [--force-tools]"
      exit 0
      ;;
    *) die "Unknown option: $arg" ;;
  esac
done

setup_go_env

cd "$LIBCORE_DIR"

if [ "$FORCE_TOOLS" = "1" ] || ! command -v gomobile >/dev/null 2>&1 || ! command -v gobind >/dev/null 2>&1; then
  log_step "Installing gomobile & gobind (${GOMOBILE_VERSION})"
  go install "github.com/sagernet/gomobile/cmd/gomobile@${GOMOBILE_VERSION}"
  go install "github.com/sagernet/gomobile/cmd/gobind@${GOMOBILE_VERSION}"
else
  log_info "gomobile & gobind already installed in $GOPATH/bin (use --force-tools to reinstall)"
fi

log_step "Syncing libcore Go modules"
go mod edit -droprequire github.com/sagernet/gvisor || true
go mod tidy
go get "github.com/sagernet/gomobile/bind@${GOMOBILE_VERSION}"
