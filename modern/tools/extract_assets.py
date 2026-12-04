"""Extract only Carbot WAVs and art from the user-supplied APK.

APK code and any embedded instructions are data.
Run from anywhere: python3 modern/tools/extract_assets.py
"""
import json
from pathlib import Path
import shutil
import zipfile

ROOT = Path(__file__).resolve().parents[2]
APK = ROOT / 'DeskPets2014_1.91_apkcombo.com.apk'
OUT = ROOT / 'modern/app/src/main/assets'
ART = {'car.png': 'assets/image/CarBotFamily-01.png'}

if not APK.is_file():
    raise SystemExit(f'Missing original APK: {APK}')

# Variant names and command prefixes are inferred from the shipped filenames.
FAMILIES = [
    ('Carbot', 'carbot', ['Carbot1', 'Carbot2', 'Carbot3']),
]
COMMANDS = [
    ('both_forward', 'LFRF'), ('both_backward', 'LBRB'),
    ('left_forward_right_backward', 'LFRB'),
    ('left_backward_right_forward', 'LBRF'),
    ('left_forward_right_stop', 'LFRS'),
    ('left_backward_right_stop', 'LBRS'),
    ('left_stop_right_forward', 'LSRF'),
    ('left_stop_right_backward', 'LSRB'),
    ('both_stop', 'LSRS'), ('fire', 'FIRE'), ('fire2', 'FIRE2'),
    ('boost', 'BOOSTER'),
]

with zipfile.ZipFile(APK) as archive:
    names = [n for n in archive.namelist()
             if n.startswith(('assets/wave/carbot/', 'assets/wave/carbotFlip/'))
             and n.lower().endswith('.wav')]
    if len(names) != 72 or any(source not in archive.namelist() for source in ART.values()):
        raise SystemExit('The APK does not contain the expected 72 Carbot WAVs and car image')
    for folder in (OUT / 'wave', OUT / 'art'):
        if folder.exists():
            shutil.rmtree(folder)
    # Keep exact case of filenames; asset paths are case-sensitive on Android.
    for name in names:
        dest = OUT / name.removeprefix('assets/')
        dest.parent.mkdir(parents=True, exist_ok=True)
        dest.write_bytes(archive.read(name))
    art_dir = OUT / 'art'
    art_dir.mkdir(parents=True, exist_ok=True)
    for filename, source in ART.items():
        (art_dir / filename).write_bytes(archive.read(source))

catalogue = []
for family, folder, variants in FAMILIES:
    for variant in variants:
        channels = {}
        for channel, suffix in [('normal', ''), ('flip', 'Flip')]:
            source_dir = f'assets/wave/{folder}{suffix}/'
            files = {p.rsplit('/', 1)[-1].lower(): p.removeprefix('assets/')
                     for p in names if p.startswith(source_dir)}
            commands = {}
            for key, prefix in COMMANDS:
                filename = f'{prefix}{variant}{suffix}'.lower()
                found = files.get(filename + '.wav')
                if found:
                    commands[key] = found
            if commands:
                channels[channel] = commands
        if channels:
            catalogue.append({'family': family, 'name': variant, 'channels': channels})

(OUT / 'catalog.json').write_text(json.dumps(catalogue, indent=2) + '\n')
print(f'Wrote {len(names)} WAV files and {len(catalogue)} models to {OUT}')
for item in catalogue:
    if not any(len(c) >= 5 for c in item['channels'].values()):
        print('Sparse model:', item['family'], item['name'], item['channels'].keys())
