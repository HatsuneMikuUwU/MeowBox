#!/usr/bin/env bash
# =============================================================================
# Prepare the libcore Go module
# =============================================================================
# - Install the correct version of gomobile / gobind
# - Run "go mod tidy"
# =============================================================================
set -euo pipefail

SCRIPT_DIRECTORY="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPOSITORY_ROOT="$(cd "${SCRIPT_DIRECTORY}/.." && pwd)"

# shellcheck source=/dev/null
source "${REPOSITORY_ROOT}/buildScript/lib/core/config.sh"

export GOPATH="${GOPATH:-$(go env GOPATH)}"
export PATH="${GOPATH}/bin:${PATH}"
mkdir -p "${GOPATH}/bin"

echo ">> Installing gomobile @ ${GOMOBILE_VERSION}"
go install "github.com/sagernet/gomobile/cmd/gomobile@${GOMOBILE_VERSION}"
go install "github.com/sagernet/gomobile/cmd/gobind@${GOMOBILE_VERSION}"

# Remove any accidental gvisor require that can conflict with build tags
go mod edit -droprequire github.com/sagernet/gvisor 2>/dev/null || true

echo ">> Running go mod tidy"
go mod tidy

go get "github.com/sagernet/gomobile/bind@${GOMOBILE_VERSION}"

echo ">> libcore module is ready"
