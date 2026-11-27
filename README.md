# jUtilsFX

Desktop application to inspect and smoke-test the [jUtils](https://github.com/profesorfalken) libraries
from a single JavaFX window:

| Panel | Library | What it shows |
|---|---|---|
| **jHardware** | jHardware 1.0.0 | CPU, memory, motherboard, BIOS, operating system, network interfaces, displays and graphics cards, **including the warnings reported by the library** |
| **jProcesses** | jProcesses 1.7.0 | Process list with filter, full metadata dialog and process termination |
| **jServices** | jServices 1.0 | Service list with filter, start and stop. If jServices cannot run on the system, the panel shows no rows and explains the cause (no fallback data) |
| **jSensors** | jSensors 3.1.0 | Every temperature, fan and load reading |
| **jPowerShell** | jPowerShell 3.3.0 | Command box, output and error/timeout status |

![jUtilsFX main window, jHardware CPU panel](docs/screenshot-hardware.png)

Every library call that can block runs on a background thread, so the window never freezes.
Each panel has a **Refresh** button and shows when the data was collected. Failures are always
explicit: most panels open a dialog with the cause and the stack trace, while the jServices panel
leaves its table empty and explains the reason above it (no stack trace, no substitute data).

## Requirements

- **JDK 17 or newer** (tested with JDK 21 and JDK 27).
- **Maven 3.8+**.
- JavaFX 21 is resolved by Maven; no SDK installation is needed.
- Optional, depending on the panel:
  - PowerShell (`pwsh`) for **jPowerShell**.
  - `lm-sensors` (Linux) for **jSensors**.
  - `xrandr`, `lshw`/`lspci` and `dmidecode` improve the **jHardware** results. When they are
    missing, the library falls back to sysfs and reports a warning instead of failing.

## Run

```bash
mvn javafx:run
```

## Headless smoke test

The same library calls can be checked without starting JavaFX, which makes the application usable
over SSH and in a CI pipeline:

```bash
mvn -q compile exec:exec@smoke
```

Exit code `0` means every check passed or was skipped for environment reasons; `1` means at least
one check failed. Example output on Linux:

```text
jUtilsFX smoke test
OS:   Linux 7.2.15-4-omarchy (amd64)
Java: 27.0.1.1

[OK]        jHardware CPU                29 rows, 0 warning(s) (462 ms)
[OK]        jHardware Memory             63 rows, 0 warning(s) (3 ms)
[OK]        jHardware Motherboard        3 rows, 0 warning(s) (3 ms)
[OK]        jHardware BIOS               3 rows, 0 warning(s) (3 ms)
[OK]        jHardware Operating system   16 rows, 0 warning(s) (5 ms)
[OK]        jHardware Network interfaces 56 rows, 0 warning(s) (11 ms)
[OK]        jHardware Displays           3 rows, 1 warning(s) (7 ms)
[OK]        jHardware Graphics cards     6 rows, 0 warning(s) (554 ms)
[OK]        jProcesses                   6 processes (29 ms)
[SKIPPED]   jServices                    environment: jServices 1.0 runs 'service --status-all'; this system does not provide it (0 ms)
[OK]        jSensors                     16 sensor readings (22 ms)
[OK]        jPowerShell                  output: jUtilsFX (756 ms)
Summary: 11 ok, 1 skipped, 0 failed
```

`SKIPPED` is used only when the machine cannot provide the data (unsupported operating system,
PowerShell not installed, no native sensors library, a system command the library needs is missing).
Anything else is reported as `FAILED` and fails the build.

## Tests

```bash
mvn test
```

- `HardwareDetailsTest` — grouping of network interfaces, displays and graphics cards, warning
  propagation and fallback to the raw payload.
- `ProcessColumnTest` — regression test for the column mapping: the *Process* column must show the
  process name and the *Time* column must show the CPU time.
- `DetailsModelTest` — deduplication of warnings and null handling.
- `FxmlWiringTest` — parses every FXML file and checks its controller, `fx:id` fields and
  `onAction` handlers against the Java code, without starting the JavaFX toolkit.

## Platform notes

- **jHardware** supports Linux and Windows; macOS fails with a clear
  `UnsupportedOperatingSystemException`. Partial results are shown together with the warnings that
  explain what could not be read.
- **jServices 1.0** shells out to `service --status-all`, which systemd-only distributions
  (for example Arch Linux) do not ship. In that case the panel shows no rows and explains the cause
  above the table; it does not substitute another backend. The smoke test reports the same situation
  as `SKIPPED`.
- **jPowerShell 3.3.0** looks for `powershell` outside Windows. The application retries with
  `pwsh` (the name PowerShell 7 installs), which is what Linux and macOS users have.
- Starting or stopping a system service requires the privileges the operating system demands; the
  response returned by jServices is shown to the user either way.
- jSensors keeps a PowerShell session open on Windows; the application closes it on exit.

## Project layout

```text
src/main/java/org/jutils/jutilsfx/
├── cli/          SmokeRunner: headless checks and exit code
├── jhardware/    HardwareType, HardwareDetails (rows + warnings)
├── jpowershell/  PowerShell panel and the pwsh fallback
├── jprocesses/   Process table, column definitions and kill action
├── jsensors/     Sensor readings
├── jservices/    Service table and start/stop actions
├── main/         Application, navigation tree, panel factory
└── ui/           Background loading, alerts, details panel, formatting
src/main/resources/org/jutils/jutilsfx/
├── app.css
├── main/JUtilsFX.fxml
├── ui/DetailsPanel.fxml
├── jprocesses/ProcessesPanel.fxml
├── jservices/ServicesPanel.fxml
└── jpowershell/PowerShellPanel.fxml
```

## License

Apache License 2.0. See [LICENSE](LICENSE).
