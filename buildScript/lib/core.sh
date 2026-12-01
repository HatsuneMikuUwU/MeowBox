#!/usr/bin/env bash
# Compatibility shim — prefer: make core   or   ./run lib build_libcore
exec "$(cd "$(dirname "$0")" && pwd)/build_libcore.sh" "$@"
