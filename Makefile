# =============================================================================
# MeowBox Build Makefile
# =============================================================================
# Usage: make <target>
#
# Common targets:
#   make core          - Fetch sources + build libcore.aar
#   make assets        - Download geoip / geosite databases
#   make hevtun        - Build hev-socks5-tunnel JNI libraries
#   make apk           - Build debug APK (requires core + assets)
#   make apk-release   - Build release APK
#   make clean         - Remove build artifacts
#   make help          - Show this help
# =============================================================================

.PHONY: help core core-init core-build assets hevtun apk apk-release apk-debug clean status check-env

# Terminal colors
COLOR_CYAN  := \033[36m
COLOR_GREEN := \033[32m
COLOR_YELLOW:= \033[33m
COLOR_RESET := \033[0m

help:
	@echo ""
	@echo "$(COLOR_CYAN)MeowBox Build System$(COLOR_RESET)"
	@echo ""
	@echo "$(COLOR_GREEN)Native / Core:$(COLOR_RESET)"
	@echo "  make core          Fetch sing-box sources, apply patches, build libcore.aar"
	@echo "  make core-init     Only fetch + patch sources (do not run gomobile bind)"
	@echo "  make core-build    Only run gomobile bind (assumes sources are already ready)"
	@echo ""
	@echo "$(COLOR_GREEN)Assets & Native libraries:$(COLOR_RESET)"
	@echo "  make assets        Download latest geoip.db + geosite.db"
	@echo "  make hevtun        Build hev-socks5-tunnel + roottun for all ABIs"
	@echo ""
	@echo "$(COLOR_GREEN)APK:$(COLOR_RESET)"
	@echo "  make apk           Build OSS debug APK (full pipeline)"
	@echo "  make apk-debug     Same as apk"
	@echo "  make apk-release   Build OSS release APK (needs signing environment)"
	@echo ""
	@echo "$(COLOR_GREEN)Utility:$(COLOR_RESET)"
	@echo "  make check-env     Verify Go, NDK and Android SDK are available"
	@echo "  make status        Show current core version and build tags"
	@echo "  make clean         Remove build outputs (libcore.aar, jniLibs, assets)"
	@echo ""

# ---------------------------------------------------------------------------
# Environment checks
# ---------------------------------------------------------------------------
check-env:
	@echo "$(COLOR_CYAN)>> Checking build environment...$(COLOR_RESET)"
	@command -v go >/dev/null || { echo "$(COLOR_YELLOW)Go not found$(COLOR_RESET)"; exit 1; }
	@echo "  Go: $$(go version)"
	@bash -c 'source buildScript/init/env_ndk.sh && echo "  NDK: $$ANDROID_NDK_HOME"'
	@echo "  CORE_VERSION: $$(bash -c 'source buildScript/lib/core/config.sh && echo $$CORE_VERSION')"
	@echo "$(COLOR_GREEN)>> Environment OK$(COLOR_RESET)"

status:
	@bash -c 'source buildScript/lib/core/config.sh && \
		echo "CORE_VERSION          = $$CORE_VERSION" && \
		echo "SING_BOX_REPOSITORY   = $$SING_BOX_REPOSITORY" && \
		echo "CORE_BUILD_TAGS       = $$CORE_BUILD_TAGS" && \
		echo "GOMOBILE_VERSION      = $$GOMOBILE_VERSION" && \
		echo "ANDROID_NDK_VERSION   = $$ANDROID_NDK_VERSION" && \
		echo "ANDROID_MIN_API_LEVEL = $$ANDROID_MIN_API_LEVEL"'

# ---------------------------------------------------------------------------
# Core (libcore.aar)
# ---------------------------------------------------------------------------
core: core-init core-build

core-init:
	@echo "$(COLOR_CYAN)>> Initializing libcore sources...$(COLOR_RESET)"
	@bash buildScript/lib/core/prepare.sh
	@echo "$(COLOR_GREEN)>> Sources ready$(COLOR_RESET)"

core-build:
	@echo "$(COLOR_CYAN)>> Building libcore.aar...$(COLOR_RESET)"
	@bash buildScript/lib/core/build_aar.sh
	@echo "$(COLOR_GREEN)>> libcore.aar installed to app/libs/$(COLOR_RESET)"

# ---------------------------------------------------------------------------
# Assets & HevTun
# ---------------------------------------------------------------------------
assets:
	@echo "$(COLOR_CYAN)>> Downloading geoip / geosite...$(COLOR_RESET)"
	@bash buildScript/lib/download_geo_assets.sh
	@echo "$(COLOR_GREEN)>> Assets ready$(COLOR_RESET)"

hevtun:
	@echo "$(COLOR_CYAN)>> Building hev-socks5-tunnel...$(COLOR_RESET)"
	@bash buildScript/build_hevtun.sh
	@echo "$(COLOR_GREEN)>> hevtun ready$(COLOR_RESET)"

# ---------------------------------------------------------------------------
# APK
# ---------------------------------------------------------------------------
apk apk-debug: core assets
	@echo "$(COLOR_CYAN)>> Building debug APK...$(COLOR_RESET)"
	@echo "sdk.dir=$${ANDROID_HOME}" > local.properties 2>/dev/null || true
	@./gradlew app:assembleOssDebug
	@echo "$(COLOR_GREEN)>> Debug APK ready under app/build/outputs/apk/$(COLOR_RESET)"

apk-release: core assets
	@echo "$(COLOR_CYAN)>> Building release APK...$(COLOR_RESET)"
	@echo "sdk.dir=$${ANDROID_HOME}" > local.properties 2>/dev/null || true
	@./gradlew app:assembleOssRelease
	@echo "$(COLOR_GREEN)>> Release APK ready under app/build/outputs/apk/$(COLOR_RESET)"

# ---------------------------------------------------------------------------
# Clean
# ---------------------------------------------------------------------------
clean:
	@echo "$(COLOR_CYAN)>> Cleaning build artifacts...$(COLOR_RESET)"
	@rm -rf app/libs/libcore.aar
	@rm -rf app/src/main/jniLibs/*/libhev-socks5-tunnel.so
	@rm -rf app/src/main/jniLibs/*/libroottun.so
	@rm -rf app/src/main/assets/sing-box
	@rm -rf .hev-build
	@rm -rf libcore/libcore.aar
	@./gradlew clean 2>/dev/null || true
	@echo "$(COLOR_GREEN)>> Clean done$(COLOR_RESET)"
