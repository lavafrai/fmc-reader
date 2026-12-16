# FMC Reader

[![GitHub Releases][release-badge]][release-url] [![GPL-3.0-only license][license-badge]](LICENSE)

An offline reader for CMF Watch Pro 2. Send a book, your lecture notes, or a shopping list to your watch and leave your phone.

<p>
  <img src=".github/screenshots/01-library.png" width="24%" alt="Document library showing reading progress">
  <img src=".github/screenshots/02-markdown.png" width="24%" alt="Travel guide with Markdown formatting">
  <img src=".github/screenshots/03-search.png" width="24%" alt="Search result highlighted in the text">
  <img src=".github/screenshots/04-checklist.png" width="24%" alt="Packing list with two items checked off">
</p>

## Features

- Read plain text and Markdown files. Turn the crown to scroll.
- Follow links to headings and other documents. Read formatted lists, quotes, and code blocks.
- Check off tasks on your watch.
- Search a document using the on-screen keyboard.
- Set the font size and add bookmarks for each document. Reader remembers where you left off.
- Edit documents on phone or in your browser and sync them over Bluetooth.

## Installation

You need a **CMF Watch Pro 2 (JX402)** running firmware **1.0.0.73** and a compatible [CMF Watch SDK][sdk-url] loader with support for Direct Display, Memory, FILE, and channel K (SDK 1.4).

1. Download a `.wp2app` file from [GitHub Releases][release-url]. For the Russian interface, choose the file with `-ru-` in its name.
2. Install the package with the SDK’s `wp2apps` tool. Open **reader** under **Custom Apps** on your watch.
3. Connect from the Android app or [reader.fmc.lavafrai.id](https://reader.fmc.lavafrai.id). Check that the codes match on both screens before approving the connection. The web app requires Web Bluetooth to connect.
4. Create a document or import a UTF-8 file, then save it to your watch.

The connected device can access your entire library. Reader stores documents on the watch without additional encryption.

## Build

Install [Rust](https://rustup.rs/), [just](https://github.com/casey/just), and [uv](https://docs.astral.sh/uv/). Run these commands from the repository root.

```sh
just setup
just build --haptic
```

The English build is saved to `target/fmc-reader-haptic.wp2app`. Add `--ru` for Russian or omit `--haptic` to disable keyboard vibration.

## Links

- [Android app](app/README.md)
- [reader.fmc.lavafrai.id](https://reader.fmc.lavafrai.id)
- [Manage your library from a computer](crates/reader-cli/README.md)
- [Report a bug or request a feature](https://github.com/lavafrai/fmc-reader/issues)
- [Developer’s website](https://lavafrai.ru/)

[GPLv3 license](LICENSE)

[release-url]: https://github.com/lavafrai/fmc-reader/releases
[release-badge]: https://img.shields.io/badge/GitHub-Releases-2ea44f?logo=github&logoColor=white&labelColor=444D56
[license-badge]: https://img.shields.io/badge/license-GPL--3.0--only-blue
[sdk-url]: https://github.com/fmctools/cmf-watch-sdk
