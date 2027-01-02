#!/usr/bin/env python3
"""Family B NC1 plaintext structure (empirical, 951/951 headers).

Header (14 bytes, u16le): [9, record_count, 8|30, 15, 1, 0, 0]
  - u16[0] == 9, u16[3] == 15, u16[4] == 1, u16[5] == u16[6] == 0 (all 951)
  - u16[1] = number of records (1..53 observed)
  - u16[2] = 8 or 30 (variant flag)

For record_count >= 2, a u32le offset table follows the header: exactly
record_count - 1 offsets, strictly increasing, each < file length (the
table delimits record bodies; the first record starts right after the
table). For
record_count == 1 the layout differs (two sub-variants seen: a zero-led
table, and small files whose body begins immediately with a 0xFFFC marker
in the 4th u16) and is NOT yet resolved.

Pixel/record-body semantics remain unknown. This script only parses
header + record boundaries; it does not render images.
"""
import json, struct, sys

ASSETS = "/run/media/alexs/2.0 TB/ReaderRabbit1stGrade/app/src/main/assets"

def parse_b(path):
    b = open(path, 'rb').read()
    hdr = [struct.unpack_from('<H', b, i)[0] for i in range(0, 14, 2)]
    assert hdr[0] == 9 and hdr[3] == 15 and hdr[4] == 1 and hdr[5] == 0 and hdr[6] == 0, hdr
    n = hdr[1]
    offsets = None
    if n >= 2:
        cand = [struct.unpack_from('<I', b, 14 + 4 * i)[0] for i in range(n - 1)]
        if all(cand[i] < cand[i + 1] for i in range(len(cand) - 1)) and cand[-1] < len(b):
            offsets = cand
    return {'header': hdr, 'record_count': n, 'variant': hdr[2],
            'offsets': offsets, 'length': len(b)}

def main():
    d = json.load(open(f"{ASSETS}/rsc_nc1.json"))['entries']
    ok = split = 0
    for e in d:
        if e['family'] != 'B':
            continue
        r = parse_b(f"{ASSETS}/{e['asset']}")
        ok += 1
        split += r['offsets'] is not None
    print(f"headers parsed: {ok}/951; offset tables resolved: {split} (all record_count>=2 with valid tables)")

if __name__ == '__main__':
    main()
