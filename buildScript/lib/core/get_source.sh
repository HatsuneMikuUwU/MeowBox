#!/bin/bash
set -e

source "buildScript/init/env.sh"
ENV_NB4A=1
source "buildScript/lib/core/get_source_env.sh"
pushd ..

####

if [ ! -d "sing-box" ]; then
  git clone --no-checkout "$SING_BOX_REPO" sing-box
fi
pushd sing-box
git fetch --depth 1 "$SING_BOX_REPO" "refs/tags/v${CORE_VERSION#v}"
git checkout --force --detach FETCH_HEAD
git apply -C1 --ignore-whitespace --exclude=box.go --exclude=common/dialer/default.go "$SRC_ROOT/buildScript/lib/core/patches/android-preview.patch"
python3 - <<'PY'
from pathlib import Path

p = Path('box.go')
s = p.read_text()
old = 'experimentalOptions.CacheFile.Enabled || options.PlatformLogWriter != nil'
if old in s:
    p.write_text(s.replace(old, 'experimentalOptions.CacheFile.Enabled'))

dp = Path('common/dialer/default.go')
ds = dp.read_text()
if 'var DoNotSelectInterface' not in ds:
    assert '\nvar (\n' in ds, 'Expected var ( block in common/dialer/default.go'
    ds = ds.replace('\nvar (\n', '\nvar DoNotSelectInterface = false\n\nvar (\n', 1)
if 'if d.networkStrategy == nil || !d.canUseNetworkStrategy.Load() {' in ds:
    ds = ds.replace('if d.networkStrategy == nil || !d.canUseNetworkStrategy.Load() {', 'if DoNotSelectInterface || d.networkStrategy == nil || !d.canUseNetworkStrategy.Load() {')
elif 'if d.networkStrategy == nil {' in ds:
    ds = ds.replace('if d.networkStrategy == nil {', 'if DoNotSelectInterface || d.networkStrategy == nil {')
dp.write_text(ds)
PY
git apply -C1 --ignore-whitespace --exclude=route/rule/rule_action.go "$SRC_ROOT/buildScript/lib/core/patches/core-compat.patch"
popd

####


popd
