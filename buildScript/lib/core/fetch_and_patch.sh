#!/usr/bin/env bash
# =============================================================================
# Fetch upstream sing-box (and related repos) then apply MeowBox patches
# =============================================================================
# This script:
#   1. Clones / updates the sing-box repository at the configured tag
#   2. Applies android-preview.patch and core-compat.patch
#   3. Applies small source fixes via Python (box.go, dialer, qtls call sites)
#   4. Also prepares sing-juicity and sing-trusttunnel with qtls compatibility
#
# Configuration comes from buildScript/lib/core/config.sh
# =============================================================================
set -euo pipefail

# shellcheck source=/dev/null
source "buildScript/init/env.sh"
ENV_NB4A=1
# shellcheck source=/dev/null
source "buildScript/lib/core/config.sh"

# Work one directory above the repository root (legacy layout expected by patches)
pushd ..

# -----------------------------------------------------------------------------
# 1. sing-box
# -----------------------------------------------------------------------------
if [ ! -d "sing-box" ]; then
  git clone --no-checkout "${SING_BOX_REPOSITORY}" sing-box
fi

pushd sing-box
git fetch --depth 1 "${SING_BOX_REPOSITORY}" "refs/tags/v${CORE_VERSION#v}"
git checkout --force --detach FETCH_HEAD

# Apply the main Android / preview patch (some files are excluded and fixed below)
git apply -C1 --ignore-whitespace \
  --exclude=box.go \
  --exclude=common/dialer/default.go \
  "${SRC_ROOT}/buildScript/lib/core/patches/android-preview.patch"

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


patch_qtls_repo() {
  local repo_url="$1"
  local dir_name="$2"
  local tag_name="$3"
  if [ ! -d "$dir_name" ]; then
    git clone --no-checkout "$repo_url" "$dir_name"
  fi
  pushd "$dir_name"
  git fetch --depth 1 "$repo_url" "refs/tags/${tag_name}"
  git checkout --force --detach FETCH_HEAD
  python3 - <<'PY'
from pathlib import Path

targets = {
    "qtls.Dial": (4, "nil"),
    "qtls.DialEarly": (4, "nil"),
    "qtls.Listen": (3, "qtls.ListenOptions{}"),
    "qtls.ListenEarly": (3, "qtls.ListenOptions{}"),
}

def patch_qtls_calls(text: str) -> str:
    i = 0
    n = len(text)
    out = []
    while i < n:
        if text.startswith("//", i):
            end = text.find("\n", i)
            if end == -1:
                out.append(text[i:])
                break
            out.append(text[i:end + 1])
            i = end + 1
            continue
        if text.startswith("/*", i):
            end = text.find("*/", i + 2)
            if end == -1:
                out.append(text[i:])
                break
            out.append(text[i:end + 2])
            i = end + 2
            continue
        if text[i] in ('"', '`'):
            quote = text[i]
            j = i + 1
            while j < n:
                if quote == '"' and text[j] == '\\':
                    j += 2
                    continue
                if text[j] == quote:
                    j += 1
                    break
                j += 1
            out.append(text[i:j])
            i = j
            continue

        matched = None
        for name in sorted(targets.keys(), key=len, reverse=True):
            if text.startswith(name + "(", i):
                if i > 0 and (text[i - 1].isalnum() or text[i - 1] == '_'):
                    continue
                matched = name
                break
        if not matched:
            out.append(text[i])
            i += 1
            continue

        expected_args, extra_arg = targets[matched]
        open_paren = i + len(matched)
        j = open_paren + 1
        depth_p = 1
        depth_b = 0
        depth_s = 0
        arg_count = 0
        has_token = False
        last_non_ws = open_paren
        while j < n and depth_p > 0:
            ch = text[j]
            if text.startswith("//", j):
                end = text.find("\n", j)
                j = n if end == -1 else end + 1
                continue
            if text.startswith("/*", j):
                end = text.find("*/", j + 2)
                j = n if end == -1 else end + 2
                continue
            if ch in ('"', '`'):
                quote = ch
                j += 1
                while j < n:
                    if quote == '"' and text[j] == '\\':
                        j += 2
                        continue
                    if text[j] == quote:
                        j += 1
                        break
                    j += 1
                has_token = True
                last_non_ws = j - 1
                continue
            if ch == '(':
                depth_p += 1
                has_token = True
                last_non_ws = j
            elif ch == ')':
                depth_p -= 1
                if depth_p == 0:
                    if has_token:
                        arg_count += 1
                    break
                last_non_ws = j
            elif ch == '{':
                depth_b += 1
                has_token = True
                last_non_ws = j
            elif ch == '}':
                depth_b -= 1
                last_non_ws = j
            elif ch == '[':
                depth_s += 1
                has_token = True
                last_non_ws = j
            elif ch == ']':
                depth_s -= 1
                last_non_ws = j
            elif ch == ',' and depth_p == 1 and depth_b == 0 and depth_s == 0:
                arg_count += 1
                has_token = False
                last_non_ws = j
            elif not ch.isspace():
                has_token = True
                last_non_ws = j
            j += 1

        if depth_p == 0 and arg_count == expected_args:
            trailing_comma = text[last_non_ws] == ','
            if trailing_comma:
                insert_pos = last_non_ws + 1
                patched = text[i:insert_pos] + " " + extra_arg + "," + text[insert_pos:j + 1]
            else:
                patched = text[i:j] + ", " + extra_arg + ")"
            out.append(patched)
            i = j + 1
        else:
            out.append(text[i:j + 1])
            i = j + 1
    return "".join(out)

for go_file in Path('.').rglob('*.go'):
    orig = go_file.read_text(encoding='utf-8')
    updated = patch_qtls_calls(orig)
    if updated != orig:
        go_file.write_text(updated, encoding='utf-8')
        print(f"Patched qtls calls in {go_file}")
PY
  popd
}

patch_qtls_repo "https://github.com/exclavenetwork/sing-juicity.git" "sing-juicity" "v0.3.1"
patch_qtls_repo "https://github.com/xchacha20-poly1305/sing-trusttunnel.git" "sing-trusttunnel" "v0.4.0-beta.1"

####


popd
