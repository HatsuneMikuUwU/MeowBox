#!/usr/bin/env bash
# Download and compress sing-box geoip.db and geosite.db into app/src/main/assets/sing-box.
#
# Usage:
#   buildScript/assets.sh [--force]
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=buildScript/common.sh
source "$SCRIPT_DIR/common.sh"

FORCE=0
for arg in "$@"; do
  case "$arg" in
    --force|-f) FORCE=1 ;;
    *) die "Unknown argument: $arg" ;;
  esac
done

require_cmd curl
require_cmd xz

ASSET_DIR="$REPO_ROOT/app/src/main/assets/sing-box"

if [ "$FORCE" -eq 0 ] && [ -f "$ASSET_DIR/geoip.db.xz" ] && [ -f "$ASSET_DIR/geosite.db.xz" ]; then
  log_info "Geo assets already present in $ASSET_DIR (pass --force to re-download)."
  exit 0
fi

curl_github() {
  local -a headers=(-H "Accept: application/vnd.github+json")
  if [ -n "${GITHUB_TOKEN:-}" ]; then
    headers+=(-H "Authorization: Bearer ${GITHUB_TOKEN}")
  fi
  curl --fail --location --silent --show-error "${headers[@]}" "$@"
}

get_latest_release() {
  local repo="$1"
  local tag
  tag="$(curl_github "https://api.github.com/repos/${repo}/releases/latest" \
    | sed -nE 's/.*"tag_name"[[:space:]]*:[[:space:]]*"([^"]+)".*/\1/p' \
    | head -n 1)"
  [ -n "$tag" ] || die "Failed to resolve latest release tag for ${repo}."
  printf '%s' "$tag"
}

download_asset() {
  local repo="$1"
  local name="$2"
  local version
  version="$(get_latest_release "$repo")"
  log_info "${name} version: ${version}"
  printf '%s' "$version" > "${name}.version.txt"
  curl --fail --location --silent --show-error --output "${name}.db" \
    "https://github.com/${repo}/releases/download/${version}/${name}.db"
  xz -9 -f "${name}.db"
}

rm -rf "$ASSET_DIR"
mkdir -p "$ASSET_DIR"
pushd "$ASSET_DIR" >/dev/null
download_asset "SagerNet/sing-geoip" "geoip"
download_asset "SagerNet/sing-geosite" "geosite"
popd >/dev/null

log_ok "Assets installed in $ASSET_DIR"
