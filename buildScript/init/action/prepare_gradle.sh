#!/usr/bin/env bash
# =============================================================================
# Pre-Gradle preparation used by CI and local builds
# =============================================================================
# Currently only downloads the geoip / geosite databases.
# =============================================================================
set -euo pipefail

bash buildScript/lib/download_geo_assets.sh
