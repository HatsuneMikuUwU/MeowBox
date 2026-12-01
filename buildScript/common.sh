#!/usr/bin/env bash
# Shared utilities for MeowBox build scripts.

if [ -n "${_MEOWBOX_COMMON_LOADED:-}" ]; then
  return 0
fi
_MEOWBOX_COMMON_LOADED=1

BUILD_SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$BUILD_SCRIPT_DIR/.." && pwd)"
export BUILD_SCRIPT_DIR REPO_ROOT

# Load centralized versions
# shellcheck source=buildScript/versions.env
source "$BUILD_SCRIPT_DIR/versions.env"

log_info() {
  printf '\033[1;34m>>\033[0m %s\n' "$*"
}

log_ok() {
  printf '\033[1;32m[ok]\033[0m %s\n' "$*"
}

log_warn() {
  printf '\033[1;33m[warn]\033[0m %s\n' "$*" >&2
}

log_err() {
  printf '\033[1;31m[error]\033[0m %s\n' "$*" >&2
}

die() {
  log_err "$@"
  exit 1
}

require_cmd() {
  local cmd="$1"
  command -v "$cmd" >/dev/null 2>&1 || die "Required command '$cmd' not found in PATH."
}

setup_android_sdk() {
  if [ -z "${ANDROID_HOME:-}" ]; then
    local candidate
    for candidate in \
      "${ANDROID_SDK_ROOT:-}" \
      "$HOME/Android/Sdk" \
      "$HOME/.local/lib/android/sdk" \
      "$HOME/Library/Android/sdk"; do
      if [ -n "$candidate" ] && [ -d "$candidate" ]; then
        export ANDROID_HOME="$candidate"
        break
      fi
    done
  fi
}

setup_android_ndk() {
  setup_android_sdk

  local ndk=""
  local candidate
  for candidate in \
    "${ANDROID_HOME:-}/ndk/${ANDROID_NDK_VERSION}" \
    "${ANDROID_NDK_HOME:-}" \
    "${NDK:-}" \
    "${ANDROID_HOME:-}/ndk-bundle"; do
    if [ -n "$candidate" ] && [ -f "$candidate/source.properties" ]; then
      ndk="$candidate"
      break
    fi
  done

  if [ -z "$ndk" ]; then
    die "Android NDK ${ANDROID_NDK_VERSION} not found. Set ANDROID_HOME or ANDROID_NDK_HOME."
  fi

  export ANDROID_NDK_HOME="$ndk"
  export NDK="$ndk"
}

setup_go_env() {
  require_cmd go
  export GOPATH="${GOPATH:-$(go env GOPATH)}"
  export PATH="$GOPATH/bin:$PATH"
}
