#!/usr/bin/env bash
set -euo pipefail

source ../buildScript/init/env_ndk.sh
source ../buildScript/lib/core/get_source_env.sh

export GOPATH="${GOPATH:-$(go env GOPATH)}"
export PATH="$GOPATH/bin:$PATH"
export CGO_ENABLED=1
export GO386=softfloat
export CGO_LDFLAGS="${CGO_LDFLAGS:-} -Wl,-z,max-page-size=16384"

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
