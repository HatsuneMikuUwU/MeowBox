#!/usr/bin/env bash
# =============================================================================
# Convenience wrapper: prepare sources + build libcore.aar in one step
# =============================================================================
# Preferred ways to call this:
#   make core
#   ./run lib build_libcore
# =============================================================================
set -euo pipefail

SCRIPT_DIRECTORY="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPOSITORY_ROOT="$(cd "${SCRIPT_DIRECTORY}/../.." && pwd)"

bash "${REPOSITORY_ROOT}/buildScript/lib/core/prepare.sh"
bash "${REPOSITORY_ROOT}/buildScript/lib/core/build_aar.sh"
