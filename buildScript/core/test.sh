#!/usr/bin/env bash
# Run Go unit tests for libcore (without naive outbound cgo tag).
set -euo pipefail

CORE_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=buildScript/common.sh
source "$CORE_DIR/../common.sh"

setup_go_env

TEST_TAGS="${CORE_TAGS//,with_naive_outbound/}"
log_info "Running libcore Go tests (tags: ${TEST_TAGS})..."
pushd "$REPO_ROOT/libcore" >/dev/null
go test -v -ldflags="-checklinkname=0" -tags "$TEST_TAGS" ./...
popd >/dev/null

log_ok "libcore Go tests passed."
