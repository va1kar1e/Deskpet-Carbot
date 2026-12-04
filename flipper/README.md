# DeskPets Remote for Flipper Zero

Experimental infrared remote for a Desk Pets Carbot. The old Android app plays audio
through a 3.5 mm IR transmitter. This Flipper app sends the **captured infrared**
from [`../Carbot_Deskpet.ir`](../Carbot_Deskpet.ir), embedded in the FAP. The
`.ir` file is not needed on Flipper's SD card. Signal analysis is in
[`../IR_ANALYSIS.md`](../IR_ANALYSIS.md).

## Files

- `deskpets_remote.c` and `application.fam`: source code.
- `carbot_signals.h`: embedded raw timings generated from the supplied capture.
- `tools/compile_capture.py`: validates and regenerates that header.
- `dist/deskpets_remote.fap`: ready-built app included in Git. Built with official
  firmware SDK 1.5.1 for f7, API 88.2. Other firmware APIs may require rebuilding.

## Install

If you have the local archive `dist/Carbot-Flipper-SD.zip`, it contains both correct
microSD paths. **Extract the ZIP to the root of the microSD card; copying the
ZIP itself will not make the app or remote appear.** It contains:

```text
apps/Infrared/deskpets_remote.fap
infrared/Carbot_Deskpet.ir
```

Copy the included `dist/deskpets_remote.fap` to `SD Card/apps/Infrared/` on Flipper using
qFlipper's File Manager. Launch **Apps → Infrared → Carbot Remote**. Point the
Flipper's IR LEDs at the car. The FAP contains all 12 raw captures; its gamepad
uses the eight primary commands. The four individual wheel commands (`LeftF`,
`LeftB`, `RightF`, `RightB`) remain accessible by copying the original `.ir`
file to `SD Card/infrared/` and opening **Infrared → Saved Remotes →
Carbot_Deskpet**. The `.fap` is not listed under Saved Remotes and the `.ir`
is not listed under Apps.

## Controls

| Flipper key | Action |
| --- | --- |
| Hold Up / Down | Forward / backward; release sends Stop |
| Hold Left / Right | Turn; release sends Stop |
| Short OK | Fire |
| Long OK | Fire 2 |
| Short Back | Boost |
| Long Back | Exit |

The bottom line reports `sent` when a captured signal is transmitted. This
does not confirm toy response. Android playback through the original dongle
was confirmed by the user; Flipper replay still needs a physical test.

The file specifies 38 kHz and 33% duty cycle for replay. Flipper's receiver
demodulates around 38 kHz, so these fields are not a precision measurement of
the original transmitter's optical carrier or duty cycle.

## Build

Run `python3 tools/compile_capture.py` after changing the source `.ir` file.
Install [uFBT](https://github.com/flipperdevices/flipperzero-ufbt) and run
`ufbt` in this directory. The included `.fap` was built with the official
release SDK 1.5.1. Source format follows the official
[Flipper IR file format](https://github.com/flipperdevices/flipperzero-firmware/blob/dev/documentation/file_formats/InfraredFileFormats.md).
