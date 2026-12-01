#!/usr/bin/env bash

_ENV_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=env_ndk.sh
source "$_ENV_DIR/env_ndk.sh"

export SRC_ROOT="$(cd "$_ENV_DIR/../.." && pwd)"

case "$(uname -s)" in
  Darwin) _NDK_HOST_TAG="darwin-x86_64" ;;
  *)      _NDK_HOST_TAG="linux-x86_64" ;;
esac

DEPS="$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/${_NDK_HOST_TAG}/bin"

export ANDROID_ARM_CC="$DEPS/armv7a-linux-androideabi21-clang"
export ANDROID_ARM_CXX="$DEPS/armv7a-linux-androideabi21-clang++"
export ANDROID_ARM_CC_21="$DEPS/armv7a-linux-androideabi21-clang"
export ANDROID_ARM_CXX_21="$DEPS/armv7a-linux-androideabi21-clang++"
export ANDROID_ARM_STRIP="$DEPS/llvm-strip"

export ANDROID_ARM64_CC="$DEPS/aarch64-linux-android21-clang"
export ANDROID_ARM64_CXX="$DEPS/aarch64-linux-android21-clang++"
export ANDROID_ARM64_STRIP="$DEPS/llvm-strip"

export ANDROID_X86_CC="$DEPS/i686-linux-android21-clang"
export ANDROID_X86_CXX="$DEPS/i686-linux-android21-clang++"
export ANDROID_X86_CC_21="$DEPS/i686-linux-android21-clang"
export ANDROID_X86_CXX_21="$DEPS/i686-linux-android21-clang++"
export ANDROID_X86_STRIP="$DEPS/llvm-strip"

export ANDROID_X86_64_CC="$DEPS/x86_64-linux-android21-clang"
export ANDROID_X86_64_CXX="$DEPS/x86_64-linux-android21-clang++"
export ANDROID_X86_64_STRIP="$DEPS/llvm-strip"
