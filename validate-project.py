#!/usr/bin/env python3
"""Offline structural checks for FT Helper Cosmic; does not replace Gradle compilation."""
import json
from pathlib import Path

root = Path(__file__).resolve().parent
meta = json.loads((root / "src/main/resources/fabric.mod.json").read_text(encoding="utf-8"))
assert meta["id"] == "ft_helper_cosmic", meta
assert meta["environment"] == "client", meta
assert "client" in meta["entrypoints"], meta

java_files = list((root / "src/main/java").rglob("*.java"))
assert java_files, "No Java sources found"
for path in java_files:
    text = path.read_text(encoding="utf-8")
    # Basic delimiter balance after removing strings and comments is intentionally
    # conservative; the Java compiler remains the authoritative check.
    cleaned = __import__("re").sub(r'"(?:\\.|[^"\\])*"|//[^\n]*|/\*.*?\*/', '""', text, flags=__import__("re").S)
    for left, right in [("{", "}"), ("(", ")")]:
        depth = 0
        for char in cleaned:
            if char == left:
                depth += 1
            elif char == right:
                depth -= 1
            if depth < 0:
                raise SystemExit(f"Unbalanced {left}{right} in {path}")
        if depth:
            raise SystemExit(f"Unbalanced {left}{right} in {path}")

props = (root / "gradle.properties").read_text(encoding="utf-8")
assert "minecraft_version=1.21.11" in props, "Minecraft target must be 1.21.11"
version_line = next((line for line in props.splitlines() if line.startswith("mod_version=")), None)
assert version_line and version_line.split("=", 1)[1].strip(), "Missing mod_version"
assert meta["version"] == "${version}", "fabric.mod.json version must be expanded by Gradle"

print(f"OK: metadata, project versions, and {len(java_files)} Java source files structurally checked.")
print("NOTE: This is not a Gradle compile or an in-game test.")
