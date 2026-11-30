#!/bin/bash
set -euo pipefail

source ../buildScript/lib/core/get_source_env.sh
source ../buildScript/init/env_ndk.sh

core_changelog="../../sing-box/docs/changelog.md"
if [ -f "$core_changelog" ]; then
  detected_version="$(sed -n 's/^#### \([0-9][^ ]*\).*/\1/p' "$core_changelog" | head -1)"
  [ -n "$detected_version" ] && CORE_VERSION="$detected_version"
fi

export GOPATH="${GOPATH:-$(go env GOPATH)}"
export PATH="$GOPATH/bin:$PATH"
export CGO_ENABLED=1
export GO386=softfloat
export CGO_LDFLAGS="${CGO_LDFLAGS:-} -Wl,-z,max-page-size=16384"

gomobile bind -v -target=android -androidapi="${ANDROID_MIN_API:-24}" -o libcore.aar -trimpath -buildvcs=false \
  -ldflags="-s -w -buildid= -checklinkname=0 -X github.com/sagernet/sing-box/constant.Version=$CORE_VERSION" \
  -tags="$CORE_TAGS" . || exit 1

proj=../app/libs
mkdir -p "$proj"
cp -f libcore.aar "$proj"
echo ">> install $(realpath "$proj")/libcore.aar"
