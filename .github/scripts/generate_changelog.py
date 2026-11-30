#!/usr/bin/env python3
"""Generate a grouped Markdown changelog from Git history and optional APK checksums."""

from __future__ import annotations

import argparse
import hashlib
import os
import re
import subprocess
import sys
from pathlib import Path

CONVENTIONAL_RE = re.compile(
    r"^(?P<type>[a-zA-Z]+)(?:\((?P<scope>[^)]+)\))?(?P<breaking>!)?:\s*(?P<subject>.+)$"
)

SECTION_ORDER = [
    ("breaking", "⚠️ Breaking Changes"),
    ("feat", "✨ Features"),
    ("fix", "🐛 Bug Fixes"),
    ("perf", "⚡ Performance & Refactoring"),
    ("chore", "🔧 Maintenance & Build"),
    ("other", "📦 Other Changes"),
]

TYPE_TO_SECTION = {
    "feat": "feat",
    "fix": "fix",
    "perf": "perf",
    "refactor": "perf",
    "chore": "chore",
    "build": "chore",
    "ci": "chore",
    "docs": "chore",
    "style": "chore",
    "test": "chore",
    "revert": "fix",
}


def run_git(args: list[str]) -> str:
    res = subprocess.run(
        ["git", *args],
        capture_output=True,
        text=True,
        check=False,
    )
    if res.returncode != 0:
        return ""
    return res.stdout.strip()


def tag_exists(tag: str) -> bool:
    return bool(run_git(["rev-parse", "--verify", f"refs/tags/{tag}"]))


def find_previous_app_tag(current_tag: str | None, target_ref: str) -> str | None:
    tags_raw = run_git(["tag", "--merged", target_ref, "--sort=-creatordate"])
    if not tags_raw:
        return None
    tags = [t.strip() for t in tags_raw.splitlines() if t.strip()]
    for tag in tags:
        if current_tag and tag == current_tag:
            continue
        if tag.startswith("core-"):
            continue
        return tag
    return None


def collect_commits(prev_tag: str | None, target_ref: str) -> list[tuple[str, str, str]]:
    rev_range = f"{prev_tag}..{target_ref}" if prev_tag else target_ref
    fmt = "%h%x1f%s%x1f%an"
    out = run_git(["log", "--no-merges", f"--pretty=format:{fmt}", rev_range])
    if not out:
        return []
    commits: list[tuple[str, str, str]] = []
    for line in out.splitlines():
        parts = line.split("\x1f")
        if len(parts) == 3:
            commits.append((parts[0], parts[1].strip(), parts[2].strip()))
    return commits


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def build_changelog(
    tag: str | None,
    repo: str | None,
    apk_dir: Path | None,
) -> str:
    target_ref = tag if (tag and tag_exists(tag)) else "HEAD"
    prev_tag = find_previous_app_tag(tag, target_ref)
    commits = collect_commits(prev_tag, target_ref)

    grouped: dict[str, list[str]] = {key: [] for key, _ in SECTION_ORDER}

    for short_sha, subject, _author in commits:
        sha_ref = (
            f"[`{short_sha}`](https://github.com/{repo}/commit/{short_sha})"
            if repo
            else f"`{short_sha}`"
        )
        m = CONVENTIONAL_RE.match(subject)
        if m:
            ctype = m.group("type").lower()
            scope = m.group("scope")
            breaking = bool(m.group("breaking"))
            desc = m.group("subject").strip()
            prefix = f"**{scope}:** " if scope else ""
            entry = f"- {prefix}{desc} ({sha_ref})"
            if breaking:
                grouped["breaking"].append(entry)
            section = TYPE_TO_SECTION.get(ctype, "other")
            grouped[section].append(entry)
        else:
            grouped["other"].append(f"- {subject} ({sha_ref})")

    lines: list[str] = []
    heading = f"## MeowBox {tag}" if tag else "## MeowBox Changelog"
    lines.append(heading)
    lines.append("")

    has_entries = False
    for key, title in SECTION_ORDER:
        items = grouped[key]
        if not items:
            continue
        has_entries = True
        lines.append(f"### {title}")
        lines.extend(items)
        lines.append("")

    if not has_entries:
        lines.append("_No user-facing commit changes recorded since the previous release._")
        lines.append("")

    if apk_dir and apk_dir.is_dir():
        apks = sorted(apk_dir.glob("*.apk"))
        if apks:
            lines.append("### 🔐 APK Checksums (SHA-256)")
            lines.append("| File | SHA-256 |")
            lines.append("| --- | --- |")
            for apk in apks:
                lines.append(f"| `{apk.name}` | `{sha256_file(apk)}` |")
            lines.append("")

    if repo and prev_tag:
        compare_to = tag or run_git(["rev-parse", "--short", target_ref]) or "HEAD"
        lines.append(
            f"**Full Changelog**: https://github.com/{repo}/compare/{prev_tag}...{compare_to}"
        )
        lines.append("")

    return "\n".join(lines).rstrip() + "\n"


def main() -> int:
    parser = argparse.ArgumentParser(description="Generate MeowBox changelog.")
    parser.add_argument("--tag", default=None, help="Release tag name (e.g. v1.5.4)")
    parser.add_argument(
        "--repo",
        default=os.environ.get("GITHUB_REPOSITORY", ""),
        help="GitHub repository in owner/name format",
    )
    parser.add_argument("--apk-dir", default=None, help="Directory containing built APKs")
    parser.add_argument("--output", default=None, help="Write Markdown output to file")
    args = parser.parse_args()

    apk_path = Path(args.apk_dir) if args.apk_dir else None
    repo = args.repo.strip() or None
    content = build_changelog(args.tag, repo, apk_path)

    if args.output:
        out_path = Path(args.output)
        out_path.parent.mkdir(parents=True, exist_ok=True)
        out_path.write_text(content, encoding="utf-8")
    else:
        sys.stdout.write(content)

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
