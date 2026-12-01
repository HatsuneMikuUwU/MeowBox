#!/usr/bin/env bash
# =============================================================================
# Build the hev-socks5-tunnel JNI library for all Android ABIs
# =============================================================================
# Output libraries are written to:
#   app/src/main/jniLibs/<abi>/libhev-socks5-tunnel.so
#   app/src/main/jniLibs/<abi>/libroottun.so
#
# Source: git submodule "hev-socks5-tunnel" at the repository root.
# The app Gradle build can call this script when the .so files are missing.
#
# Usage:
#   ./buildScript/build_hevtun.sh
#   make hevtun
#
# Optional environment overrides:
#   HEV_SOURCE_DIRECTORY   Path to a hev-socks5-tunnel checkout
#   HEV_VERSION            Tag used when the submodule is missing (default: 2.17.1)
# =============================================================================
set -o errexit
set -o pipefail
set -o nounset

SCRIPT_DIRECTORY="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPOSITORY_ROOT="$(cd "$SCRIPT_DIRECTORYECTORY/.." && pwd)"
source "$SCRIPT_DIRECTORYECTORY/init/env_ndk.sh"

HEV_VERSION="${HEV_VERSION:-2.17.1}"
HEV_SOURCE_DIRECTORY="${HEV_SOURCE_DIRECTORY:-$REPOSITORY_ROOT/hev-socks5-tunnel}"
ANDROID_ABIS="armeabi-v7a arm64-v8a x86 x86_64"
OUTPUT_DIRECTORY="$REPOSITORY_ROOT/app/src/main/jniLibs"
BUILD_DIRECTORY="$REPOSITORY_ROOT/.hev-build"

if [ ! -f "$HEV_SOURCE_DIRECTORY/Android.mk" ]; then
    if [ -e "$REPOSITORY_ROOT/.git" ] || [ -d "$REPOSITORY_ROOT/.git" ]; then
        echo ">> initializing hev-socks5-tunnel submodule"
        git -C "$REPOSITORY_ROOT" submodule update --init --recursive hev-socks5-tunnel
    else
        echo ">> cloning hev-socks5-tunnel $HEV_VERSION into $HEV_SOURCE_DIRECTORY"
        mkdir -p "$(dirname "$HEV_SOURCE_DIRECTORY")"
        git clone --branch "$HEV_VERSION" --depth 1 --recursive \
            https://github.com/heiher/hev-socks5-tunnel "$HEV_SOURCE_DIRECTORY"
    fi
fi

# Persistent obj/libs dirs so ndk-build stays incremental between runs.
mkdir -p "$BUILD_DIRECTORYECTORY"
pushd "$BUILD_DIRECTORYECTORY" > /dev/null

if [ ! -e jni/hev-socks5-tunnel ]; then
    mkdir -p jni
    ln -sfn "$HEV_SOURCE_DIRECTORY" jni/hev-socks5-tunnel
    echo 'include $(call all-subdir-makefiles)' > jni/Android.mk
fi

"$ANDROID_NDK_HOME/ndk-build" \
    NDK_PROJECT_PATH=. \
    APP_BUILD_SCRIPT=jni/Android.mk \
    "APP_ABI=$ANDROID_ABIS" \
    APP_PLATFORM=android-21 \
    "APP_CFLAGS=-O3 -DPKGNAME=moe/matsuri/nb4a/hevtun -DCLSNAME=HevTunNative" \
    "APP_LDFLAGS=-Wl,--build-id=none -Wl,--hash-style=gnu" \
    NDK_LIBS_OUT="$BUILD_DIRECTORYECTORY/libs" \
    NDK_OUT="$BUILD_DIRECTORYECTORY/obj"


cat > jni/exec.mk <<'EXECMK'
TOP_PATH := $(call my-dir)/hev-socks5-tunnel

ifeq ($(filter $(modules-get-list),yaml),)
    include $(TOP_PATH)/third-part/yaml/Android.mk
endif
ifeq ($(filter $(modules-get-list),lwip),)
    include $(TOP_PATH)/third-part/lwip/Android.mk
endif
ifeq ($(filter $(modules-get-list),hev-task-system),)
    include $(TOP_PATH)/third-part/hev-task-system/Android.mk
endif

LOCAL_PATH := $(TOP_PATH)
SRCDIR := $(LOCAL_PATH)/src

include $(CLEAR_VARS)
include $(LOCAL_PATH)/build.mk
LOCAL_MODULE    := roottun
LOCAL_SRC_FILES := $(patsubst $(SRCDIR)/%,src/%,$(SRCFILES))
LOCAL_C_INCLUDES := \
	$(LOCAL_PATH)/src \
	$(LOCAL_PATH)/src/misc \
	$(LOCAL_PATH)/src/core/include \
	$(LOCAL_PATH)/third-part/yaml/include \
	$(LOCAL_PATH)/third-part/lwip/src/include \
	$(LOCAL_PATH)/third-part/lwip/src/ports/include \
	$(LOCAL_PATH)/third-part/hev-task-system/include
LOCAL_CFLAGS += -DFD_SET_DEFINED -DSOCKLEN_T_DEFINED
LOCAL_CFLAGS += $(VERSION_CFLAGS)
ifeq ($(TARGET_ARCH_ABI),armeabi-v7a)
LOCAL_CFLAGS += -mfpu=neon
endif
LOCAL_STATIC_LIBRARIES := yaml lwip hev-task-system
LOCAL_LDFLAGS += -Wl,-z,max-page-size=16384
LOCAL_LDFLAGS += -Wl,-z,common-page-size=16384
include $(BUILD_EXECUTABLE)
EXECMK

"$ANDROID_NDK_HOME/ndk-build" \
    NDK_PROJECT_PATH=. \
    APP_BUILD_SCRIPT=jni/exec.mk \
    "APP_ABI=$ANDROID_ABIS" \
    APP_PLATFORM=android-24 \
    "APP_CFLAGS=-O3" \
    "APP_LDFLAGS=-Wl,--build-id=none -Wl,--hash-style=gnu" \
    NDK_LIBS_OUT="$BUILD_DIRECTORYECTORY/libs-exec" \
    NDK_OUT="$BUILD_DIRECTORYECTORY/obj-exec"

popd > /dev/null

for abi in $ANDROID_ABIS; do
    mkdir -p "$OUTPUT_DIRECTORY/$abi"
    cp -f "$BUILD_DIRECTORYECTORY/libs/$abi/libhev-socks5-tunnel.so" "$OUTPUT_DIRECTORY/$abi/"
    echo ">> install $OUTPUT_DIRECTORY/$abi/libhev-socks5-tunnel.so"
    cp -f "$BUILD_DIRECTORYECTORY/libs-exec/$abi/roottun" "$OUTPUT_DIRECTORY/$abi/libroottun.so"
    echo ">> install $OUTPUT_DIRECTORY/$abi/libroottun.so"
done
