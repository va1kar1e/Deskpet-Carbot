# DeskPets 1.91 APK: signal analysis

Target: `DeskPets2014_1.91_apkcombo.com.apk` (package
`com.deskpets.deskpetsapp2`, version 1.91). This is a static analysis of the
supplied APK; no dongle or toy was measured.

## What the APK emits

The Corona `assets/resource.car` script references `audio`, `loadSound`,
`stop`, and `play` next to the command assets. For Carbot, it references
`FIRECarbot1/2/3.WAV`, `BOOSTERCarbot1/2/3.WAV`, and
`LSRSCarbot1/2/3.WAV` in distinct playback blocks. The Carbot and CarbotFlip
folders hold 72 WAV files. They decode as mono, 44,100 Hz, 16-bit PCM.

Example Carbot channel 1 files:

| Command asset | Frames | Duration | SHA-256 prefix of WAV |
| --- | ---: | ---: | --- |
| `FIRECarbot1.WAV` | 3,519 | 79.80 ms | `f170b1bea6ce` |
| `FIRE2Carbot1.WAV` | 3,519 | 79.80 ms | `aa5edef4a063` |
| `BOOSTERCarbot1.WAV` | 3,519 | 79.80 ms | `5520477de84d` |
| `LSRFCarbot1.WAV` | 3,531 | 80.07 ms | `e6bdaf767a8c` |
| `LSRSCarbot1.WAV` | 3,519 | 79.80 ms | `65e6302b3af9` |
| `LFRFCarbot1.WAV` | 3,529 | 80.02 ms | `b2e501f3720e` |

`LFRF`, `LSRF`, and `LSRS` are named for left/right motor states: forward,
stop, and so forth. That interpretation is consistent with the supplied
original source and the rebuilt app's asset mapping.

The sampled audio starts with a near-full-scale sine wave with a 14-sample
period, about 3,150 Hz. In command-bearing regions, successive positive
zero-crossing gaps include 18, 25, and 29 samples rather than only 14. The
first PCM sample difference between Carbot channel 1 Fire and Boost occurs at
sample 1,284 (29.12 ms); Fire versus `LSRF` differs first at sample 1,326
(30.07 ms). The files therefore contain distinct timed audio waveforms, not
just names for one signal.

## IR boundary

The APK sends PCM audio to the headphone output. The external iDeskPet
transmitter converts that electrical signal into infrared light. The APK does
not include a measured IR carrier frequency, duty cycle, or optical mark/space
capture. In particular, the roughly 3.15 kHz **audio** cycle is not evidence
that the emitted **IR** carrier is 3.15 kHz. A working dongle and IR receiver
or oscilloscope are required to determine the optical protocol and build an
accurate Flipper `.ir` recording. No toy response was observed in that APK analysis.

## Flipper capture supplied later

`Carbot_Deskpet.ir` contains twelve named `raw` captures. Every entry requests
38,000 Hz carrier and 0.33 duty cycle for playback. Each frame begins with an
approximately 3,555 µs mark, followed by sixteen pairs of timings. A bit with
long space (~1,120 µs) and short mark (~657 µs) is denoted `1` below; short
space (~540 µs) and long mark (~1,242 µs) is denoted `0`. Each frame's first
eight bits form a byte; the final eight bits are its bitwise complement.

| Capture name | Data byte | Inverse byte | Frame count |
| --- | --- | --- | ---: |
| Forward | `A3` | `5C` | 1 |
| Backward | `45` | `BA` | 1 |
| Stop | `87` | `78` | 1 |
| Right | `85` | `7A` | 1 |
| Left | `E3` | `1C` | 1 |
| LeftB | `EB` | `14` | 1 |
| RightB | `9B` | `64` | 1 |
| LeftF | `97` | `68` | 1 |
| RightF | `AB` | `54` | 2 |
| Fire_1 | `B1` | `4E` | 1 |
| Fire_2 | `E6` | `19` | 1 |
| Boost | `ED` | `12` | 1 |

All 13 captured frames are 33 timings and approximately 32.1 ms long.
`RightF` contains two identical frames separated by a 147,883 µs space;
the other captures have one frame each. The twelve data bytes are distinct,
and all inverse bytes match exactly. These observations support an 8-bit
command plus inverse check byte. The command meanings came from the names in
the capture and have not been independently verified against toy motion.
The labels correspond to the twelve Carbot asset prefixes used by the
reconstructed Android app: Forward=`LFRF`, Backward=`LBRB`, Stop=`LSRS`,
Left=`LBRF`, Right=`LFRB`, LeftB=`LBRS`, RightB=`LSRB`, LeftF=`LFRS`,
RightF=`LSRF`, Fire_1=`FIRE`, Fire_2=`FIRE2`, Boost=`BOOSTER`.
This is a name-based match; the optical waveform was not compared directly
with the APK's electrical audio waveform.

Flipper captures and demodulates around 38 kHz. Therefore the `frequency` and
`duty_cycle` fields are replay settings in this file, not an independent
precision measurement of the light emitted by the original dongle. Flipper
replay has not been physically tested in this analysis.

Evidence: static inspection of the supplied APK (SHA-256
`e2e6099bf19cf2030dbc3d2eaa5c18be0b05901c45af296b03667fd16c6d74e7`),
REA package Evidence `ev_b397ef0775a6238276add7296bf5d82a71c122af173ab5a32e0c91f7ed1d67bb`,
ZIP member inventory, `resource.car` printable strings, and PCM measurements
from the APK WAV members.
