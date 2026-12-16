# FMC Reader

Read UTF-8 text and Markdown on your watch. Use the crown or swipe to scroll.
Reader remembers your position and bookmarks for each document. Search with the
on-screen keyboard, follow local links and check off Markdown tasks.

Open Reader on the watch and transfer documents over Bluetooth from the
[Android app](https://github.com/lavafrai/fmc-reader/tree/main/app),
[reader.fmc.lavafrai.id](https://reader.fmc.lavafrai.id) or reader-cli. Reading works offline.

## Requirements

CMF Watch Pro 2 JX402 with firmware 1.0.0.73, the original sans32.font and a
loader with Direct Display, Memory, FILE and SDK 1.4 channel K support.
Reader uses firmware-specific calls for file access and CPU frequency control.

## Updates

GitHub and store builds named `reader` share the same watch slot and library.

If your old app is called `Reader` or `fmc-reader`, the installer uses a separate
slot, even if Companion offers an update. Export your documents before removing
the old app, then import them into `reader`. Bookmarks and reading positions stay
in the old slot. Forcing installation into that slot will erase its data.

## Privacy

Compare the code on both devices before allowing a connection. Approval grants the
client access to the entire library. The Bluetooth channel does not guarantee
confidentiality, and Reader stores documents on the watch without additional
encryption. Do not sync sensitive documents.

## License and source

FMC Reader and its store adapter are distributed under
[GNU GPL version 3](https://github.com/lavafrai/fmc-reader/blob/main/LICENSE).
The [source and build instructions](https://github.com/lavafrai/fmc-reader/tree/main)
include the [copyright notice](https://github.com/lavafrai/fmc-reader/blob/main/NOTICE.txt)
and [third-party notices](https://github.com/lavafrai/fmc-reader/blob/main/THIRD-PARTY-NOTICES.txt).
