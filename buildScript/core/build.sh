#!/usr/bin/env bash
# Build native libcore.aar using gomobile and install it into app/libs/libcore.aar.
#
# Usage:
#   buildScript/core/build.sh [--init] [--test] [--init-only]
#
# Flags:
#   --init       Sync patched core sources, install gomobile/gobind, and run go mod tidy
#   --init-only  Run --init steps and exit without building libcore.aar
#   --test       Run Go unit tests before building libcore.aar
set -euo pipefail

CORE_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=buildScript/common.sh
source "$CORE_DIR/../common.sh"

DO_INIT=0
INIT_ONLY=0
DO_TEST=0

for arg in "$@"; do
  case "$arg" in
    --init) DO_INIT=1 ;;
    --init-only) DO_INIT=1; INIT_ONLY=1 ;;
    --test) DO_TEST=1 ;;
    *) die "Unknown argument: $arg" ;;
  esac
done

setup_go_env

if [ "$DO_INIT" -eq 1 ]; then
  bash "$CORE_DIR/sync.sh"

  log_info "Installing gomobile & gobind (${GOMOBILE_VERSION})..."
  mkdir -p "$GOPATH/bin"
  go install "github.com/sagernet/gomobile/cmd/gomobile@${GOMOBILE_VERSION}"
  go install "github.com/sagernet/gomobile/cmd/gobind@${GOMOBILE_VERSION}"

  log_info "Tidying libcore/go.mod..."
  pushd "$REPO_ROOT/libcore" >/dev/null
  go mod edit -droprequire github.com/sagernet/gvisor || true
  go mod tidy
  go get "github.com/sagernet/gomobile/bind@${GOMOBILE_VERSION}"
  popd >/dev/null

  log_ok "Core toolchain initialized."
  if [ "$INIT_ONLY" -eq 1 ]; then
    exit 0
  fi
fi

if [ "$DO_TEST" -eq 1 ]; then
  bash "$CORE_DIR/test.sh"
fi

setup_android_ndk
require_cmd gomobile

export CGO_ENABLED=1
export GO386=softfloat
export CGO_LDFLAGS="${CGO_LDFLAGS:-} -Wl,-z,max-page-size=16384"

log_info "Building libcore.aar (sing-box ${CORE_VERSION}, android-${ANDROID_MIN_API})..."
pushd "$REPO_ROOT/libcore" >/dev/null
gomobile bind -v -target=android -androidapi="$ANDROID_MIN_API" -o libcore.aar -trimpath -buildvcs=false \
  -ldflags="-s -w -buildid= -checklinkname=0 -X github.com/sagernet/sing-box/constant.Version=${CORE_VERSION#v}" \
  -tags="$CORE_TAGS" .
popd >/dev/null

OUT_DIR="$REPO_ROOT/app/libs"
mkdir -p "$OUT_DIR"
cp -f "$REPO_ROOT/libcore/libcore.aar" "$OUT_DIR/libcore.aar"
log_ok "Installed $OUT_DIR/libcore.aar"
