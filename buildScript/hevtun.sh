#!/usr/bin/env bash
# Build hev-socks5-tunnel JNI library (libhev-socks5-tunnel.so) and standalone
# root-mode executable (libroottun.so) for all Android ABIs under app/src/main/jniLibs.
#
# JNI entry points (TProxyStartService/TProxyStopService/TProxyIsRunning/TProxyGetStats)
# are bound via RegisterNatives to moe.matsuri.nb4a.hevtun.HevTunNative; keep
# -DPKGNAME / -DCLSNAME in sync with HevTunNative.kt.
#
# Optional environment overrides:
#   HEV_SRC      path to hev-socks5-tunnel checkout (default: <repo>/hev-socks5-tunnel)
#   HEV_VERSION  fallback git tag when submodule init is unavailable
#   HEV_ABIS     space-separated ABI list (default from versions.env)
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=buildScript/common.sh
source "$SCRIPT_DIR/common.sh"

setup_android_ndk

HEV_SRC="${HEV_SRC:-$REPO_ROOT/hev-socks5-tunnel}"
OUT_DIR="$REPO_ROOT/app/src/main/jniLibs"
BUILD_DIR="$REPO_ROOT/.hev-build"

if [ ! -f "$HEV_SRC/Android.mk" ]; then
  if [ -e "$REPO_ROOT/.git" ]; then
    log_info "Initializing hev-socks5-tunnel submodule..."
    git -C "$REPO_ROOT" submodule update --init --recursive hev-socks5-tunnel
  else
    log_info "Cloning hev-socks5-tunnel ${HEV_VERSION} into ${HEV_SRC}..."
    mkdir -p "$(dirname "$HEV_SRC")"
    git clone --branch "$HEV_VERSION" --depth 1 --recursive "$HEV_REPO" "$HEV_SRC"
  fi
fi

mkdir -p "$BUILD_DIR/jni"
pushd "$BUILD_DIR" >/dev/null

ln -sfn "$HEV_SRC" jni/hev-socks5-tunnel
echo 'include $(call all-subdir-makefiles)' > jni/Android.mk

log_info "Building libhev-socks5-tunnel.so (${HEV_ABIS})..."
"$ANDROID_NDK_HOME/ndk-build" \
  NDK_PROJECT_PATH=. \
  APP_BUILD_SCRIPT=jni/Android.mk \
  "APP_ABI=$HEV_ABIS" \
  "APP_PLATFORM=android-${ANDROID_MIN_API}" \
  "APP_CFLAGS=-O3 -DPKGNAME=moe/matsuri/nb4a/hevtun -DCLSNAME=HevTunNative" \
  "APP_LDFLAGS=-Wl,--build-id=none -Wl,--hash-style=gnu" \
  NDK_LIBS_OUT="$BUILD_DIR/libs" \
  NDK_OUT="$BUILD_DIR/obj"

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

log_info "Building libroottun.so (${HEV_ABIS})..."
"$ANDROID_NDK_HOME/ndk-build" \
  NDK_PROJECT_PATH=. \
  APP_BUILD_SCRIPT=jni/exec.mk \
  "APP_ABI=$HEV_ABIS" \
  "APP_PLATFORM=android-${ANDROID_MIN_API}" \
  "APP_CFLAGS=-O3" \
  "APP_LDFLAGS=-Wl,--build-id=none -Wl,--hash-style=gnu" \
  NDK_LIBS_OUT="$BUILD_DIR/libs-exec" \
  NDK_OUT="$BUILD_DIR/obj-exec"

popd >/dev/null

for abi in $HEV_ABIS; do
  mkdir -p "$OUT_DIR/$abi"
  cp -f "$BUILD_DIR/libs/$abi/libhev-socks5-tunnel.so" "$OUT_DIR/$abi/libhev-socks5-tunnel.so"
  cp -f "$BUILD_DIR/libs-exec/$abi/roottun" "$OUT_DIR/$abi/libroottun.so"
  log_ok "Installed $abi (libhev-socks5-tunnel.so, libroottun.so)"
done
