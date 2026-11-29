#!/bin/bash
set -euo pipefail

source ./env_java.sh || true
source ../buildScript/init/env_ndk.sh
source ../buildScript/lib/core/get_source_env.sh

BUILD=".build"

rm -rf "$BUILD/android"   "$BUILD/java"   "$BUILD/javac-output"   "$BUILD/src"

export GOPATH="${GOPATH:-$(go env GOPATH)}"
export PATH="$GOPATH/bin:$PATH"

gomobile bind -v -androidapi 21 -cache "$(realpath "$BUILD")" -trimpath -buildvcs=false   -ldflags="-s -w -X github.com/sagernet/sing-box/constant.Version=$CORE_VERSION-renekobox-$CORE_REVISION"   -tags="$CORE_TAGS" . || exit 1

proj=../app/libs
mkdir -p "$proj"
cp -f libcore.aar "$proj"
echo ">> install $(realpath "$proj")/libcore.aar"
