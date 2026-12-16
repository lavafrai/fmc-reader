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
cp NOTICE.txt THIRD-PARTY-NOTICES.txt "$stage/apps/reader/"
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

# Resolve the same Git dependency as the store. Shorten paths in panic messages
# using Cargo's actual checkout, including on Windows.
manifest="$stage/apps/Cargo.toml"
flags=$(cargo metadata --manifest-path "$manifest" --format-version 1 | python -c '
import json, sys
from pathlib import Path

reader = next(p for p in json.load(sys.stdin)["packages"] if p["name"] == "fmc-reader")
if not reader["source"].endswith("#" + sys.argv[1]):
    sys.exit("Unexpected Reader revision")
root = Path(reader["manifest_path"]).parent
print(json.dumps([f"--remap-path-prefix={root}=reader"]))
' "$rev")
build=(cargo build --manifest-path "$manifest" --locked --release -p reader
       --config "target.thumbv7em-none-eabi.rustflags=$flags")
"${build[@]}"
"${build[@]}" --features locale-ru
