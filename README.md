# sl6-adb-reader

Reads the odometers, the charging energy meter, the fuel counter and the HV
battery health index from a BYD Sealion 6 PHEV over ADB. It only calls getters; it changes no car setting.

```
$ ./read-sl6 192.168.1.50
hev_odo_km=12345
ev_odo_km=23456
total_odo_km=35801.4
plug_meter_kwh=3000.5
fuel_used_l=650.2
hv_soh_index=97
```

`--json` prints the same values as one JSON object.

## Values

| Key | Meaning |
| --- | --- |
| `hev_odo_km` | Distance driven in HEV mode |
| `ev_odo_km` | Distance driven in EV mode |
| `total_odo_km` | Total odometer; HEV + EV matches it to within 1 km |
| `plug_meter_kwh` | Energy charged from outside the car: "External Charging Capacity" in Settings > Energy. The subtotal reset on that screen zeroes it |
| `fuel_used_l` | Fuel used, in liters: "Total Fuel Consumption" in Settings > Energy. The same reset zeroes it |
| `hv_soh_index` | The battery management system's health index, 0 to 100 |

`hv_soh_index` is the feature BYD names `STATISTIC_BATTERY_HEALTHY_INDEX`. It is
probably state of health in percent, but that is unconfirmed: the head unit does
not display it, and it can differ from a dealer's SOH reading by a few points.

## Requirements

- The car on, with ADB debugging enabled on the head unit, reachable over the
  network or already listed in `adb devices`.
- On the computer: `adb` (Android platform-tools), `bash`, `perl` and `nc`.

The first connection shows "Allow USB debugging" on the car's screen. Accept it
to trust the computer's key.

## Usage

```
./read-sl6 HOST[:PORT]     # over Wi-Fi, port 5555 by default
SL6_HOST=HOST ./read-sl6   # same, from the environment
./read-sl6                 # the only device adb has
./read-sl6 -s SERIAL       # one of several devices
```

Exit status is 0 when every value was read, 1 on failure and 2 when the car
returned no valid figure for some values. Those are left out of the output and
named on stderr. A network device stays connected in adb afterwards;
`adb disconnect HOST:PORT` drops it.

ADB gives shell access to the head unit, so keep the car off networks you don't trust.

## How it works

`read-sl6` copies a small program, `probe/sl6read.dex`, to `/data/local/tmp` on
the head unit and runs it with `app_process` as the shell user. The probe reads
BYD's own `android.hardware.bydauto` classes. Their permission checks run in the
calling process, so the probe answers them with its own `Context`.

`probe/build` rebuilds the dex from `probe/src`. It needs a JDK and downloads
Google's D8 compiler on first use.

Tested on a Sealion 6 with an Android 10 head unit. Other BYD models may use
different feature IDs.

Not affiliated with BYD. MIT license.
