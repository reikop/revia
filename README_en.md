<h1 align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/images/revia-dark.svg">
    <img src="docs/images/revia-light.svg" alt="REVIA" width="336">
  </picture>
</h1>
<p align="center"><strong>An app for Hyundai and Kia factory Gen5 navigation systems</strong><br>
<a href="https://reikop.github.io/revia/?lang=en">Browse 21 screens</a> · <a href="https://reikop.github.io/revia/?lang=en#support">Find your navigation model</a> · <a href="INSTALL.md#english">Compatibility</a> · <a href="README.md">한국어</a></p>

REVIA displays driving data and music on the factory navigation screen. Open the screen list to choose a view, then use **Settings → Screens** to arrange your favourites. **REVIA My Apps** provides shortcuts, EQ and brightness controls.

**[REVIA 1.4.3 release notes](docs/releases/v1.4.3.md)** · [Latest stable release](https://github.com/reikop/revia/releases/latest) · [Install or remove](INSTALL.md#english) · [USB and OTA](docs/USB_UPDATE.md#english) · [1.4.3 source ZIP](https://github.com/reikop/revia/archive/refs/tags/v1.4.3.zip)

**First installation**　[Windows](https://github.com/reikop/revia/releases/download/v1.4.3/revia-installer-windows.zip) · [macOS](https://github.com/reikop/revia/releases/download/v1.4.3/revia-installer-mac.zip) · [Linux](https://github.com/reikop/revia/releases/download/v1.4.3/revia-installer-linux.zip) · [Android](https://github.com/reikop/revia/releases/download/v1.4.3/revia-installer-android.apk)

This guide covers **1.4.3**. Check the [published version](https://github.com/reikop/revia/releases/latest) before downloading. One installer includes both car apps. **In-car validation of 1.4.3 is pending.** Compatible non-JSN D-Audio Plus units store raw signals locally from first launch. Upload requires confirmation. [Pause or delete samples](docs/VEHICLE_DATA.md#english)

### First time installing?

Check your full model in the [installation guide](docs/SUPPORT.md#english). For Mobis units with USB debugging, follow the [installer instructions](INSTALL.md#english). **61 Korean LG models** have separate service and permission requirements. **The 16 LG SD test images and SD tools are refreshed automatically with the current two apps on every release.** The current images contain 1.4.3. An LG unit still on 1.3.0 cannot move to 1.4.3 over USB or OTA directly; install a current test image once or install both apps together. [LG feature requirements](docs/compatibility/koecn-features.md#english)

[Engineering mode by model](docs/ENGINEERING.md) · [Veloster N tap diagram and SEND sequence](https://reikop.github.io/revia/?lang=en#engineering) · [Connection checks and removal](INSTALL.md#english)

| Dashboard menu | REVIA My Apps |
| --- | --- |
| ![Dashboard menu and vehicle data](docs/images/screens-en.png) | ![My Apps](docs/images/my-apps-en.png) |

### LG SD card creator preview

The SD card creator is in development. Select a head unit to see the estimated download size. **After you confirm, the tool downloads only the selected image.** Test files range from about 0.94 to 1.81 GB, with 1.81 GB shown for the Sorento UM UVO below.

![LG SD card creator showing one image of about 1.81 GB for the selected Sorento UM UVO head unit](docs/images/lg-sd-picker-en.png)

## Supported vehicles

[Search by vehicle or model](https://reikop.github.io/revia/?lang=en#support) · [Supported vehicles and installation routes](docs/SUPPORT.md#english) · [Signal support by model](docs/GEN5_MODELS.md) · [How detection works](docs/GPS.md#english)

REVIA 1.4.3 identifies **110 Korean Gen5 head units across 30 vehicle families**. With the Santa Fe TM trial, 90 models have at least one linked reading. Signals vary by head unit even within a single family. Check the exact model under **Settings → SW Info/Update**.

<!-- gen5:start -->
| Head unit | Models | Hyundai | Kia |
| --- | ---: | --- | --- |
| Standard | 83 | i30, i40, Grand Starex, Grandeur, Maxcruz, Venue, Veloster, Santa Fe, Sonata, Avante, IONIQ, Accent, Kona, Tucson | K3, K5, K7, Niro, Ray, Morning, Mohave, Stonic, Stinger, Sportage, Sorento, Carnival |
| Economy | 22 | Grand Starex, Avante, IONIQ | K3, K5, K7, Niro, Morning, Stonic, Sportage, Soul, Carnival, Carens |
| Premium | 5 | NEXO | K9 |
<!-- gen5:end -->

**1.4.0** adds 22 Economy and 5 Premium models. Model selection affects labels only. Installation requires API 17 and compatible factory services. Premium P5 on K9 and NEXO and Wide Gen5 (Gen5W) are unsupported. [Signal trials](docs/SIGNALS.md)

[![First installation methods and RPM support for the Standard Mobis and Economy LG units on the Avante AD](docs/images/model-compare-en.png)](https://reikop.github.io/revia/?lang=en&compare=ADAS.S5AMN.KR,ADAS.S5ALN.KR#support)

Open the image to compare the two Avante AD variants. The **Unit maker** filter distinguishes Mobis and LG. The table shows a PC or phone installer for Mobis and a test SD card for LG. [Compare three Grandeur IG Hybrid variants](https://reikop.github.io/revia/?lang=en&compare=IGAH.S5AMC.KR,IGBH.S5AMC.KR,IGAH.S5AMN.KR#support)

### Auto gauges

On compatible non-JSN D-Audio Plus units, open **Overview** to see the readings currently available. If no signals arrive, open **GPS dash** for speed and distance. The app remembers your startup screen and any explicit choice to disable the dashboard.

| Live readings | After signal loss |
| --- | --- |
| ![15 valid readings](docs/images/auto-gauges-en.png) | ![Waiting for signals with a GPS shortcut](docs/images/auto-wait-en.png) |

Screenshots use simulated inputs on an 800×480 emulator. Without a product profile, the app checks for a repeated, unique match among 12 reference layouts. Three layouts support additional gauges such as speed and tyre pressure. The other nine support engine speed, coolant temperature and voltage estimates. [Detection limits](docs/VEHICLE_DATA.md#trial-en)

**Santa Fe TM in 1.4.1**　Two `tm_kr` reports were replayed for trial gauges covering battery voltage and SOC, speed, RPM, coolant, accelerator position and oil temperature. Only the battery readings were frequent. Oil temperature appeared in one report and steering angle remains unconfirmed. **Gauges work without submitting a report.** [Trial limits and sampling](docs/VEHICLE_DATA.md#tm-en)

![Seven simulated Santa Fe TM gauges in the emulator](docs/images/tm-gauges-en.png)

This **Overview → Auto gauges** example uses simulated data. In the car, only valid, recent readings appear. When signals arrive together, 1.4.1 gives priority to fields recorded less recently. Existing reports need no resubmission.

### REVIA GPS 0.1.4 and automatic identification

REVIA 1.4.3 shows the car and head unit maker separately under **Settings → Info**. It uses the LG vehicle code when available. A shared board name alone leaves the vehicle unknown. Open **Vehicle data → GPS dash** to choose between matching models, such as the two i30 PD variants. Choices affect display only. [Identify a unit from a PC](docs/GPS.md#english)

[Download the standalone GPS 0.1.4 trial](https://github.com/reikop/revia/releases/download/v1.4.3/REVIA-GPS-API17.apk). Use it only on units that allow app installation and launch. It requests location access only. This APK is separate from the installers and USB/OTA packages.

| Recorded Veloster N device fields | Simulated Kia K5 and LG device fields |
| --- | --- |
| ![Emulator identifying a Veloster N and Mobis](docs/images/gps-jsn-en.png) | ![Emulator identifying a Kia K5 and LG](docs/images/gps-en.png) |

Both images show simulated GPS on an emulator.

### Signal support by Android product

The product names for JS, AD PE, TL FL and QX are provisional. The catalogue above serves a different purpose from this signal table.

<!-- vehicles:start -->
**REVIA in-car verifications · 0**

| Vehicle | Product | Head unit maker | First install | Status |
| --- | --- | --- | --- | --- |
| Hyundai Veloster N (JSN) | `jsn_kr` | Mobis | PC or phone installer | In development |
| Hyundai i30 (PD) | `pd_kr` | Mobis | PC or phone installer | In development |
| Hyundai Veloster 2018 (JS) | `js_kr` | Mobis | PC or phone installer | In development · Product unconfirmed |
| Hyundai Avante 2019 (AD PE) | `adpe_kr` | Mobis | PC or phone installer | In development · Product unconfirmed |
| Hyundai Tucson 2018 (TL FL) | `tlfl_kr` | Mobis | PC or phone installer | In development · Product unconfirmed |
| Hyundai Venue (QX) | `qx_kr` | Mobis | PC or phone installer | In development · Product unconfirmed |
| Hyundai Santa Fe TM | `tm_kr` | Mobis | PC or phone installer | In development |
| Kia All New K7 Economy | `koecn` | LG | SD card (test) | In development |
| Kia K7 Economy (2017) | `koecn` | LG | SD card (test) | In development |
| Kia K7 Standard (2019, non-UVO) | `koecn` | LG | SD card (test) | In development |
| Kia K7 Standard UVO (2019) | `koecn` | LG | SD card (test) | In development |
| Kia All New K7 Hybrid (non-UVO) | `koecn` | LG | SD card (test) | In development |
| Kia All New K7 Hybrid UVO | `koecn` | LG | SD card (test) | In development |
| Kia K7 Hybrid 2018 (non-UVO) | `koecn` | LG | SD card (test) | In development |
| Kia K7 Hybrid 2018 UVO | `koecn` | LG | SD card (test) | In development |
| Kia Sorento UM (Korea, non-UVO) | `koecn` | LG | SD card (test) | In development |
| Kia Sorento UM (Korea, UVO) | `koecn` | LG | SD card (test) | In development |
| Hyundai Grand Starex TQ Economy | `koecn` | LG | SD card (test) | In development |
| Hyundai Avante AD Economy | `koecn` | LG | SD card (test) | In development |
| Hyundai IONIQ Hybrid Economy | `koecn` | LG | SD card (test) | In development |
| Kia K3 YD Economy | `koecn` | LG | SD card (test) | In development |
| Kia K5 JF Economy (2015, 2017, 2018) | `koecn` | LG | SD card (test) | In development |
| Kia K5 Hybrid Economy (2016, 2018) | `koecn` | LG | SD card (test) | In development |
| Kia Niro Hybrid Economy | `koecn` | LG | SD card (test) | In development |
| Kia Morning JA Economy (2017) | `koecn` | LG | SD card (test) | In development |
| Kia Stonic YB Economy | `koecn` | LG | SD card (test) | In development |
| Kia Stinger CK Standard (non-UVO) | `koecn` | LG | SD card (test) | In development |
| Kia Stinger CK Standard UVO | `koecn` | LG | SD card (test) | In development |
| Kia Sportage QL Economy (2015, 2017) | `koecn` | LG | SD card (test) | In development |
| Kia Soul PS Economy | `koecn` | LG | SD card (test) | In development |
| Kia Carnival YP Economy (2017, 2018) | `koecn` | LG | SD card (test) | In development |
| Kia Carens RP Economy | `koecn` | LG | SD card (test) | In development |
| Kia All New K3 BD Standard (non-UVO) | `koecn` | LG | SD card (test) | In development |
| Kia All New K3 BD Standard UVO | `koecn` | LG | SD card (test) | In development |
| Kia All New K3 BD 2019 Standard UVO | `koecn` | LG | SD card (test) | In development |
| Kia The New K5 JF 2018 Standard UVO | `koecn` | LG | SD card (test) | In development |
| Kia The New K5 Hybrid 2018 Standard UVO | `koecn` | LG | SD card (test) | In development |
| Kia Niro Hybrid 2019 Standard (non-UVO) | `koecn` | LG | SD card (test) | In development |
| Kia Niro Hybrid 2019 Standard UVO | `koecn` | LG | SD card (test) | In development |
| Kia Niro Plug-in Hybrid 2019 Standard UVO | `koecn` | LG | SD card (test) | In development |
| Kia Niro Electric Standard UVO | `koecn` | LG | SD card (test) | In development |
| Kia The New Ray TAM Standard (non-UVO) | `koecn` | LG | SD card (test) | In development |
| Kia Morning JA 2019 Standard (non-UVO) | `koecn` | LG | SD card (test) | In development |
| Kia Morning JA 2019 Standard UVO | `koecn` | LG | SD card (test) | In development |
| Kia Mohave HM 2019 Standard UVO | `koecn` | LG | SD card (test) | In development |
| Kia Stonic YB 2019 Standard (non-UVO) | `koecn` | LG | SD card (test) | In development |
| Kia Stonic YB 2020 Standard UVO | `koecn` | LG | SD card (test) | In development |
| Kia Sportage QL 2017 Standard (non-UVO) | `koecn` | LG | SD card (test) | In development |
| Kia Sportage QL 2017 Standard UVO | `koecn` | LG | SD card (test) | In development |
| Kia Sportage QL Facelift Standard UVO | `koecn` | LG | SD card (test) | In development |
| Kia Sportage QL 2020 Standard UVO | `koecn` | LG | SD card (test) | In development |
| Kia The New Carnival YP Standard UVO | `koecn` | LG | SD card (test) | In development |
<!-- vehicles:end -->

The i30 PD tests used a public drive recording. JS, AD PE, TL FL and QX used simulated inputs. On-device readings depend on the model year, equipment and actual signal format. [Trial scope and limitations](docs/VEHICLE_DATA.md#trial-en)

**Updating**　[USB and OTA](docs/USB_UPDATE.md#english) require both apps at 1.0.0 or later on Korean Veloster N, 1.1.0 or later on the five additional products, or 1.2.0 or later on other compatible D-Audio Plus units. LG updates require both apps at 1.4.0 or later and a signed LG target. [Requirements](INSTALL.md#english) · [Maintaining this list](docs/VEHICLE_DATA.md#vehicle-list)

### Phone connection in 1.4.3

**Retry** keeps the phone connected while the head unit acquires an IP address. Allow up to six seconds for the interface and another 18 seconds for the address. If tethering keeps dropping on a previous version, use the [USB update](docs/USB_UPDATE.md#english).

![Phone connection waiting for an IP address with simulated input in the emulator](docs/images/pan-dhcp-en.png)

### Test vehicle signals

**New in 1.4.0** · The Grandeur IG Hybrid Bluelink models `IGAH.S5AMC.KR` and `IGBH.S5AMC.KR` share the **Grandeur · HEV** option. For speed, choose **Engine controller · EMS11**. The path for `IGAH.S5AMN.KR` remains unconfirmed.

We recommend keeping your navigation firmware up to date.

While parked, open **Vehicle data → Test signals** on compatible D-Audio Plus units. Select the exact market and head unit from the [trial table for 11 Korean and 5 export models](docs/SIGNALS.md). **Signal details** pairs each live reading with its address. Of 41 configurations grouped into 30 choices, 40 have a C7 speed input to try. Manual selections take precedence over automatic detection. [Instructions](docs/VEHICLE_DATA.md#english) · [Compare models](https://reikop.github.io/revia/?lang=en#support)

![Tucson TL signal details with synthetic data](docs/images/gen5-details-en.png)

**[61 Korean LG head units](docs/compatibility/koecn.md#english)** have reviewed paths for speed, ignition and selector position. The app now handles longer Sorento UM status replies. RPM is a raw code on 37 Standard units and unconfirmed on two Niro EV and 22 Economy units. Leave export C7 profiles unselected on Korean LG units. In-car reception is unverified.

Under **LG vehicle signals → Phone connection**, enable or restore the factory PAN service where Android grants permission. You can change fonts within the dashboard and open available factory settings from My Apps. [Feature limits](docs/compatibility/koecn-features.md#english)

Drive measurements continue with fresh signals while only the floating window is visible. This release also improves Korean and English in the phone web app and installers. [Usage statistics](docs/USAGE.md) are off by default and can be enabled or disabled in Settings.

### Don’t see your car?

To support a new model, we need samples to identify signals such as speed and RPM. We’ll analyze the data you send and work to get the dashboard running properly in your vehicle as soon as possible.

1. On compatible D-Audio Plus units other than `jsn_kr`, local collection starts when **My Apps or REVIA first opens after installation**. It continues in the background. While parked, open **Vehicle data** to check remaining samples, pause or delete. Model and year are optional.
2. Drive normally. REVIA collects usable intervals covering stops (20 s), low speeds (20 s), cruising (40 s), acceleration (10 s) and deceleration (10 s). No special maneuvers are needed. Progress requires both the factory speed signal and raw vehicle data.
3. At **100%**, capture stops and **Send report** becomes available. While parked, connect your phone’s internet, review the contents and confirm a single upload. Successful uploads return a receipt ID. [Collection and deletion](docs/VEHICLE_DATA.md#english)

100% means the report is ready for analysis. **Fully compatible** requires in-car verification of readings and features on the specified model, year and configuration.

## Web app without a vehicle connection

Open **My car → GPS dashboard** and grant location access to measure speed, distance, elapsed time and average speed. Coordinates stay in memory during measurement. Leaving the screen pauses tracking.

In **My car → Maintenance**, enter your odometer reading and set a target mileage or date for each item. The app flags upcoming items within 500 km or 30 days, whichever comes first. Reminders are local to this browser.

<p><img src="docs/images/phone-gps.png" width="235" alt="Simulated GPS dashboard"> <img src="docs/images/phone-care.png" width="235" alt="Sample maintenance schedule"></p>

[Web app build guide](webapp/README.md#english) · Dedicated path `/revia/` · Hosting is pending. Vehicle gauges and Circuit can be enabled separately in web app settings.

## 21 dashboard screens

In Overview, choose **Vehicle data → Use classic layout** to restore the original layout. Select **Vehicle data → Use auto gauges** from the main list to switch back. The dashboard switch is independent of raw data capture. Classic screens may show 0 or — when data is missing. The jsn_kr layout is unchanged.

The default list shows 20 screens. Select **Settings → Screens → Circuit** to show circuit and winding routes. Existing preferences and records are preserved.

[Browse the interactive gallery](https://reikop.github.io/revia/?lang=en#screens). Configure the display while parked.

<table>
<tr>
<td width="33%"><img src="docs/images/screens/en/01-overview.png" alt="Overview" width="100%"><br><b>01　Overview</b></td>
<td width="33%"><img src="docs/images/screens/en/02-f1.png" alt="F1" width="100%"><br><b>02　F1</b></td>
<td width="33%"><img src="docs/images/screens/en/03-gauges.png" alt="Gauges" width="100%"><br><b>03　Gauges</b></td>
</tr>
<tr>
<td width="33%"><img src="docs/images/screens/en/04-graphs.png" alt="Graphs" width="100%"><br><b>04　Graphs</b></td>
<td width="33%"><img src="docs/images/screens/en/06-taxi.png" alt="Taxi" width="100%"><br><b>05　Taxi</b></td>
<td width="33%"><img src="docs/images/screens/en/07-records.png" alt="Records" width="100%"><br><b>06　Records</b></td>
</tr>
<tr>
<td width="33%"><img src="docs/images/screens/en/08-race.png" alt="Race" width="100%"><br><b>07　Race</b></td>
<td width="33%"><img src="docs/images/screens/en/09-lambda.png" alt="Lambda" width="100%"><br><b>08　Lambda</b></td>
<td width="33%"><img src="docs/images/screens/en/10-tacho.png" alt="Tachometer" width="100%"><br><b>09　Tachometer</b></td>
</tr>
<tr>
<td width="33%"><img src="docs/images/screens/en/12-night.png" alt="Night" width="100%"><br><b>10　Night</b></td>
<td width="33%"><img src="docs/images/screens/en/14-hud.png" alt="HUD" width="100%"><br><b>11　HUD</b></td>
<td width="33%"><img src="docs/images/screens/en/15-gcircle.png" alt="G-circle" width="100%"><br><b>12　G-circle</b></td>
</tr>
<tr>
<td width="33%"><img src="docs/images/screens/en/16-warp.png" alt="Warp" width="100%"><br><b>13　Warp</b></td>
<td width="33%"><img src="docs/images/screens/en/17-drag.png" alt="Drag" width="100%"><br><b>14　Drag</b></td>
<td width="33%"><img src="docs/images/screens/en/18-cassette.png" alt="Cassette" width="100%"><br><b>15　Cassette</b></td>
</tr>
<tr>
<td width="33%"><img src="docs/images/screens/en/19-show.png" alt="Show" width="100%"><br><b>16　Show</b></td>
<td width="33%"><img src="docs/images/screens/en/20-circuit.png" alt="Circuit" width="100%"><br><b>17　Circuit</b></td>
<td width="33%"><img src="docs/images/screens/en/22-retro-6.png" alt="Retro" width="100%"><br><b>18　Retro</b></td>
</tr>
<tr>
<td width="33%"><img src="docs/images/screens/en/24-racer.png" alt="DF Gauges" width="100%"><br><b>19　DF Gauges</b></td>
<td width="33%"><img src="docs/images/screens/en/25-eco.png" alt="ECO" width="100%"><br><b>20　ECO</b></td>
<td width="33%"><img src="docs/images/screens/en/26-namp.png" alt="Retro Audio" width="100%"><br><b>21　Retro Audio</b></td>
</tr>
</table>

## Retro Audio and Cassette

In **Retro Audio**, swipe left for the next skin or right for the previous one. Start away from buttons and sliders. In the playlist, swipe horizontally to change skins or vertically to scroll. You can also tap the logo or title bar. Use the left title bar in Winamp. REVIA remembers your choice.

In Winamp and Jet-Audio, tap **EQ** to switch between vehicle gauges and ten faders. With **ON** enabled, changing a fader or preset takes effect immediately. The Jet-Audio example below simulates a ten-band response.

<table>
<tr><td width="50%"><img src="docs/images/screens/en/26-audio-1.png" alt="COWON Jet-Audio · EQ" width="100%"><br>COWON Jet-Audio · EQ</td><td width="50%"><img src="docs/images/screens/en/26-audio-2.png" alt="RealPlayer 8" width="100%"><br>RealPlayer 8</td></tr>
<tr><td width="50%"><img src="docs/images/screens/en/26-audio-3.png" alt="Windows Media Player" width="100%"><br>Windows Media Player</td><td width="50%"><img src="docs/images/screens/en/26-audio-4.png" alt="GOM Player" width="100%"><br>GOM Player</td></tr>
</table>

**Cassette** keeps the tape for tracks on the same album. A new album lifts the tape until its cover is ready. The deck stays lit after insertion. Missing artwork uses a default tape. USB, Bluetooth and iPod playback sessions can supply the waveform. The RMS lamp lights at −6 dB and the peak lamp at −1 dB. Peaks hold for 0.1 seconds. Levels are relative to the captured waveform. Missing values appear as — dB.

## Download the engine sound pack

Park and connect the head unit to your phone’s internet. On the dashboard, choose **Settings → Sound → Get recording pack · 2.1 MB**. If a previous attempt failed, tap **retry**. REVIA 1.0.0 through 1.3.0 can download the pack without reinstalling the apps.

<img src="docs/images/engine-pack-en.png" width="600" alt="Get recording pack on the right of the Sound settings screen">

Select **Engine sound → Enable**. The player stays silent in reverse or without valid RPM readings. The [six engine profiles and recording sources](third_party/nemesis_audio/README.md) are available separately. The download tag `v1.19.6` is reserved for this pack.

## REVIA My Apps

| Equalizer | Brightness |
| --- | --- |
| ![Ten-band editor](docs/images/my-apps-eq-en.png) | ![Factory settings and brightness levels](docs/images/my-apps-brightness-en.png) |

- **EQ → Android mix** shares the 31 Hz–16 kHz curve with Winamp and Jet-Audio. Output starts off. **Apply to mix** maps the curve to the available bands. Use **Turn off** to stop. It stays off after reboot. Editing and saving remain available without output support.
- **EQ → Vehicle AV** adjusts factory bass, mid and treble immediately. Use **Restore initial** to undo changes. Controls are unavailable on AUX or when factory values cannot be verified.
- **Brightness** defaults to factory settings. While parked, adjust the daylight, daytime lights-on and night levels. Apply **Three brightness levels** to control the whole display using Seoul daylight estimates and factory lighting signals. This persists after reboot. Return to **Factory settings** to stop or before uninstalling.

My Apps screenshots come from an emulator. Playback effects and brightness controls still need verification in each vehicle.

## Development

[Build and test](docs/BUILD.md) · [Installation status](INSTALL.md#english) · [Security and data use](SECURITY.md) · [1.4.3 release notes](docs/releases/v1.4.3.md) · [Third-party notices](NOTICE.md)

## License and attribution

**REVIA © 2026 reikop — https://github.com/reikop/revia**

[PolyForm Strict License 1.0.0](LICENSE) · [Additional permission for private changes](ADDITIONAL_PERMISSION.md)

Read the notices offline under **Settings → About → Licenses** or **My Apps → Help → Licenses**. Versions published earlier under GPLv3 or MIT keep those terms. Map data, fonts and logos have [separate terms](NOTICE.md). REVIA is independent of Hyundai and Kia.
