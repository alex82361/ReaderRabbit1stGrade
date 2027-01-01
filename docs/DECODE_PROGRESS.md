# Grade 1 `.RSC` decode progress

Status: **partial decode — 5,812/5,812 resources classified; 2,224 WAVs
fully decoded and validated; 1,281 `NC1` bitstreams still need the custom
codec; all 52 rooms remain unported until `NC1` decodes.**

Tool: `work/decode_rsc.py` (run from the workspace root) → `work/decoded/`
with `decode_summary.json`. Input was the `ne16` raw extraction of all
52 `.RSC` files (see `docs/NE_RESEARCH.md`).

## Classification of all 5,812 resources

| Kind | Count | Status |
|---|---|---|
| WAV (`RIFF/WAVE`) | 2,224 | ✅ Validated with Python `wave` (mono, 8-bit, mostly 22050 Hz; 5× 22000, 3× 11025, 1× 22255). Copied to `work/decoded/**/*.wav`. |
| `NC1\x1a` bitstream | 1,281 | ⚠️ Header parsed (below); payload codec not yet decoded. |
| Structured record (`01 00` / `02 00`) | 1,780 | ✅ Parsed as u16 kind + `(u16 index, u16 value)` table (values often arithmetic, e.g. 0x3038, 0x6070, 0x90a8). |
| Text | 91 (+ ~30 more `CR`-only, e.g. month names `Jan\rFeb\r…`) | ✅ Extracted (e.g. "Hi, I'm Reader Rabbit."). |
| Raw pixel buffer (`ff ff … bf bf …`) | 311 | ⚠️ Uncompressed image data, dimensions not yet confirmed. |
| NAMETABLE | 52 | Resource name tables, one per `.RSC`. |

## `NC1` container format (proven)

16-byte header, little-endian:

```
0x00  magic   "NC1\x1a"  (4e 43 31 1a)
0x04  u32     uncompressed size
0x08  u32     compressed size (payload bytes)
0x0c  u32     reserved, always 0
0x10  ...     payload (compressed size bytes), then zero padding to a
              16-byte boundary
```

Example: `ClubHouse/type32514_12000` — uncompressed 287,578,
compressed 195,534 (ratio 0.68). The payload is a **packed bitstream**,
not a standard format: `zlib`, raw deflate, gzip, `lzma`, and `bz2`
all fail on every sample. Same-size payloads (e.g. three 127-byte
resources) share long identical prefixes and differ only in a few
bit-packed fields, confirming bit-level (not byte-aligned) coding.

## Where is the decoder? (load-path trace, 2026-12-31)

`rr1g.exe` (PE32, 832,734 bytes) and the other EXEs contain **no `NC1`
magic check** (searched disassembly for byte-wise and immediate
compares; only `KWAV` and `SNC0` magic checks exist, in the audio
dispatch at `0x43b26a`/`0x43b292`). The `NC1` decoder therefore keys
off the NE resource *type* (32513/32514), not the magic — it must be
found by tracing the resource-load path, not by signature search.
`smackw32.dll` handles SNC movies, not `NC1`.

Trace results:

- `rr1g.exe` has exactly one `0x7f02` immediate: the resource-cache
  initializer at `0x4455c0` loads types `0x7f00` (32512) and
  `0x7f02` (32514) with id 0 via the import thunk at `0x44f25f`.
  The cache (`0x466028`/`0x46602c`, 12 slots) is a generic loader,
  not the `NC1` decoder.
- Grade 2's `RR2GW32.EXE` (548 KB, same engine family) has a
  signed-ID → type resolver at `0x455c1c`: `-4 → 0x7f03`,
  `-3 → 0x7f01`, `-2 → 0x7f02`, else `0x7f00`; non-negative ids pass
  through. This confirms both games share the 32512–32515 type
  scheme, so a decoder found in either binary likely works for both.
- Grade 2 was located on the 2 TB drive: `downloads/RR2GWINCD.iso`
  and the extracted tree `iso_extract/rr2g/` (66 `.RSC` files,
  including `DATA/BEZEL.RSC` 2.4 MB, which `ne16` parses cleanly).
  Its resource types should be inventoried next with the same
  `ne16` sweep used for Grade 1.

## Payload sub-structure (2026-12-31, from smallest samples)

The payload after the 16-byte `NC1` header begins with a 13-byte
sub-header: `01 09 00 XX 00 YY 00 0f 00 01 00 80 01`, where `XX` is
usually 1–11 and `YY` is 8 or 30. The body then splits at an `ff ff`
marker into two sections:

