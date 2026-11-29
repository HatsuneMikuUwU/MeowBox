#!/bin/bash
set -euo pipefail
source ../buildScript/lib/core/get_source_env.sh
export GOPATH="${GOPATH:-$(go env GOPATH)}"
export PATH="$GOPATH/bin:$PATH"
mkdir -p "$GOPATH/bin"

go install "github.com/sagernet/gomobile/cmd/gomobile@${GOMOBILE_VERSION}"
go install "github.com/sagernet/gomobile/cmd/gobind@${GOMOBILE_VERSION}"

go mod edit -droprequire github.com/sagernet/gvisor || true
go mod tidy
go get "github.com/sagernet/gomobile/bind@${GOMOBILE_VERSION}"
