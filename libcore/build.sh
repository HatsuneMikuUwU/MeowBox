#!/usr/bin/env bash
set -euo pipefail

source ../buildScript/init/env_ndk.sh
source ../buildScript/lib/core/get_source_env.sh

export GOPATH="${GOPATH:-$(go env GOPATH)}"
export PATH="$GOPATH/bin:$PATH"
export CGO_ENABLED=1
export GO386=softfloat
export CGO_LDFLAGS="${CGO_LDFLAGS:-} -Wl,-z,max-page-size=16384"

# Ensure gomobile sees a major android-<N> platform even on SDKs with minor folders (e.g. android-37.2)
SHADOW_SDK=""
trap '[ -n "$SHADOW_SDK" ] && rm -rf "$SHADOW_SDK"' EXIT
if [ -n "${ANDROID_HOME:-}" ] && [ -d "${ANDROID_HOME}/platforms" ]; then
  best_dir=""
  for d in "$ANDROID_HOME"/platforms/android-*; do
    [ -f "$d/android.jar" ] || continue
    v="${d##*/android-}"
    [[ "$v" =~ ^[0-9]+(\.[0-9]+)?$ ]] && [ "${v%%.*}" -ge "${ANDROID_MIN_API:-24}" ] && best_dir="$d"
  done
  if [ -n "$best_dir" ] && [[ "${best_dir##*/android-}" == *.* ]]; then
    SHADOW_SDK="$(mktemp -d)"
    for e in "$ANDROID_HOME"/*; do [ "${e##*/}" = "platforms" ] || ln -s "$e" "$SHADOW_SDK/${e##*/}"; done
    mkdir "$SHADOW_SDK/platforms"
    ln -s "$best_dir" "$SHADOW_SDK/platforms/android-${best_dir##*/android-}"
    mv "$SHADOW_SDK/platforms/android-${best_dir##*/android-}" "$SHADOW_SDK/platforms/android-$(basename "$best_dir" | sed -E 's/^android-([0-9]+).*/\1/')"
    export ANDROID_HOME="$SHADOW_SDK"
  fi
fi

gomobile bind -v \
  -target="${CORE_TARGET:-android}" \
  -androidapi="${ANDROID_MIN_API:-24}" \
  -o libcore.aar \
  -trimpath \
  -buildvcs=false \
  -ldflags="-s -w -buildid= -checklinkname=0 -X github.com/sagernet/sing-box/constant.Version=${CORE_VERSION#v}" \
  -tags="$CORE_TAGS" \
  .

proj=../app/libs
mkdir -p "$proj"
cp -f libcore.aar "$proj"
echo ">> install $(realpath "$proj")/libcore.aar"
