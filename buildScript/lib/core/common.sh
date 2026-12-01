#!/usr/bin/env bash
# Shared path resolution, logging, and toolchain helpers for core builder scripts.

if [ -n "${_MEOWBOX_CORE_COMMON_LOADED:-}" ]; then
  return 0
fi
_MEOWBOX_CORE_COMMON_LOADED=1

CORE_SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$CORE_SCRIPT_DIR/../../.." && pwd)"
LIBCORE_DIR="$REPO_ROOT/libcore"
CORE_PATCHES_DIR="$CORE_SCRIPT_DIR/patches"
CORE_PY_SCRIPTS_DIR="$CORE_SCRIPT_DIR/scripts"
DEPS_ROOT="${DEPS_ROOT:-$(dirname "$REPO_ROOT")}"
CORE_OUT_DIR="${CORE_OUT_DIR:-$REPO_ROOT/app/libs}"

export SRC_ROOT="$REPO_ROOT"
export CORE_SCRIPT_DIR REPO_ROOT LIBCORE_DIR CORE_PATCHES_DIR CORE_PY_SCRIPTS_DIR DEPS_ROOT CORE_OUT_DIR

# Load single-source-of-truth config
# shellcheck source=get_source_env.sh
source "$CORE_SCRIPT_DIR/get_source_env.sh"

# Structured logging (colors enabled on TTY unless NO_COLOR is set)
if [ -t 1 ] && [ -z "${NO_COLOR:-}" ]; then
  _C_RESET=$'\033[0m'
  _C_BOLD=$'\033[1m'
  _C_CYAN=$'\033[36m'
  _C_GREEN=$'\033[32m'
  _C_YELLOW=$'\033[33m'
  _C_RED=$'\033[31m'
else
  _C_RESET=""
  _C_BOLD=""
  _C_CYAN=""
  _C_GREEN=""
  _C_YELLOW=""
  _C_RED=""
fi

log_step() { printf '%s==> %s%s\n' "${_C_BOLD}${_C_CYAN}" "$*" "${_C_RESET}"; }
log_info() { printf '%s  -> %s%s\n' "${_C_GREEN}" "$*" "${_C_RESET}"; }
log_warn() { printf '%s[warn] %s%s\n' "${_C_YELLOW}" "$*" "${_C_RESET}" >&2; }
log_err()  { printf '%s[error] %s%s\n' "${_C_RED}" "$*" "${_C_RESET}" >&2; }
die()      { log_err "$*"; exit 1; }

require_cmd() {
  local cmd="$1"
  local hint="${2:-}"
  if ! command -v "$cmd" >/dev/null 2>&1; then
    if [ -n "$hint" ]; then
      die "Missing required command '$cmd'. $hint"
    else
      die "Missing required command '$cmd'."
    fi
  fi
}

setup_go_env() {
  require_cmd go "Install Go ${GO_VERSION} and ensure it is on PATH."
  export GOPATH="${GOPATH:-$(go env GOPATH)}"
  export PATH="$GOPATH/bin:$PATH"
  mkdir -p "$GOPATH/bin"
}

setup_ndk_env() {
  # shellcheck source=../../init/env_ndk.sh
  source "$REPO_ROOT/buildScript/init/env_ndk.sh"
}

normalize_target() {
  local raw="${1:-android}"
  case "$raw" in
    all|android)             echo "android" ;;
    arm64|arm64-v8a)         echo "android/arm64" ;;
    arm|armeabi-v7a)         echo "android/arm" ;;
    386|x86)                 echo "android/386" ;;
    amd64|x86_64)            echo "android/amd64" ;;
    android/*)               echo "$raw" ;;
    *)
      die "Unsupported target '$raw'. Use: all, arm64, arm, 386, amd64, or android/<abi>."
      ;;
  esac
}
