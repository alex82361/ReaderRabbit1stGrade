# NC1 payload families — cracked grammar (agent5)

## Result

One grammar covers both families. It parses **100% of the 1,281 `NC1\x1a`
files** (Family A: 330 `ff`-start; Family B: 951 `01`-start) and reproduces
the header `unc` **exactly on all 1,281** (length-accounting check), with
all 844,977 token distances valid under the LZ77 match hypothesis.
Script: `nc1_decode.py` (`python3 nc1_decode.py` → verification;
`python3 nc1_decode.py <file>` → decode one file).

## Framing (confirmed)

`NC1\x1a` + u32le `unc` + u32le `comp` + u32le reserved(0), then exactly
`comp-16` stream bytes; trailing bytes are zero padding. `comp` must not
be used as `16+comp` file framing (369 files are shorter than that).

## Grammar

```
token = OP XX T chunk*
  OP >= 0x80, XX, T single bytes
  chunk = L <L bytes>, L < 0x80
  chunks repeat while the next byte is < 0x80; a byte >= 0x80
  starts the next token.
```

Family A: first byte `ff` is 1 literal prefix byte; tokens start at offset 1.
Family B: byte 0 (`01`) is a flag; bytes 1..10 are 10 literal prefix bytes
(the old "13-byte sub-header" is this prefix plus the first token header);
tokens start at offset 11 (byte `0x80`).

Length law (exact, 1281/1281):

```
unc == prefix_len + sum(T) + sum(chunk lengths)
```

The previous leads all fall out of this: `80 XX 04 YY` is just a token
whose first chunk length is `YY` (27/44 "matches" were the single-chunk
tokens; the rest had a second chunk); the `ff ff` / `00 00 04 00`
"separator" and the `80 01 05` "sub-controls" are ordinary tokens and
literal-chunk bytes inside the stream — there are no sections.

## Byte generation (hypothesis, not yet proven)

Token emits `T` copied bytes then its literal chunks, distance
`D = ((OP & 0x7f) << 8) | XX`. Every one of the 844,977 distances satisfies
`1 <= D <= current output position` in both families. However validity
does **not** discriminate match-first vs literal-first order, nor the
full 15-bit distance vs `XX`-only distance (both also pass 100%). So the
length/framing grammar is proven; the exact copy semantics still need a
ground-truth plaintext to pin down. `decode()` in the script implements
the match-first / 15-bit variant and reproduces `unc` on all files.

## Falsified earlier

- `ff`/`01` families as bitmaps (48x32, 32x48), delta, plain RLE of
  `80 XX`, sub-header as width/height/depth, `ff ff` as a section split,
  zlib/deflate/bz2/lzma — all ruled out; see agent2 report.
- Family A is not 330 distinct images: only 7 distinct trimmed streams
  (315 copies of the most common), all `unc=1536`.

## Verification

```
$ python3 nc1_decode.py
verified 1281/1281 files: unc reproduced exactly; families {'B': 951, 'A': 330}
```
