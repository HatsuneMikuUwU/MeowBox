#!/usr/bin/env bash
set -euo pipefail

source "buildScript/init/env.sh"
source "buildScript/lib/core/get_source_env.sh"

fetch_tag() {
  local dir="$1" repo="$2" tag="$3"
  [ -d "$dir" ] || git clone --no-checkout "$repo" "$dir"
  git -C "$dir" fetch --depth 1 "$repo" "refs/tags/${tag}"
  git -C "$dir" checkout --force --detach FETCH_HEAD
  git -C "$dir" clean -fdx
}

pushd ..

fetch_tag sing-box "$SING_BOX_REPO" "v${CORE_VERSION#v}"
git -C sing-box apply -C1 --ignore-whitespace --exclude=box.go --exclude=common/dialer/default.go \
  "$SRC_ROOT/buildScript/lib/core/patches/android-preview.patch"
python3 "$SRC_ROOT/buildScript/lib/core/scripts/patch_sing_box.py" sing-box
git -C sing-box apply -C1 --ignore-whitespace "$SRC_ROOT/buildScript/lib/core/patches/core-compat.patch"

fetch_tag sing-juicity "$SING_JUICITY_REPO" "$SING_JUICITY_VERSION"
python3 "$SRC_ROOT/buildScript/lib/core/scripts/patch_qtls.py" sing-juicity

fetch_tag sing-trusttunnel "$SING_TRUSTTUNNEL_REPO" "$SING_TRUSTTUNNEL_VERSION"
python3 "$SRC_ROOT/buildScript/lib/core/scripts/patch_qtls.py" sing-trusttunnel

popd
