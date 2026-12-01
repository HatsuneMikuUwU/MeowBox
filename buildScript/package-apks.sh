#!/usr/bin/env bash
# Collect and rename built APKs from app/build/outputs/apk into upload_apks/.
#
# Usage:
#   buildScript/package-apks.sh <version> [suffix] [out_dir]
# Example:
#   buildScript/package-apks.sh v1.5.5
#   buildScript/package-apks.sh v1.5.5 -debug upload_apks
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=buildScript/common.sh
source "$SCRIPT_DIR/common.sh"

VERSION="${1:-}"
SUFFIX="${2:-}"
OUT_DIR="${3:-$REPO_ROOT/upload_apks}"

if [ -z "$VERSION" ]; then
  raw_ver="$(grep -E '^VERSION_NAME=' "$REPO_ROOT/nb4a.properties" | cut -d'=' -f2- | tr -d '\r')"
  VERSION="v${raw_ver#v}"
fi

rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR"

count=0
while IFS= read -r -d '' apk; do
  base="$(basename "$apk")"
  case "$base" in
    *arm64-v8a*) abi="arm64-v8a" ;;
    *armeabi-v7a*) abi="armeabi-v7a" ;;
    *x86_64*) abi="x86_64" ;;
    *x86*) abi="x86" ;;
    *) abi="universal" ;;
  esac
  dest="$OUT_DIR/MeowBox-${VERSION}-${abi}${SUFFIX}.apk"
  cp -f "$apk" "$dest"
  count=$((count + 1))
done < <(find "$REPO_ROOT/app/build/outputs/apk" -name '*.apk' -print0)

[ "$count" -gt 0 ] || die "No APK files found under app/build/outputs/apk."
ls -lh "$OUT_DIR"/*.apk
log_ok "Packaged ${count} APK(s) into ${OUT_DIR}"
