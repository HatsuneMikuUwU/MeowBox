#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=../buildScript/lib/core/common.sh
source "$SCRIPT_DIR/../buildScript/lib/core/common.sh"

setup_go_env
setup_ndk_env
require_cmd gomobile "Run './buildScript/lib/core.sh init' first to install gomobile."

TARGET="$(normalize_target "${CORE_TARGET:-android}")"
LDFLAGS="-buildid= -checklinkname=0 -X github.com/sagernet/sing-box/constant.Version=${CORE_VERSION#v}"
if [ "${CORE_DEBUG:-0}" != "1" ]; then
  LDFLAGS="-s -w $LDFLAGS"
fi

export CGO_ENABLED=1
export GO386=softfloat
export CGO_LDFLAGS="${CGO_LDFLAGS:-} -Wl,-z,max-page-size=16384"

cd "$LIBCORE_DIR"

log_step "Building libcore.aar (sing-box ${CORE_VERSION#v}, target=${TARGET}, api=${ANDROID_MIN_API})"
gomobile bind -v \
  -target="$TARGET" \
  -androidapi="${ANDROID_MIN_API:-24}" \
  -o libcore.aar \
  -trimpath \
  -buildvcs=false \
  -ldflags="$LDFLAGS" \
  -tags="$CORE_TAGS" \
  .

mkdir -p "$CORE_OUT_DIR"
cp -f libcore.aar "$CORE_OUT_DIR/libcore.aar"
log_info "Installed $(cd "$CORE_OUT_DIR" && pwd)/libcore.aar"
