"""Validate the user-supplied Flipper capture and embed its raw IR in a C header."""

from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT.parent / "Carbot_Deskpet.ir"
OUTPUT = ROOT / "carbot_signals.h"
EXPECTED = (
    "Forward", "Backward", "Stop", "Right", "Left", "LeftB", "RightB",
    "LeftF", "RightF", "Fire_1", "Fire_2", "Boost",
)

text = SOURCE.read_text(encoding="ascii")
if not text.startswith("Filetype: IR signals file\nVersion: 1\n"):
    raise ValueError("Not a Flipper IR signals file, version 1")

captures = {}
for section in re.split(r"\n# ?\n", text):
    fields = dict(line.split(": ", 1) for line in section.splitlines() if ": " in line)
    if "name" not in fields:
        continue
    name = fields["name"]
    if name in captures or name not in EXPECTED:
        raise ValueError(f"Unexpected or repeated command: {name}")
    if fields.get("type") != "raw" or fields.get("frequency") != "38000":
        raise ValueError(f"Unsupported capture format or frequency: {name}")
    if abs(float(fields.get("duty_cycle", "0")) - 0.33) > 0.00001:
        raise ValueError(f"Unsupported duty cycle: {name}")
    timings = [int(value) for value in fields["data"].split()]
    if not timings or len(timings) > 1024 or len(timings) % 2 != 1:
        raise ValueError(f"Invalid raw timings: {name}")
    captures[name] = timings

if set(captures) != set(EXPECTED):
    raise ValueError(f"Missing commands: {set(EXPECTED) - set(captures)}")

lines = [
    "/* Generated from ../Carbot_Deskpet.ir by tools/compile_capture.py. */",
    "#pragma once",
    "#include <stddef.h>",
    "#include <stdint.h>",
    "#define CARBOT_CARRIER_HZ 38000U",
    "#define CARBOT_DUTY_CYCLE 0.33f",
    "typedef struct { const char* name; const uint32_t* timings; uint32_t count; } CarbotCapture;",
]
for name in EXPECTED:
    ident = re.sub(r"[^A-Za-z0-9_]", "_", name)
    timings = captures[name]
    lines.append(f"static const uint32_t carbot_{ident}[] = {{")
    for index in range(0, len(timings), 8):
        lines.append("    " + ", ".join(f"{value}U" for value in timings[index:index + 8]) + ",")
    lines.append("};")
lines.append("static const CarbotCapture carbot_captures[] = {")
for name in EXPECTED:
    ident = re.sub(r"[^A-Za-z0-9_]", "_", name)
    lines.append(f'    {{"{name}", carbot_{ident}, sizeof(carbot_{ident}) / sizeof(carbot_{ident}[0])}},')
lines.append("};")
OUTPUT.write_text("\n".join(lines) + "\n", encoding="ascii")
print(f"Embedded {len(captures)} Carbot IR commands in {OUTPUT}")
