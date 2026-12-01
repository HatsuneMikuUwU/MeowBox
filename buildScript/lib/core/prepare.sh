#!/usr/bin/env bash
# =============================================================================
# Prepare libcore sources
# =============================================================================
# 1. Fetch the correct sing-box tag and apply MeowBox patches
# 2. Run libcore/setup.sh (install gomobile tooling + tidy modules)
# =============================================================================
set -euo pipefail

SCRIPT_DIRECTORY="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPOSITORY_ROOT="$(cd "${SCRIPT_DIRECTORY}/../../.." && pwd)"

# Load common environment and central config
# shellcheck source=/dev/null
source "${REPOSITORY_ROOT}/buildScript/init/env.sh"
# shellcheck source=/dev/null
source "${REPOSITORY_ROOT}/buildScript/lib/core/config.sh"

echo ">> Fetching and patching sources (CORE_VERSION=${CORE_VERSION})"
bash "${REPOSITORY_ROOT}/buildScript/lib/core/fetch_and_patch.sh"

if [ ! -f "${REPOSITORY_ROOT}/libcore/go.mod" ]; then
  echo "Error: libcore/go.mod was not found after fetch_and_patch" >&2
  exit 1
fi

cd "${REPOSITORY_ROOT}/libcore"
echo ">> Running libcore/setup.sh (install gomobile + go mod tidy)"
./setup.sh || exit 1

echo ">> libcore sources are ready"
