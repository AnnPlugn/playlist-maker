#!/usr/bin/env python3
"""Regenerate Kotlin from the reviewed source snapshot, without network access."""
import json
from pathlib import Path
root = Path(__file__).resolve().parents[1]
tracks = json.loads((root / 'catalog/tracks.json').read_text())['tracks']
assert len(tracks) == 200
assert len({t['id'] for t in tracks}) == 200
assert len({t['sourceId'] for t in tracks}) == 200
def quote(value):
    return json.dumps(value, ensure_ascii=False).replace('$', '\\$')
lines = []
for t in tracks:
    args = [str(t['id']) + 'L', quote(t['trackName']), quote(t['artistName']), str(t['trackTimeMillis']) + 'L']
    args += [quote(t[f]) for f in ('album', 'year', 'genre', 'previewUrl', 'artworkUrl', 'sourceUrl', 'artistGroup')]
    lines.append('    TrackDto(' + ','.join(args) + ')')
(root / 'app/src/main/java/ru/yandex/practicum/playlistmaker/data/RealCatalog.kt').write_text(
    'package ru.yandex.practicum.playlistmaker.data\n// Generated from catalog/tracks.json. Stable Apple IDs; original Beatles IDs retained.\ninternal fun realCatalog() = listOf(\n' + ',\n'.join(lines) + '\n)\n')
print(f'Generated {len(tracks)} tracks')
