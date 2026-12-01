#!/usr/bin/env python3
"""Patch legacy qtls.Dial/Listen calls in third-party sing-* plugins for newer sing-quic."""

from __future__ import annotations

import sys
from pathlib import Path

TARGETS: dict[str, tuple[int, str]] = {
    "qtls.Dial": (4, "nil"),
    "qtls.DialEarly": (4, "nil"),
    "qtls.Listen": (3, "qtls.ListenOptions{}"),
    "qtls.ListenEarly": (3, "qtls.ListenOptions{}"),
}


def patch_qtls_calls(text: str) -> str:
    i = 0
    n = len(text)
    out: list[str] = []
    sorted_names = sorted(TARGETS.keys(), key=len, reverse=True)

    while i < n:
        if text.startswith("//", i):
            end = text.find("\n", i)
            if end == -1:
                out.append(text[i:])
                break
            out.append(text[i : end + 1])
            i = end + 1
            continue
        if text.startswith("/*", i):
            end = text.find("*/", i + 2)
            if end == -1:
                out.append(text[i:])
                break
            out.append(text[i : end + 2])
            i = end + 2
            continue
        if text[i] in ('"', "`"):
            quote = text[i]
            j = i + 1
            while j < n:
                if quote == '"' and text[j] == "\\":
                    j += 2
                    continue
                if text[j] == quote:
                    j += 1
                    break
                j += 1
            out.append(text[i:j])
            i = j
            continue

        matched = None
        for name in sorted_names:
            if text.startswith(name + "(", i):
                if i > 0 and (text[i - 1].isalnum() or text[i - 1] == "_"):
                    continue
                matched = name
                break
        if not matched:
            out.append(text[i])
            i += 1
            continue

        expected_args, extra_arg = TARGETS[matched]
        open_paren = i + len(matched)
        j = open_paren + 1
        depth_p = 1
        depth_b = 0
        depth_s = 0
        arg_count = 0
        has_token = False
        last_non_ws = open_paren

        while j < n and depth_p > 0:
            ch = text[j]
            if text.startswith("//", j):
                end = text.find("\n", j)
                j = n if end == -1 else end + 1
                continue
            if text.startswith("/*", j):
                end = text.find("*/", j + 2)
                j = n if end == -1 else end + 2
                continue
            if ch in ('"', "`"):
                quote = ch
                j += 1
                while j < n:
                    if quote == '"' and text[j] == "\\":
                        j += 2
                        continue
                    if text[j] == quote:
                        j += 1
                        break
                    j += 1
                has_token = True
                last_non_ws = j - 1
                continue
            if ch == "(":
                depth_p += 1
                has_token = True
                last_non_ws = j
            elif ch == ")":
                depth_p -= 1
                if depth_p == 0:
                    if has_token:
                        arg_count += 1
                    break
                last_non_ws = j
            elif ch == "{":
                depth_b += 1
                has_token = True
                last_non_ws = j
            elif ch == "}":
                depth_b -= 1
                last_non_ws = j
            elif ch == "[":
                depth_s += 1
                has_token = True
                last_non_ws = j
            elif ch == "]":
                depth_s -= 1
                last_non_ws = j
            elif ch == "," and depth_p == 1 and depth_b == 0 and depth_s == 0:
                arg_count += 1
                has_token = False
                last_non_ws = j
            elif not ch.isspace():
                has_token = True
                last_non_ws = j
            j += 1

        if depth_p == 0 and arg_count == expected_args:
            if text[last_non_ws] == ",":
                insert_pos = last_non_ws + 1
                patched = f"{text[i:insert_pos]} {extra_arg},{text[insert_pos : j + 1]}"
            else:
                patched = f"{text[i:j]}, {extra_arg})"
            out.append(patched)
            i = j + 1
        else:
            out.append(text[i : j + 1])
            i = j + 1

    return "".join(out)


def main() -> int:
    root = Path(sys.argv[1]) if len(sys.argv) > 1 else Path(".")
    for go_file in sorted(root.rglob("*.go")):
        orig = go_file.read_text(encoding="utf-8")
        updated = patch_qtls_calls(orig)
        if updated != orig:
            go_file.write_text(updated, encoding="utf-8")
            print(f"Patched qtls calls in {go_file}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
