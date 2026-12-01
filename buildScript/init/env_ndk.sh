#!/usr/bin/env bash
# =============================================================================
# Locate a usable Android NDK and export ANDROID_NDK_HOME / NDK
# =============================================================================
# Safe to source multiple times.
# =============================================================================

ENV_NDK_SCRIPT_DIRECTORY="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# Pull default NDK version from the central config when available
if [ -f "${ENV_NDK_SCRIPT_DIRECTORY}/../lib/core/config.sh" ]; then
  # shellcheck source=/dev/null
  source "${ENV_NDK_SCRIPT_DIRECTORY}/../lib/core/config.sh"
fi
ANDROID_NDK_VERSION="${ANDROID_NDK_VERSION:-30.0.16248370}"

# Discover ANDROID_HOME if it is not already set
if [ -z "${ANDROID_HOME:-}" ]; then
  for candidate_path in \
    "${HOME}/Android/Sdk" \
    "${HOME}/.local/lib/android/sdk" \
    "${HOME}/Library/Android/sdk" \
    "/usr/lib/android-sdk" \
    "/opt/android-sdk"
  do
    if [ -d "${candidate_path}" ]; then
      export ANDROID_HOME="${candidate_path}"
      break
    fi
  done
fi

# Resolve the concrete NDK path
resolved_ndk_path="${ANDROID_HOME:-}/ndk/${ANDROID_NDK_VERSION}"
[ -f "${resolved_ndk_path}/source.properties" ] || resolved_ndk_path="${ANDROID_NDK_HOME:-}"
[ -f "${resolved_ndk_path}/source.properties" ] || resolved_ndk_path="${NDK:-}"
[ -f "${resolved_ndk_path}/source.properties" ] || resolved_ndk_path="${ANDROID_HOME:-}/ndk-bundle"

if [ ! -f "${resolved_ndk_path}/source.properties" ]; then
  echo "Error: Android NDK ${ANDROID_NDK_VERSION} not found." >&2
  echo "  Looked under: \$ANDROID_HOME/ndk/, \$ANDROID_NDK_HOME, \$NDK" >&2
  echo "  Install with: sdkmanager --install \"ndk;${ANDROID_NDK_VERSION}\"" >&2
  exit 1
fi

export ANDROID_NDK_HOME="${resolved_ndk_path}"
export NDK="${resolved_ndk_path}"
