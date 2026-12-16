# reader-cli

Manage your [FMC Reader](../../README.md) library over Bluetooth from the command line.

## Build

Install the build tools and run `just cli` from the repository root. The executable is in `target/<host-triple>/release/`.
Add that directory to your `PATH` or run `.\reader-cli.exe` (PowerShell) or `./reader-cli` (macOS) from there.

## Send a document

Open the Reader library on your watch and keep it open during the transfer. Send a UTF-8 file from your computer.

```sh
reader-cli put packing.md --title "Packing List"
```

Check that the six-digit codes match, then approve the connection on your watch. New `.md` and `.markdown` files open in Markdown mode.

If several watches are nearby, run `reader-cli scan` and add `--device ID` to your command.

## Manage your library

Run `reader-cli list`. Replace `1` and `HASH` below with the document ID and hash from the first two columns.

| Action | Command |
| --- | --- |
| Download a copy with your checkmarks | `reader-cli get 1 -o copy.md` |
| Save edits if the document is unchanged on the watch | `reader-cli update 1 copy.md --if-hash HASH` |
| Rename a document | `reader-cli rename 1 "Weekend Trip"` |
| Verify a document | `reader-cli verify 1` |
| Cancel an unfinished upload | `reader-cli abort` |
| Delete a document | `reader-cli delete 1 --if-hash HASH` |

If you checked off tasks on the watch, run `reader-cli update 1 copy.md --materialize` **before editing the downloaded copy**. This saves the checkmarks in the Markdown file on the watch. Run `reader-cli list` again to get the new hash.

Run `reader-cli --help` for all commands or `reader-cli update --help` for update options.

## Recovery

- **Interrupted transfer** — Repeat the same command with the same file.
- **`+unavailable`** — Restart Reader and run `reader-cli list` again.
- **`+damaged`** — Run `reader-cli get 1 --base -o original.md` to save the original without checkbox edits. Verify the copy before running the `discard-damaged-edits` command printed by the CLI. This permanently deletes the damaged edits.
