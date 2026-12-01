#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=common.sh
source "$SCRIPT_DIR/common.sh"

SKIP_FETCH="${CORE_SKIP_FETCH:-0}"
for arg in "$@"; do
  case "$arg" in
    --skip-fetch|--local) SKIP_FETCH=1 ;;
    -h|--help)
      echo "Usage: $(basename "$0") [--skip-fetch]"
      exit 0
      ;;
    *) die "Unknown option: $arg" ;;
  esac
done

require_cmd git
require_cmd python3

checkout_tag() {
  local repo_url="$1"
  local dir_name="$2"
  local tag_name="$3"
  local repo_dir="$DEPS_ROOT/$dir_name"

  if [ "$SKIP_FETCH" = "1" ] && [ -d "$repo_dir/.git" ]; then
    log_info "Keeping local checkout: $repo_dir (--skip-fetch)"
    return 0
  fi

  log_step "Fetching $dir_name ($tag_name)"
  if [ ! -d "$repo_dir" ]; then
    git clone --no-checkout "$repo_url" "$repo_dir"
  fi
  git -C "$repo_dir" fetch --depth 1 "$repo_url" "refs/tags/${tag_name}"
  git -C "$repo_dir" checkout --force --detach FETCH_HEAD
}

fetch_and_patch_sing_box() {
  local tag="v${CORE_VERSION#v}"
  local repo_dir="$DEPS_ROOT/sing-box"

  checkout_tag "$SING_BOX_REPO" "sing-box" "$tag"
  if [ "$SKIP_FETCH" = "1" ]; then
    return 0
  fi

  log_step "Applying MeowBox patches to sing-box"
  git -C "$repo_dir" apply -C1 --ignore-whitespace \
    --exclude=box.go --exclude=common/dialer/default.go \
    "$CORE_PATCHES_DIR/android-preview.patch"

  python3 "$CORE_PY_SCRIPTS_DIR/patch_sing_box.py" "$repo_dir"

  git -C "$repo_dir" apply -C1 --ignore-whitespace \
    --exclude=route/rule/rule_action.go \
    "$CORE_PATCHES_DIR/core-compat.patch"
}

fetch_and_patch_qtls_repo() {
  local repo_url="$1"
  local dir_name="$2"
  local tag_name="$3"
  local repo_dir="$DEPS_ROOT/$dir_name"

  checkout_tag "$repo_url" "$dir_name" "$tag_name"
  if [ "$SKIP_FETCH" = "1" ]; then
    return 0
  fi

  python3 "$CORE_PY_SCRIPTS_DIR/patch_qtls.py" "$repo_dir"
}

mkdir -p "$DEPS_ROOT"
fetch_and_patch_sing_box
fetch_and_patch_qtls_repo "$SING_JUICITY_REPO" "sing-juicity" "$SING_JUICITY_VERSION"
fetch_and_patch_qtls_repo "$SING_TRUSTTUNNEL_REPO" "sing-trusttunnel" "$SING_TRUSTTUNNEL_VERSION"
