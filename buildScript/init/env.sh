#!/usr/bin/env bash
# =============================================================================
# Common environment for all buildScript helpers
# =============================================================================
# Sets:
#   REPOSITORY_ROOT / SRC_ROOT
#   Per-ABI C/C++ compilers and strip tools from the NDK
# =============================================================================

# shellcheck source=/dev/null
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/env_ndk.sh"

if [[ "${OSTYPE:-}" =~ ^darwin ]]; then
  export REPOSITORY_ROOT="${REPOSITORY_ROOT:-${PWD}}"
else
  export REPOSITORY_ROOT="${REPOSITORY_ROOT:-$(realpath .)}"
fi
# Keep the old short name for compatibility with existing patches/scripts
export SRC_ROOT="${REPOSITORY_ROOT}"

# Locate the prebuilt LLVM toolchain inside the NDK
ndk_toolchain_bin="${ANDROID_NDK_HOME}/toolchains/llvm/prebuilt/linux-x86_64/bin"
if [ ! -d "${ndk_toolchain_bin}" ]; then
  ndk_toolchain_bin="${ANDROID_NDK_HOME}/toolchains/llvm/prebuilt/darwin-x86_64/bin"
fi
if [ ! -d "${ndk_toolchain_bin}" ]; then
  # Newer NDKs may use a different host tag
  ndk_toolchain_bin="$(echo "${ANDROID_NDK_HOME}"/toolchains/llvm/prebuilt/*/bin | awk '{print $1}')"
fi

# armv7
export ANDROID_ARM_CC="${ndk_toolchain_bin}/armv7a-linux-androideabi21-clang"
export ANDROID_ARM_CXX="${ndk_toolchain_bin}/armv7a-linux-androideabi21-clang++"
export ANDROID_ARM_CC_21="${ndk_toolchain_bin}/armv7a-linux-androideabi21-clang"
export ANDROID_ARM_CXX_21="${ndk_toolchain_bin}/armv7a-linux-androideabi21-clang++"
export ANDROID_ARM_STRIP="${ndk_toolchain_bin}/llvm-strip"

# aarch64
export ANDROID_ARM64_CC="${ndk_toolchain_bin}/aarch64-linux-android21-clang"
export ANDROID_ARM64_CXX="${ndk_toolchain_bin}/aarch64-linux-android21-clang++"
export ANDROID_ARM64_STRIP="${ndk_toolchain_bin}/llvm-strip"

# x86
export ANDROID_X86_CC="${ndk_toolchain_bin}/i686-linux-android21-clang"
export ANDROID_X86_CXX="${ndk_toolchain_bin}/i686-linux-android21-clang++"
export ANDROID_X86_CC_21="${ndk_toolchain_bin}/i686-linux-android21-clang"
export ANDROID_X86_CXX_21="${ndk_toolchain_bin}/i686-linux-android21-clang++"
export ANDROID_X86_STRIP="${ndk_toolchain_bin}/llvm-strip"

# x86_64
export ANDROID_X86_64_CC="${ndk_toolchain_bin}/x86_64-linux-android21-clang"
export ANDROID_X86_64_CXX="${ndk_toolchain_bin}/x86_64-linux-android21-clang++"
export ANDROID_X86_64_STRIP="${ndk_toolchain_bin}/llvm-strip"
