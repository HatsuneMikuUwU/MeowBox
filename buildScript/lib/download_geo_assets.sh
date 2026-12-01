#!/usr/bin/env bash
# =============================================================================
# Download the latest sing-geoip and sing-geosite databases
# =============================================================================
# Files are placed under app/src/main/assets/sing-box/ and compressed with xz.
# =============================================================================
set -euo pipefail

ASSETS_DIRECTORY="app/src/main/assets/sing-box"
rm -rf "${ASSETS_DIRECTORY}"
mkdir -p "${ASSETS_DIRECTORY}"
cd "${ASSETS_DIRECTORY}"

get_latest_release_tag() {
  local repository_name="$1"
  curl --silent --fail "https://api.github.com/repos/${repository_name}/releases/latest" \
    | grep '"tag_name":' \
    | sed -E 's/.*"([^"]+)".*/\1/'
}

echo ">> Fetching sing-geoip..."
GEOIP_VERSION=$(get_latest_release_tag "SagerNet/sing-geoip")
echo "   GEOIP_VERSION=${GEOIP_VERSION}"
echo -n "${GEOIP_VERSION}" > geoip.version.txt
curl -fLSsO "https://github.com/SagerNet/sing-geoip/releases/download/${GEOIP_VERSION}/geoip.db"
xz -9 geoip.db

echo ">> Fetching sing-geosite..."
GEOSITE_VERSION=$(get_latest_release_tag "SagerNet/sing-geosite")
echo "   GEOSITE_VERSION=${GEOSITE_VERSION}"
echo -n "${GEOSITE_VERSION}" > geosite.version.txt
curl -fLSsO "https://github.com/SagerNet/sing-geosite/releases/download/${GEOSITE_VERSION}/geosite.db"
xz -9 geosite.db

echo ">> Geo assets are ready in ${ASSETS_DIRECTORY}"
ls -lh
