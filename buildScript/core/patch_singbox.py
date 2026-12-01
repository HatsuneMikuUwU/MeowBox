#!/usr/bin/env python3
"""Apply resilient source patches to upstream sing-box files that drift across alpha tags."""

from __future__ import annotations

import sys
from pathlib import Path


def patch_box_go(singbox_dir: Path) -> None:
    box_go = singbox_dir / "box.go"
    content = box_go.read_text(encoding="utf-8")
    old = "experimentalOptions.CacheFile.Enabled || options.PlatformLogWriter != nil"
    new = "experimentalOptions.CacheFile.Enabled"
    if old in content:
        box_go.write_text(content.replace(old, new), encoding="utf-8")
        print("Patched box.go (detached CacheFile from PlatformLogWriter)")


def patch_default_dialer(singbox_dir: Path) -> None:
    dialer_go = singbox_dir / "common/dialer/default.go"
    content = dialer_go.read_text(encoding="utf-8")
    changed = False

    if "var DoNotSelectInterface" not in content:
        if "\nvar (\n" not in content:
            raise RuntimeError("Expected 'var (' block in common/dialer/default.go")
        content = content.replace(
            "\nvar (\n",
            "\nvar DoNotSelectInterface = false\n\nvar (\n",
            1,
        )
        changed = True

    targets = [
        (
            "if d.networkStrategy == nil || !d.canUseNetworkStrategy.Load() {",
            "if DoNotSelectInterface || d.networkStrategy == nil || !d.canUseNetworkStrategy.Load() {",
        ),
        (
            "if d.networkStrategy == nil {",
            "if DoNotSelectInterface || d.networkStrategy == nil {",
        ),
    ]
    for old, new in targets:
        if old in content:
            content = content.replace(old, new)
            changed = True
            break

    if changed:
        dialer_go.write_text(content, encoding="utf-8")
        print("Patched common/dialer/default.go (DoNotSelectInterface guard)")


def main() -> int:
    singbox_dir = Path(sys.argv[1]) if len(sys.argv) > 1 else Path(".")
    patch_box_go(singbox_dir)
    patch_default_dialer(singbox_dir)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
