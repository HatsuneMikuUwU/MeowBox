#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=core/common.sh
source "$SCRIPT_DIR/core/common.sh"

usage() {
  cat <<USAGE
MeowBox Native Core Builder (sing-box ${CORE_VERSION#v})

Usage:
  ./buildScript/lib/core.sh [command] [options]
  ./run lib core [command] [options]

Commands:
  all                 Fetch sources, sync Go modules, and build libcore.aar (default)
  dev [opts]          Fast local dev build (keeps local repos if present, defaults to arm64)
  init [opts]         Fetch/patch upstream sources + install gomobile + go mod tidy
  fetch [opts]        Fetch and patch upstream sing-box / juicity / trusttunnel repos
  tidy [opts]         Install gomobile/gobind and sync libcore Go modules
  test [go-args...]   Run libcore Go unit tests with host-compatible build tags
  build [opts]        Compile libcore.aar and install to app/libs/libcore.aar
  doctor              Check Go, NDK, gomobile, upstream checkouts, and libcore.aar status
  clean [--all]       Remove build outputs in libcore/ (and app/libs/libcore.aar with --all)
  help                Show this help message

Common Options:
  --target <abi>      Build ABI target: all (default), arm64, arm, 386, amd64
  --debug             Keep debug symbols (omit -s -w ldflags)
  --skip-fetch        Keep local ../sing-box edits without git fetch/reset
  --force-tools       Reinstall gomobile & gobind even if already installed
  --out <dir>         Override output directory (default: app/libs)

Examples:
  ./buildScript/lib/core.sh dev                     # Fast arm64 build for local device testing
  ./buildScript/lib/core.sh dev --debug             # Fast arm64 build with debug symbols
  ./buildScript/lib/core.sh test                    # Run Go unit tests in libcore/
  ./buildScript/lib/core.sh build --target arm64    # Rebuild only libcore.aar for arm64
  ./buildScript/lib/core.sh doctor                  # Verify local core build environment
USAGE
}

cmd_doctor() {
  log_step "MeowBox Core Builder Environment"
  printf '  %-20s %s\n' "sing-box version:" "v${CORE_VERSION#v}"
  printf '  %-20s %s\n' "gomobile version:" "$GOMOBILE_VERSION"
  printf '  %-20s %s\n' "expected Go:" "$GO_VERSION"
  printf '  %-20s %s\n' "expected NDK:" "$ANDROID_NDK_VERSION (min API ${ANDROID_MIN_API})"
  printf '  %-20s %s\n' "deps root:" "$DEPS_ROOT"
  echo ""

  local ok=1
  if command -v go >/dev/null 2>&1; then
    log_info "go: $(go version)"
    export GOPATH="${GOPATH:-$(go env GOPATH)}"
    export PATH="$GOPATH/bin:$PATH"
  else
    log_err "go: NOT FOUND"
    ok=0
  fi

  for tool in git python3 gomobile gobind; do
    if command -v "$tool" >/dev/null 2>&1; then
      log_info "$tool: $(command -v "$tool")"
    else
      log_warn "$tool: not found in PATH"
    fi
  done

  if (setup_ndk_env >/dev/null 2>&1); then
    setup_ndk_env
    log_info "NDK: $ANDROID_NDK_HOME"
  else
    log_err "NDK: NOT FOUND (expected $ANDROID_NDK_VERSION)"
    ok=0
  fi

  echo ""
  log_step "Upstream Source Checkouts"
  for repo in sing-box sing-juicity sing-trusttunnel; do
    local p="$DEPS_ROOT/$repo"
    if [ -d "$p/.git" ]; then
      local rev dirty=""
      rev="$(git -C "$p" describe --tags --always 2>/dev/null || git -C "$p" rev-parse --short HEAD)"
      if [ -n "$(git -C "$p" status --porcelain 2>/dev/null)" ]; then
        dirty=" (modified)"
      fi
      log_info "$repo: $rev$dirty [$p]"
    else
      log_warn "$repo: missing ($p) — run './buildScript/lib/core.sh fetch'"
    fi
  done

  echo ""
  log_step "Artifacts"
  if [ -f "$CORE_OUT_DIR/libcore.aar" ]; then
    local size
    size="$(du -h "$CORE_OUT_DIR/libcore.aar" | cut -f1)"
    log_info "libcore.aar: present ($size) [$CORE_OUT_DIR/libcore.aar]"
  else
    log_warn "libcore.aar: not built yet [$CORE_OUT_DIR/libcore.aar]"
  fi

  [ "$ok" = "1" ]
}

cmd_test() {
  setup_go_env
  cd "$LIBCORE_DIR"
  log_step "Running libcore Go unit tests"
  go test -v -ldflags="-checklinkname=0" -tags "$CORE_TEST_TAGS" ./... "$@"
}

cmd_clean() {
  local clean_all=0
  for arg in "$@"; do
    case "$arg" in
      --all) clean_all=1 ;;
      *) die "Unknown clean option: $arg" ;;
    esac
  done
  log_step "Cleaning libcore build artifacts"
  rm -f "$LIBCORE_DIR/libcore.aar" "$LIBCORE_DIR/libcore-sources.jar"
  if [ "$clean_all" = "1" ]; then
    rm -f "$CORE_OUT_DIR/libcore.aar"
    log_info "Removed $CORE_OUT_DIR/libcore.aar"
  fi
  log_info "Done"
}

cmd_dev() {
  local has_target=0
  for arg in "$@"; do
    case "$arg" in
      --target|--target=*) has_target=1 ;;
    esac
  done
  if [ "$has_target" = "0" ]; then
    export CORE_TARGET="android/arm64"
  fi

  if [ -d "$DEPS_ROOT/sing-box/.git" ] && [ -d "$DEPS_ROOT/sing-juicity/.git" ] && [ -d "$DEPS_ROOT/sing-trusttunnel/.git" ]; then
    log_info "Using existing upstream checkouts in $DEPS_ROOT"
  else
    bash "$SCRIPT_DIR/core/get_source.sh"
  fi

  if ! command -v gomobile >/dev/null 2>&1 || ! command -v gobind >/dev/null 2>&1; then
    bash "$LIBCORE_DIR/init.sh"
  fi

  bash "$SCRIPT_DIR/core/build.sh" "$@"
}

CMD="${1:-all}"
if [ $# -gt 0 ]; then
  shift
fi

case "$CMD" in
  all)
    bash "$SCRIPT_DIR/core/init.sh"
    bash "$SCRIPT_DIR/core/build.sh" "$@"
    ;;
  dev)
    cmd_dev "$@"
    ;;
  init)
    bash "$SCRIPT_DIR/core/init.sh" "$@"
    ;;
  fetch)
    bash "$SCRIPT_DIR/core/get_source.sh" "$@"
    ;;
  tidy)
    bash "$LIBCORE_DIR/init.sh" "$@"
    ;;
  test)
    cmd_test "$@"
    ;;
  build)
    bash "$SCRIPT_DIR/core/build.sh" "$@"
    ;;
  doctor)
    cmd_doctor
    ;;
  clean)
    cmd_clean "$@"
    ;;
  -h|--help|help)
    usage
    ;;
  *)
    log_err "Unknown command: $CMD"
    echo ""
    usage
    exit 1
    ;;
esac
