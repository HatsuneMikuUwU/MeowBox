#!/usr/bin/env bash
# Build the Mihomo (Clash Meta) native plugin executable (libmihomo.so) for all Android ABIs
# and place the artifacts under plugin/mihomo/src/main/jniLibs/<abi>/libmihomo.so.
#
# Usage:
#   bash buildScript/compile-mihomo.sh
#
# Optional environment overrides:
#   MIHOMO_REPO     Upstream Mihomo git repo (default from get_source_env.sh)
#   MIHOMO_VERSION  Explicit git tag/branch/commit (default from get_source_env.sh)
#   MIHOMO_SRC      Local Mihomo source directory (skips git clone/fetch)
#   FORCE_MIHOMO    Set to 1 to rebuild even when libmihomo.so already exists
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
source "$SCRIPT_DIR/init/env_ndk.sh"
source "$SCRIPT_DIR/lib/core/get_source_env.sh"

MIHOMO_REPO="${MIHOMO_REPO:-https://github.com/MetaCubeX/mihomo.git}"
MIHOMO_VERSION="${MIHOMO_VERSION:-Prerelease-Alpha}"
FORCE_MIHOMO="${FORCE_MIHOMO:-0}"
MIHOMO_SRC="${MIHOMO_SRC:-}"
API_LEVEL="${MIHOMO_ANDROID_API:-${ANDROID_MIN_API:-24}}"

OUT_DIR="$REPO_DIR/plugin/mihomo/src/main/jniLibs"
BUILD_DIR="$REPO_DIR/.mihomo-build"
SRC_DIR="$BUILD_DIR/mihomo"

ABIS=(arm64-v8a armeabi-v7a x86 x86_64)

if [ "$FORCE_MIHOMO" != "1" ]; then
    ALL_PRESENT=1
    for abi in "${ABIS[@]}"; do
        if [ ! -f "$OUT_DIR/$abi/libmihomo.so" ]; then
            ALL_PRESENT=0
            break
        fi
    done
    if [ "$ALL_PRESENT" = "1" ]; then
        echo ">> libmihomo.so already present for all ABIs (set FORCE_MIHOMO=1 to rebuild)"
        exit 0
    fi
fi

mkdir -p "$BUILD_DIR"
if [ -n "$MIHOMO_SRC" ]; then
    if [ ! -f "$MIHOMO_SRC/go.mod" ]; then
        echo "error: MIHOMO_SRC=$MIHOMO_SRC is not a Go module directory" >&2
        exit 1
    fi
    echo ">> using local Mihomo source from $MIHOMO_SRC"
    rm -rf "$SRC_DIR"
    mkdir -p "$SRC_DIR"
    cp -a "$MIHOMO_SRC/." "$SRC_DIR/"
    pushd "$SRC_DIR" > /dev/null
    if [ -d .git ]; then
        COMMIT_SHORT="$(git rev-parse --short=7 HEAD)"
    else
        COMMIT_SHORT="local"
    fi
else
    echo ">> syncing Mihomo ($MIHOMO_VERSION) from $MIHOMO_REPO"
    if [ ! -d "$SRC_DIR/.git" ]; then
        if ! git clone --depth 1 --branch "$MIHOMO_VERSION" "$MIHOMO_REPO" "$SRC_DIR" 2>/dev/null; then
            git clone --filter=blob:none "$MIHOMO_REPO" "$SRC_DIR"
        fi
    fi
    pushd "$SRC_DIR" > /dev/null
    git remote set-url origin "$MIHOMO_REPO"
    if ! git fetch --depth 1 origin "refs/tags/${MIHOMO_VERSION}" 2>/dev/null; then
        git fetch --depth 1 origin "$MIHOMO_VERSION"
    fi
    git checkout --force FETCH_HEAD
    git clean -fdxq
    COMMIT_SHORT="$(git rev-parse --short=7 HEAD)"
fi

BUILD_TIME="$(date -u)"
VERSION_STR="${MIHOMO_VERSION}-${COMMIT_SHORT}"
echo ">> building Mihomo ${VERSION_STR}"

HOST_TAG=""
for candidate in linux-x86_64 darwin-arm64 darwin-x86_64; do
    if [ -d "$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/$candidate/bin" ]; then
        HOST_TAG="$candidate"
        break
    fi
done
if [ -z "$HOST_TAG" ]; then
    echo "error: NDK LLVM toolchain not found under $ANDROID_NDK_HOME" >&2
    exit 1
fi
TOOLCHAIN_BIN="$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/$HOST_TAG/bin"

export GOTOOLCHAIN=auto
export CGO_LDFLAGS="${CGO_LDFLAGS:-} -Wl,-z,max-page-size=16384"
go mod download

build_abi() {
    local abi="$1"
    local goarch="$2"
    local goarm="$3"
    local cc_bin="$4"
    local out_file="$OUT_DIR/$abi/libmihomo.so"

    if [ "$FORCE_MIHOMO" != "1" ] && [ -f "$out_file" ]; then
        echo ">> skipping $abi (already exists)"
        return 0
    fi

    mkdir -p "$OUT_DIR/$abi"
    echo ">> building libmihomo.so for $abi (GOARCH=$goarch, CC=$(basename "$cc_bin"))"

    local ldflags="-X 'github.com/metacubex/mihomo/constant.Version=${VERSION_STR}' -X 'github.com/metacubex/mihomo/constant.BuildTime=${BUILD_TIME}' -s -w -buildid= -checklinkname=0"
    if [ -n "$goarm" ]; then
        GOOS=android GOARCH="$goarch" GOARM="$goarm" CGO_ENABLED=1 CC="$cc_bin" \
            go build -v -tags with_gvisor -trimpath -buildvcs=false -ldflags="$ldflags" -o "$out_file" .
    else
        GOOS=android GOARCH="$goarch" CGO_ENABLED=1 CC="$cc_bin" \
            go build -v -tags with_gvisor -trimpath -buildvcs=false -ldflags="$ldflags" -o "$out_file" .
    fi
    chmod 755 "$out_file"
}

PIDS=()
build_abi "arm64-v8a"   "arm64" ""  "$TOOLCHAIN_BIN/aarch64-linux-android${API_LEVEL}-clang" &
PIDS+=($!)
build_abi "armeabi-v7a" "arm"   "7" "$TOOLCHAIN_BIN/armv7a-linux-androideabi${API_LEVEL}-clang" &
PIDS+=($!)
build_abi "x86"         "386"   ""  "$TOOLCHAIN_BIN/i686-linux-android${API_LEVEL}-clang" &
PIDS+=($!)
build_abi "x86_64"      "amd64" ""  "$TOOLCHAIN_BIN/x86_64-linux-android${API_LEVEL}-clang" &
PIDS+=($!)

FAILED=0
for pid in "${PIDS[@]}"; do
    wait "$pid" || FAILED=1
done
if [ "$FAILED" != "0" ]; then
    echo "error: one or more Mihomo ABI builds failed" >&2
    exit 1
fi

popd > /dev/null
echo ">> Mihomo plugin binaries built successfully:"
ls -lh "$OUT_DIR"/*/libmihomo.so
