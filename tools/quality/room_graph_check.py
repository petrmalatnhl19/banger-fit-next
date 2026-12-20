"""Reject incomplete or vulnerable integrated Room compiler graph."""
import json
from pathlib import Path

report = json.loads(Path("build/reports/dependency-audit/inventory.json").read_text())
assert not report["unresolved"], "Unresolved dependency"
compiler = [r for r in report["packages"] if r["name"] == "androidx.room:room-compiler"]
scopes = {s for r in compiler for s in r["scopes"] if s.startswith(":core:data:") and "ksp" in s.lower()}
assert scopes, "No Room compiler processor classpath in inventory"
for scope in scopes:
    guava = {r["version"] for r in report["packages"] if r["name"] == "com.google.guava:guava" and scope in r["scopes"]}
    assert guava == {"33.7.2-jre"}, f"Unexpected compiler Guava: {scope}: {guava}"
assert any(r["name"] == "androidx.room:room-runtime-android" and any(s.startswith(":core:data:") for s in r["scopes"]) for r in report["packages"]), "Room runtime absent"
print("Room integrated compiler and runtime graph present with pinned Guava")
