#!/usr/bin/env bash
# Publishes a signed Wamda Link build to updates/ on GitHub.
# The app's updater and the website both read updates/releases.json, so nothing needs a redeploy.
# Usage: tools/wamda-release.sh path/to/signed.apk 0.2.3   (then commit and push)
set -euo pipefail
APK=$1; V=$2
RAW=https://raw.githubusercontent.com/wamda0digital/wamda-link/main/updates
cd "$(dirname "$0")/.."
mkdir -p "updates/v$V"
cp "$APK" "updates/v$V/WamdaLink-$V.apk"
(cd "updates/v$V" && sha256sum "WamdaLink-$V.apk" > SHA256SUMS.txt)
cat > updates/releases.json <<JSON
[
  {
    "tag_name": "v$V",
    "name": "Wamda Link $V",
    "draft": false,
    "assets": [
      {"name": "WamdaLink-$V.apk", "browser_download_url": "$RAW/v$V/WamdaLink-$V.apk"},
      {"name": "SHA256SUMS.txt", "browser_download_url": "$RAW/v$V/SHA256SUMS.txt"}
    ]
  }
]
JSON
git add -f "updates/v$V" updates/releases.json
echo "Staged v$V. Commit and push to main to publish."
