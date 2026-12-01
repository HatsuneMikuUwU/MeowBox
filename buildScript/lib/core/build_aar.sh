#!/usr/bin/env bash
# =============================================================================
# Build libcore.aar and install it into app/libs/
# =============================================================================
# This script calls libcore/bind.sh which runs "gomobile bind".
# =============================================================================
set -euo pipefail

SCRIPT_DIRECTORY="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPOSITORY_ROOT="$(cd "${SCRIPT_DIRECTORY}/../../.." && pwd)"

# shellcheck source=/dev/null
source "${REPOSITORY_ROOT}/buildScript/init/env.sh"
# shellcheck source=/dev/null
source "${REPOSITORY_ROOT}/buildScript/lib/core/config.sh"
# shellcheck source=/dev/null
source "${REPOSITORY_ROOT}/buildScript/init/env_ndk.sh"

export CGO_ENABLED=1
export GO386=softfloat

cd "${REPOSITORY_ROOT}/libcore"

echo ">> Building libcore.aar (tags=${CORE_BUILD_TAGS})"
# "rel=1" is a legacy flag still read by some internal scripts
rel=1 ./bind.sh || exit 1

OUTPUT_AAR="${REPOSITORY_ROOT}/app/libs/libcore.aar"
if [ ! -f "${OUTPUT_AAR}" ]; then
  echo "Error: ${OUTPUT_AAR} was not produced" >&2
  exit 1
fi

echo ">> libcore.aar is ready: $(realpath "${OUTPUT_AAR}")"
