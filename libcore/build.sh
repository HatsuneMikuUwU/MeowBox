#!/bin/bash
set -euo pipefail

source ../buildScript/lib/core/get_source_env.sh
source ../buildScript/init/env_ndk.sh

export GOPATH="${GOPATH:-$(go env GOPATH)}"
export PATH="$GOPATH/bin:$PATH"
export CGO_ENABLED=1
export GO386=softfloat
export CGO_LDFLAGS="${CGO_LDFLAGS:-} -Wl,-z,max-page-size=16384"

gomobile bind -v -target=android -androidapi="${ANDROID_MIN_API:-24}" -o libcore.aar -trimpath -buildvcs=false \
  -ldflags="-s -w -buildid= -checklinkname=0 -X github.com/sagernet/sing-box/constant.Version=$CORE_VERSION-renekobox-$CORE_REVISION" \
  -tags="$CORE_TAGS" . || exit 1

proj=../app/libs
mkdir -p "$proj"
cp -f libcore.aar "$proj"
echo ">> install $(realpath "$proj")/libcore.aar"
