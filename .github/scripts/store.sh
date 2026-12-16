#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Package the adapter only. Test it against the exact upstream checkout a store build will use.
set -euo pipefail
stage=$(mktemp -d)
cp -R store/apps "$stage/"
rev=$(git rev-parse HEAD)
[[ "$rev" =~ ^[0-9a-f]{40}$ ]]
sed -i "s/branch = \"main\"/rev = \"$rev\"/" "$stage/apps/reader/Cargo.toml"
grep -Fq "rev = \"$rev\"" "$stage/apps/reader/Cargo.toml"
cp LICENSE "$stage/apps/reader/LICENSE.txt"
cp NOTICE.txt "$stage/apps/reader/"
# The store distributes only the watch app. Keep the shared MIT and Unicode terms.
notices=THIRD-PARTY-NOTICES.txt
awk -v RS='' '/^Additional components for Android and web\n/ { found = 1; exit }
              NR > 1 { print "" }
              { print }
              END { exit !found }' "$notices" > "$stage/apps/reader/$notices"
grep -Fxq 'UNICODE LICENSE V3' "$stage/apps/reader/$notices"
sed -i -e "s|/tree/main|/tree/$rev|g" -e "s|/blob/main/|/blob/$rev/|g" "$stage/apps/reader/store.md"
sed -i "s/^version = .*/version = \"$READER_BUILD_VERSION\"/" "$stage/apps/reader/store.toml"
tar -czf "out/fmc-reader-$READER_BUILD_VERSION-store.tar.gz" -C "$stage" apps

# Model the store's workspace. The loader linker script enforces the 128 KiB limit.
cat > "$stage/apps/Cargo.toml" <<'TOML'
[workspace]
resolver = "3"
members = ["reader"]
[workspace.package]
version = "0.1.0"
edition = "2024"
[profile.release]
panic = "abort"
opt-level = "s"
lto = true
codegen-units = 1
[profile.release.package.reader]
opt-level = "z"
[profile.release.package.fmc-reader]
opt-level = "z"
TOML

# Check the pinned Git dependency and the image limit with the normal checkout paths.
manifest="$stage/apps/Cargo.toml"
cargo metadata --manifest-path "$manifest" --format-version 1 | python -c '
import json, sys

reader = next(p for p in json.load(sys.stdin)["packages"] if p["name"] == "fmc-reader")
if not reader["source"].endswith("#" + sys.argv[1]):
    sys.exit("Unexpected Reader revision")
' "$rev"

build=(cargo build --manifest-path "$manifest" --locked --release -p reader)
"${build[@]}"
"${build[@]}" --features locale-ru
