#!/bin/bash
set -euo pipefail

source ../buildScript/init/env_ndk.sh
source ../buildScript/lib/core/get_source_env.sh

export GOPATH="${GOPATH:-$(go env GOPATH)}"
export PATH="$GOPATH/bin:$PATH"

gomobile bind -v -target=android -androidapi=21 -o libcore.aar -trimpath -buildvcs=false   -ldflags="-s -w -X github.com/sagernet/sing-box/constant.Version=$CORE_VERSION-renekobox-$CORE_REVISION"   -tags="$CORE_TAGS" . || exit 1

proj=../app/libs
mkdir -p "$proj"
cp -f libcore.aar "$proj"
echo ">> install $(realpath "$proj")/libcore.aar"
