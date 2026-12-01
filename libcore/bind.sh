#!/usr/bin/env bash
# =============================================================================
# Produce libcore.aar with gomobile and copy it into app/libs/
# =============================================================================
set -euo pipefail

SCRIPT_DIRECTORY="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPOSITORY_ROOT="$(cd "${SCRIPT_DIRECTORY}/.." && pwd)"

# shellcheck source=/dev/null
source "${REPOSITORY_ROOT}/buildScript/lib/core/config.sh"
# shellcheck source=/dev/null
source "${REPOSITORY_ROOT}/buildScript/init/env_ndk.sh"

export GOPATH="${GOPATH:-$(go env GOPATH)}"
export PATH="${GOPATH}/bin:${PATH}"
export CGO_ENABLED=1
export GO386=softfloat
# Increase max page size for modern Android devices
export CGO_LDFLAGS="${CGO_LDFLAGS:-} -Wl,-z,max-page-size=16384"

OUTPUT_AAR_NAME="libcore.aar"
TARGET_DIRECTORY="${REPOSITORY_ROOT}/app/libs"

echo ">> Running gomobile bind (API level=${ANDROID_MIN_API_LEVEL}, tags=${CORE_BUILD_TAGS})"
gomobile bind -v \
  -target=android \
  -androidapi="${ANDROID_MIN_API_LEVEL}" \
  -o "${OUTPUT_AAR_NAME}" \
  -trimpath \
  -buildvcs=false \
  -ldflags="-s -w -buildid= -checklinkname=0 -X github.com/sagernet/sing-box/constant.Version=${CORE_VERSION#v}" \
  -tags="${CORE_BUILD_TAGS}" \
  . || exit 1

mkdir -p "${TARGET_DIRECTORY}"
cp -f "${OUTPUT_AAR_NAME}" "${TARGET_DIRECTORY}/"
echo ">> Installed $(realpath "${TARGET_DIRECTORY}/${OUTPUT_AAR_NAME}")"
