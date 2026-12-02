#!/usr/bin/env bash
set -euo pipefail

source "buildScript/init/env.sh"
source "buildScript/lib/core/get_source_env.sh"

pushd ..

if [ ! -d "sing-box" ]; then
  git clone --no-checkout "$SING_BOX_REPO" sing-box
fi
pushd sing-box
git fetch --depth 1 "$SING_BOX_REPO" "refs/tags/v${CORE_VERSION#v}"
git checkout --force --detach FETCH_HEAD
git apply -C1 --ignore-whitespace --exclude=box.go --exclude=common/dialer/default.go "$SRC_ROOT/buildScript/lib/core/patches/android-preview.patch"
python3 "$SRC_ROOT/buildScript/lib/core/scripts/patch_sing_box.py" .
git apply -C1 --ignore-whitespace "$SRC_ROOT/buildScript/lib/core/patches/core-compat.patch"
popd

if [ ! -d "sing-juicity" ]; then
  git clone --no-checkout "$SING_JUICITY_REPO" sing-juicity
fi
pushd sing-juicity
git fetch --depth 1 "$SING_JUICITY_REPO" "refs/tags/${SING_JUICITY_VERSION}"
git checkout --force --detach FETCH_HEAD
python3 "$SRC_ROOT/buildScript/lib/core/scripts/patch_qtls.py" .
popd

if [ ! -d "sing-trusttunnel" ]; then
  git clone --no-checkout "$SING_TRUSTTUNNEL_REPO" sing-trusttunnel
fi
pushd sing-trusttunnel
git fetch --depth 1 "$SING_TRUSTTUNNEL_REPO" "refs/tags/${SING_TRUSTTUNNEL_VERSION}"
git checkout --force --detach FETCH_HEAD
python3 "$SRC_ROOT/buildScript/lib/core/scripts/patch_qtls.py" .
popd

popd
