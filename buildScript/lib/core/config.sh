#!/usr/bin/env bash
# =============================================================================
# Central configuration for building the native libcore (sing-box)
# =============================================================================
# This is the single source of truth for versions and build tags.
# All other core-related scripts source this file.
#
# You can override any value before sourcing, for example:
#   CORE_VERSION=1.14.0 source buildScript/lib/core/config.sh
# =============================================================================

# Tag of the upstream sing-box repository that we build against
export CORE_VERSION="${CORE_VERSION:-1.15.0-alpha.16}"

# Git repository URL of sing-box
export SING_BOX_REPOSITORY="${SING_BOX_REPOSITORY:-https://github.com/SagerNet/sing-box.git}"

# Build tags passed to gomobile / go build.
# These control which optional features are compiled into libcore.
export CORE_BUILD_TAGS="${CORE_BUILD_TAGS:-with_gvisor,with_quic,with_wireguard,with_utls,with_clash_api,with_tailscale,with_openvpn,with_openconnect,with_naive_outbound,badlinkname,tfogo_checklinkname0}"

# Version of sagernet/gomobile used for Android binding
export GOMOBILE_VERSION="${GOMOBILE_VERSION:-v0.1.13}"

# Exact Android NDK version required for reproducible builds
export ANDROID_NDK_VERSION="${ANDROID_NDK_VERSION:-30.0.16248370}"

# Minimum Android API level for the generated AAR
export ANDROID_MIN_API_LEVEL="${ANDROID_MIN_API_LEVEL:-24}"

# Recommended Go version (informational, mainly for CI)
export EXPECTED_GO_VERSION="${EXPECTED_GO_VERSION:-1.27.4}"

# Backward-compatible aliases (old short names still work)
export SING_BOX_REPO="${SING_BOX_REPOSITORY}"
export CORE_TAGS="${CORE_BUILD_TAGS}"
export ANDROID_MIN_API="${ANDROID_MIN_API_LEVEL}"
