#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Package the adapter only. Test it against the exact upstream checkout a store build will use.
set -euo pipefail
stage=$(mktemp -d)
cp -R store/apps store/scripts "$stage/"
rev=$(git rev-parse HEAD)
echo "$rev" > "$stage/apps/reader/reader.rev"
cp LICENSE "$stage/apps/reader/LICENSE.txt"
cp NOTICE.txt THIRD-PARTY-NOTICES.txt "$stage/apps/reader/"
sed -i -e "s|/tree/main|/tree/$rev|g" -e "s|/blob/main/|/blob/$rev/|g" "$stage/apps/reader/store.md"
sed -i "s/^version = .*/version = \"$READER_BUILD_VERSION\"/" "$stage/apps/reader/store.toml"
tar -czf "out/fmc-reader-$READER_BUILD_VERSION-store.tar.gz" -C "$stage" apps scripts

# Model the store's workspace. The loader linker script enforces the 128 KiB limit.
(cd "$stage" && bash scripts/fetch-reader)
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

# Match the native path rustc embeds in panic messages, including under Git Bash.
reader_path=$(cd "$stage/.sdk/fmc-reader" && pwd -P)
if command -v cygpath >/dev/null; then
    reader_path=$(cygpath -w "$reader_path")
fi

# Cargo inherits the watch target and linker flags from the current checkout.
build=(cargo build --manifest-path "$stage/apps/Cargo.toml" --release -p reader
       --config "target.thumbv7em-none-eabi.rustflags=['--remap-path-prefix=$reader_path=reader']")
"${build[@]}"
"${build[@]}" --features locale-ru
