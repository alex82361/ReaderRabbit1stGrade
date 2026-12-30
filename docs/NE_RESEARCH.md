# NE-DLL (.RSC) resource extraction — research result

## Verdict: extraction works; semantic decoding does not yet

Tools that parse Windows 3.1 NE images (found via PyPI/GitHub research):

- **`win16-ne-tools` (`ne16` CLI, pure Python, no deps)** — parses NE header,
  segments, imports/exports, resources; `ne16 resources --json` and
  `ne16 extract --raw` work on every Grade 1 `.RSC`.
- **`nefile` (PyPI 0.9.2)** — read-only NE header + resource table parsing;
  confirms the same structure.

## Evidence (this machine, this session)

- All **52/52 `.RSC` files parse**; **5,812 resources** total.
  Inventory: `work/ne_rsc_inventory.json` (per-file resource-type counts).
- Raw extraction of all 5,812 resources to `work/ne_extracted/` (107 MB),
  e.g. `calendar.rsc` → 626 files. Example: `ClubHouse.rsc` 139 resources,
  `musicomp.rsc` 111, `rhythm.rsc` 371, `personal.rsc` 18.
- Resource types are **custom, not standard Windows types**: `NAMETABLE` (1
  per file) + types **32513–32517**. Payload signatures seen:
  - type 32513 blobs start `NC1\x1a` (chunk/compressed payload, e.g.
    `calendar` type32513_16000: `4e 43 31 1a 06 5b 00 00 a8 06 …`).
  - `NAMETABLE` blobs contain repeated `?ASEQ` / `@ASEQ` entries
    (audio-sequence table, most likely).

## What this does NOT yet give

The custom 32513–32517 chunk format (sprite/bitmap/audio/script encoding,
palettes, hotspot rectangles) is **undocumented**. Raw blobs are extracted
but not decoded into PNG/WAV/script. Until that format is reverse-engineered
(header fields, compression, dimension/palette layout), rooms cannot be
ported faithfully — which is why the Android shell still marks all 52 RSC
rooms UNPORTED in `parity_report.md`.

## Reproduce

```bash
python3 -m venv work/nevenv
work/nevenv/bin/pip install nefile win16-ne-tools
work/nevenv/bin/ne16 resources --json iso_extract/rr1g/Data/calendar.rsc
work/nevenv/bin/ne16 extract iso_extract/rr1g/Data/calendar.rsc -o out --raw
```

## Changes in this round (Grade 1)

- **Added:** `docs/NE_RESEARCH.md` (this file); `work/ne_rsc_inventory.json`
  and `work/ne_extracted/` (local research artifacts, not committed —
  107 MB of raw blobs).
- **Fixed:** none in app code — research only; no gameplay claims changed.
- **Removed:** none.
- **Still unported:** all 52 `.RSC` rooms, semantic chunk decoding.
