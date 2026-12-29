# NEMESIS recording source

The source manifest pins 34 PCM recordings from `xwtk/hmg_nemesis`, commit
`ce60530efca9932f4474a25fb742fce80cfedd1d`, under its GNU AGPL 3.0 license.
These are external recording data, with a separate license from the REVIA program. No NEMESIS Java implementation is incorporated in the application.

`python3 scripts/prepare_nemesis_audio.py --out /absolute/output/pack` verifies
every upstream Git blob and uses ffmpeg to downmix/resample the 44.1 kHz stereo
recordings to 11.025 kHz mono. It retains the license, exact source paths, Git
hashes and conversion hashes. Original PCM remains beside the converted pack.

REVIA 1.0.0 through 1.3.0 fetch the [separate sound pack](https://github.com/reikop/revia/releases/tag/v1.19.6)
from the fixed asset tag `v1.19.6`. Reserve this tag for recordings. Keep it
marked as a pre-release so installers and OTA continue to find the latest app.
The pinned file is `vn-engine-nemesis-v1.zip` (2,063,281 bytes, SHA-256
`1854f5eb175a274b55133362caab8f504fa5a102b2ef25fc32dadb18664ff7d4`), carrying
`LICENSE-AGPL-3.0.txt` and `SOURCE.json`. The dashboard downloads it only when
the driver taps **설정 → 사운드 → 음원팩 받기**, over the same GitHub path as app
updates, accepts only those pinned bytes and unpacks the known file names into its
private `files/engine-packs/nemesis-v1/` directory. The app verifies each selected PCM file's SHA-256 before playing it;
missing or corrupt recordings never fall back to a generated sound.

The six profiles are GT FUSION V8, V8, Honda 3.2 V6, BAC Mono, Ferrari 458 and
BMW M1 Procar. The player's pitch follows this car's measured RPM; the NEMESIS EV
virtual gearbox and vehicle/control code are not included.

## Reproduction and verification

Use the original PCM and license files in `pack-originals/` from the accompanying
source archive, or let the preparation script download and check them. Run from
the source root with Python 3 and FFmpeg. Use a fresh destination. The ZIP writer
checks the complete pinned archive hash before saving.

```sh
python3 scripts/prepare_nemesis_audio.py --out pack --archive vn-engine-nemesis-v1.zip
```

The main REVIA repository also provides an opt-in download check for JDK 17
and curl. Point `CLASSES` at the dashboard build's `classes` directory.
This uses the release client's URL, redirect and byte-range checks, verifies
the pinned size and SHA-256 and opens all six profiles in temporary storage.
The host's network replaces the vehicle's Bluetooth connection for this test.

```sh
mkdir -p build/check-engine
javac -cp "$CLASSES" -d build/check-engine pan/tests/EnginePackCheck.java
java -cp "build/check-engine:$CLASSES" io.reikop.revia.dashboard.EnginePackCheck \
  "$(command -v curl)" third_party/vnnet/ca.crt
```