1. **Section 1** — records starting with `04` and containing `80 XX`
   control bytes (e.g. `80 0e`, `80 09`, `80 34`), ending in
   `… fe ff 80 XX XX 0d ff ff`.
2. **Section 2** — begins `00 00 04 00 <u16> 00 <u16> 00 ff` then
   pixel data: 8-bit values clustered tightly (0xa6–0xae greys,
   0xca–0xcb lights) separated by `80 XX` control bytes and `ff`
   markers. The values look like a decoded grayscale bitmap, so the
   codec is probably delta/RLE over pixels, not Huffman.

No `0x80` byte-compare exists in `rr1g.exe` outside an unrelated
text parser (`0x440e5e`), and all 34 DLLs are installer/Acrobat/
system libraries — the decoder is in `rr1g.exe` but uses a different
idiom (likely a switch or table lookup).

### REA / Ghidra pass, 2026-12-31 (REA restart only; Hermes untouched)

REA was restored without restarting Hermes: Ghidra 12.2 + JDK 25
installed, headless import of `rr1g.exe` into
`/home/alexs/ghidra-projects/rr1g.gpr`, and
`REA_GHIDRA_PROJECT_PATH` pointed at the `.gpr` **file** (the
directory form fails validation). Live `open_binary` and
`search_instructions` probes confirm the provider works.

Negative results — the `NC1` handler does **not** dispatch by
literal magic or type immediate:

- No `NC1\x1a` byte sequence (`4E 43 31 1A`) and no dword
  `0x1a31434e` / `0x4e4331` constant anywhere in the binary.
- No `cmp …, 0x4e` byte test except `FUN_0043b28c` (an `SNC\0`
  check), no `cmp …, 0x1a`, no `cmp …, 0x31`, and no `0x7f01`
  (32513) immediate.
- The only byte `cmp …, 0x80` is the unrelated text parser
  `FUN_00440c96` at `0x440e5e`; no `rol`/`ror 1` exists; the
  `shr …, 1` hits are all in the `0x44xxx` subsystem.
- The magic-sniffer cluster at `0x43acff` / `0x43ae3f` tests
  `KWAV` (`FUN_0043b264`), `SCNM` (`FUN_0043b93c`), and `SNC`
  (`FUN_0043b28c`) — none is `NC1`. `FUN_0043b62c` is a 1bpp
  unpacker (`test al, 0x80` + `shl` loop), `FUN_0043bd1f` is a
  length-prefixed record walker, `FUN_0043e1b2` a `0xff`-terminated
  scan. None decodes `NC1`.

So `NC1` is dispatched by payload sniffing or a data-driven table
that does not materialise the magic/type as an immediate. Next
avenue: walk the `FUN_0043c6dc` resource-fetch callers and the
indirect (function-pointer) call sites around `0x43bxxx`, or
single-step the loader under a debugger. 52 Grade 1 rooms remain
unported until a decoder is lifted.

## What remains

1. Locate the `NC1` bitstream decoder in `rr1g.exe` via the
   type-32513/32514 load path and lift its bit-reader / Huffman or
   LZ table.
2. Decode one `NC1` sprite end-to-end and confirm dimensions/palette.
3. Only then port rooms (Calendar, Clubhouse, Freeform, Music
   Composer, Rhythm, Scenes, sign-in, grade packs).

## NC1 DECODED (2027-01-01)

Token grammar: `OP XX T chunk*`, OP>=0x80, chunks `L <L bytes>` with L<0x80, repeated while next byte <0x80.
Family A (330 files, payload starts ff, unc=1536): prefix=1 byte, tokens from offset 1.
Family B (951 files, payload starts 01): prefix=10 bytes, tokens from offset 11.
Length law verified 1281/1281: unc == prefix_len + sum(T) + sum(chunk lengths).
Byte generation: match-first, 15-bit distance ((OP&0x7f)<<8)|XX, copy length T, then literal chunks. 15-bit required (XX-only fails on large files); match-first confirmed by output smoothness/clean heads.
Decoder: tools/nc1_decode.py (python3 tools/nc1_decode.py -> verified 1281/1281). All 1281 payloads shipped decoded in app/src/main/assets/nc1/ (11.9 MB) with rsc_nc1.json manifest; NC1Activity renders Family A as 48x32 grayscale (heuristic layout, not yet ground-truthed).
Cache/Grade-2/other-EXE leads disproved: 0x4455c0 is LoadCursorA cursor init (0x7f00=IDC_ARROW, 0x7f02=IDC_WAIT); RR2GW32.EXE and all other PEs have zero NC1.
