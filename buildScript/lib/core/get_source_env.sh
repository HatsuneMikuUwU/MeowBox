#!/usr/bin/env bash
# Single source of truth for MeowBox native core (libcore / sing-box) builds.
# Any variable here can be overridden via environment variables during development.

# Upstream sing-box
export CORE_VERSION="${CORE_VERSION:-1.15.0-alpha.16}"
export SING_BOX_REPO="${SING_BOX_REPO:-https://github.com/SagerNet/sing-box.git}"

# Upstream Go plugin repos patched for qtls compatibility
export SING_JUICITY_REPO="${SING_JUICITY_REPO:-https://github.com/exclavenetwork/sing-juicity.git}"
export SING_JUICITY_VERSION="${SING_JUICITY_VERSION:-v0.3.1}"
export SING_TRUSTTUNNEL_REPO="${SING_TRUSTTUNNEL_REPO:-https://github.com/xchacha20-poly1305/sing-trusttunnel.git}"
export SING_TRUSTTUNNEL_VERSION="${SING_TRUSTTUNNEL_VERSION:-v0.4.0-beta.1}"

# Build tags (host unit tests exclude with_naive_outbound)
export CORE_TAGS="${CORE_TAGS:-with_gvisor,with_quic,with_wireguard,with_utls,with_clash_api,with_tailscale,with_openvpn,with_openconnect,with_naive_outbound,badlinkname,tfogo_checklinkname0}"
export CORE_TEST_TAGS="${CORE_TEST_TAGS:-${CORE_TAGS//,with_naive_outbound/}}"

# Toolchain versions
export GO_VERSION="${GO_VERSION:-1.27.4}"
export GOMOBILE_VERSION="${GOMOBILE_VERSION:-v0.1.13}"
export ANDROID_NDK_VERSION="${ANDROID_NDK_VERSION:-30.0.16248370}"
export ANDROID_MIN_API="${ANDROID_MIN_API:-24}"

# Build target ("android" = all ABIs, or e.g. "android/arm64" for fast local dev)
export CORE_TARGET="${CORE_TARGET:-android}"
