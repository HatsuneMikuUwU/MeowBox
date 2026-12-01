#!/usr/bin/env bash
# Fetch and patch upstream sing-box and qtls-dependent Go plugins into sibling
# directories next to the repository root (matching replace directives in libcore/go.mod).
set -euo pipefail

CORE_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=buildScript/common.sh
source "$CORE_DIR/../common.sh"

require_cmd git
require_cmd python3

PARENT_DIR="$(cd "$REPO_ROOT/.." && pwd)"

sync_repo() {
  local repo_url="$1"
  local dir_name="$2"
  local tag_name="$3"
  local target="$PARENT_DIR/$dir_name"

  if [ ! -d "$target/.git" ]; then
    log_info "Cloning ${dir_name}..."
    git clone --no-checkout "$repo_url" "$target"
  fi
  log_info "Checking out ${dir_name} @ ${tag_name}..."
  git -C "$target" fetch --depth 1 "$repo_url" "refs/tags/${tag_name}"
  git -C "$target" checkout --force --detach FETCH_HEAD
  git -C "$target" clean -fd
}

# 1. sing-box
SING_BOX_TAG="v${CORE_VERSION#v}"
sync_repo "$SING_BOX_REPO" "sing-box" "$SING_BOX_TAG"

log_info "Applying MeowBox patches to sing-box..."
git -C "$PARENT_DIR/sing-box" apply -C1 --ignore-whitespace "$CORE_DIR/patches/android-preview.patch"
python3 "$CORE_DIR/patch_singbox.py" "$PARENT_DIR/sing-box"
git -C "$PARENT_DIR/sing-box" apply -C1 --ignore-whitespace "$CORE_DIR/patches/core-compat.patch"

# 2. qtls-patched plugins
sync_repo "$SING_JUICITY_REPO" "sing-juicity" "$SING_JUICITY_VERSION"
python3 "$CORE_DIR/patch_qtls.py" "$PARENT_DIR/sing-juicity"

sync_repo "$SING_TRUSTTUNNEL_REPO" "sing-trusttunnel" "$SING_TRUSTTUNNEL_VERSION"
python3 "$CORE_DIR/patch_qtls.py" "$PARENT_DIR/sing-trusttunnel"

log_ok "Core sources synced and patched in $PARENT_DIR"
