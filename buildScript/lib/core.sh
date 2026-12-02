#!/usr/bin/env bash
set -euo pipefail

case "${1:-all}" in
  init)
    bash buildScript/lib/core/init.sh
    ;;
  test)
    shift
    source buildScript/lib/core/get_source_env.sh
    (cd libcore && go test -ldflags="-checklinkname=0" -tags="${CORE_TAGS//,with_naive_outbound/}" "$@" ./...)
    ;;
  build)
    shift
    bash buildScript/lib/core/build.sh "$@"
    ;;
  *)
    bash buildScript/lib/core/init.sh
    bash buildScript/lib/core/build.sh "$@"
    ;;
esac
