#!/usr/bin/env bash
set -euo pipefail

source ../buildScript/lib/core/get_source_env.sh
export GOPATH="${GOPATH:-$(go env GOPATH)}"
export PATH="$GOPATH/bin:$PATH"

if ! command -v gomobile >/dev/null 2>&1 || ! command -v gobind >/dev/null 2>&1; then
  go install "github.com/sagernet/gomobile/cmd/gomobile@${GOMOBILE_VERSION}"
  go install "github.com/sagernet/gomobile/cmd/gobind@${GOMOBILE_VERSION}"
fi

go mod tidy
