#!/usr/bin/env bash
set -euo pipefail

source "buildScript/init/env.sh"
bash buildScript/lib/core/get_source.sh

[ -f libcore/go.mod ] || exit 1
cd libcore
bash ./init.sh
