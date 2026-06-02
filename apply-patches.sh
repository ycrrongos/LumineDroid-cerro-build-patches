#!/usr/bin/env bash
set -euo pipefail
PATCH_REPO="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

ROOT="${1:-}"
if [[ -z "$ROOT" ]]; then
  echo "Usage: $0 <path-to-LumineDroid_cerro-tree>" >&2
  exit 1
fi

ROOT="$(cd "$ROOT" && pwd)"
MANIFEST="$PATCH_REPO/patch-manifest.json"
OVERLAY="$PATCH_REPO/overlay"

if [[ ! -f "$MANIFEST" ]]; then echo "Missing $MANIFEST" >&2; exit 1; fi
if [[ ! -d "$OVERLAY" ]]; then echo "Missing $OVERLAY" >&2; exit 1; fi

echo "==> Applying LumineDroid cerro overlay to: $ROOT"

python3 - <<'PY'
import json, os, shutil, sys, hashlib, stat

patch_repo = os.environ["PATCH_REPO"]
root = os.environ["ROOT"]
manifest_path = os.path.join(patch_repo, "patch-manifest.json")
overlay_root = os.path.join(patch_repo, "overlay")

with open(manifest_path, "r", encoding="utf-8") as f:
    manifest = json.load(f)

excluded_bins = set(manifest.get("excluded_required_binaries", []))
required_bins = manifest.get("required_binaries", {})
includes = manifest.get("include", [])
deletes = manifest.get("delete", [])

def sha256_file(p: str) -> str:
    h = hashlib.sha256()
    with open(p, "rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()

required_missing = []
sha_mismatch = []
for rel in sorted(set(excluded_bins).union(set(required_bins.keys()))):
    target = os.path.join(root, rel)
    if not os.path.exists(target):
        required_missing.append(rel)
        continue
    exp = required_bins.get(rel, {}).get("sha256")
    if exp:
        got = sha256_file(target)
        if got != exp:
            sha_mismatch.append((rel, exp, got))

if required_missing or sha_mismatch:
    print("ERROR: missing required pre-downloaded binary(s) or sha256 mismatch.", file=sys.stderr)
    for r in required_missing:
        print(" - missing:", r, file=sys.stderr)
    for r, exp, got in sha_mismatch:
        print(" - sha256 mismatch:", r, file=sys.stderr)
        print("   expected:", exp, file=sys.stderr)
        print("   got     :", got, file=sys.stderr)
    print("These files are too large to ship in the patch repo; copy them locally first.", file=sys.stderr)
    sys.exit(1)

# Apply deletions first (avoid conflicts)
for rel in deletes:
    target = os.path.join(root, rel)
    if os.path.isdir(target):
        shutil.rmtree(target, ignore_errors=True)
    else:
        try:
            os.remove(target)
        except FileNotFoundError:
            pass

# Copy overlay files
for item in includes:
    rel = item["path"]
    src = os.path.join(overlay_root, rel)
    dst = os.path.join(root, rel)
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    shutil.copy2(src, dst)

    # Verify content hash for included items
    expected = item.get("sha256")
    if expected:
        got = sha256_file(dst)
        if got != expected:
            print(f"ERROR: sha256 mismatch for {rel}: expected {expected}, got {got}", file=sys.stderr)
            sys.exit(1)

print("==> Apply complete.")
PY
