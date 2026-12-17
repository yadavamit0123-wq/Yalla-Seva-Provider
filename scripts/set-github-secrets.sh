#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")/.."
if ! command -v gh >/dev/null 2>&1; then
  echo "GitHub CLI (gh) is not installed. Install it, run gh auth login, then run this script again."
  exit 1
fi
if [ ! -f keystore.properties ]; then
  echo "keystore.properties is missing."
  exit 1
fi
python3 - << 'PY'
import base64
import pathlib
import subprocess

props = {}
for line in pathlib.Path("keystore.properties").read_text().splitlines():
    if not line.strip() or line.strip().startswith("#") or "=" not in line:
        continue
    key, value = line.split("=", 1)
    props[key.strip()] = value.strip()

store = pathlib.Path(props["storeFile"])
encoded = base64.b64encode(store.read_bytes()).decode("ascii")

def put(name, value):
    subprocess.run(["gh", "secret", "set", name], input=value.encode(), check=True)

put("ANDROID_KEYSTORE_BASE64", encoded)
put("ANDROID_STORE_PASSWORD", props["storePassword"])
put("ANDROID_KEY_PASSWORD", props["keyPassword"])
put("ANDROID_KEY_ALIAS", props["keyAlias"])
print("Saved ANDROID_KEYSTORE_BASE64, ANDROID_STORE_PASSWORD, ANDROID_KEY_PASSWORD, ANDROID_KEY_ALIAS")
PY