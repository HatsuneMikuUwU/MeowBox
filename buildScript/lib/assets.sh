#!/usr/bin/env bash

set -euo pipefail

DIR="app/src/main/assets/sing-box"
rm -rf "$DIR"
mkdir -p "$DIR"

get_latest_release() {
  curl --silent "https://api.github.com/repos/$1/releases/latest" |
    grep '"tag_name":' |
    sed -E 's/.*"([^"]+)".*/\1/'
}

pack_srs_branch() {
  local repo="$1"
  local branch="$2"
  local name="$3"
  local version="$4"

  local workdir
  workdir="$(mktemp -d)"
  trap 'rm -rf "$workdir"' RETURN

  echo "${name^^}_VERSION=${version}"
  printf '%s' "$version" > "$DIR/${name}.version.txt"

  curl -fLSs "https://codeload.github.com/${repo}/tar.gz/refs/heads/${branch}" -o "$workdir/src.tar.gz"
  mkdir -p "$workdir/extracted" "$workdir/flat"
  tar -xzf "$workdir/src.tar.gz" -C "$workdir/extracted"
  find "$workdir/extracted" -type f -name '*.srs' -exec cp -f {} "$workdir/flat/" \;

  local count
  count="$(find "$workdir/flat" -maxdepth 1 -type f -name '*.srs' | wc -l | tr -d ' ')"
  if [ "$count" -eq 0 ]; then
    echo "Error: no .srs files found in ${repo}@${branch}" >&2
    exit 1
  fi
  echo "Packed ${count} .srs files into ${DIR}/${name}.tgz"

  tar -czf "$DIR/${name}.tgz" -C "$workdir/flat" .
}

VERSION_GEOIP="$(get_latest_release "SagerNet/sing-geoip")"
pack_srs_branch "SagerNet/sing-geoip" "rule-set" "geoip" "$VERSION_GEOIP"

VERSION_GEOSITE="$(get_latest_release "SagerNet/sing-geosite")"
pack_srs_branch "SagerNet/sing-geosite" "rule-set" "geosite" "$VERSION_GEOSITE"

sha256sum "$DIR"/*.tgz
