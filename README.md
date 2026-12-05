# Smart Vertical Hydroponic with Fishpond Water Recycling (ESP32 + Firebase + Android app)

A vertical hydroponic tower that recycles fishpond water and runs on solar power. An ESP32 reads a pH sensor, a TDS sensor and a water level sensor, sends the values to a Firebase Realtime Database, and switches two water pumps from flags stored in the same database. An Android app shows the live sensor values.

Final year project, MARA Japan Industrial Institute (January - June 2023). Full project title: *Smart Vertical Hydroponic Using Fishpond Water Recycle Controlled via ESP32 with Solar Power Harvesting*.

**Credits:** the project idea, the hardware build and the project report are my classmate's work. I wrote all of the software: the ESP32 firmware and the Android app.

<img src="images/hydroponic-tower.jpg" alt="The finished vertical hydroponic tower" width="240">

## How it works

1. Water from the tank is pumped up a vertical tower of plant pockets and drains back into the tank.
2. The ESP32 reads the TDS sensor, the pH sensor and the water level sensor in a loop.
3. Every 10 seconds it writes the three readings to Firebase.
4. It also reads two boolean flags from Firebase and turns the two pumps on or off to match them.
5. The Android app listens to the sensor values in Firebase and shows them live, so the grower can check the water without going to the tower.

The tower is powered from a solar panel through a charge controller and a 12 V battery.

## Hardware

| Part | Notes |
|---|---|
| NodeMCU ESP32 (38-pin dev board) | Main controller, Wi-Fi |
| Analog pH sensor module with probe | |
| Analog TDS sensor module with probe | |
| Water level sensor | Read as a digital input |
| Two 12 V water pumps | Switched from Firebase flags |
| Motor driver | The report's build uses an L298N; the sketch drives its ENA and ENB pins |
| 16x2 I2C LCD | Part of the report's build; this sketch does not drive it (see Notes) |
| Solar panel, solar charge controller, 12 V sealed lead-acid battery | Power |

### Pin connections (ESP32)

| Pin | Connected to |
|---|---|
| GPIO35 | TDS sensor (analog) |
| GPIO32 | pH sensor (analog) |
| GPIO34 | Water level sensor (read as digital) |
| GPIO25 (ENB) | Pump 1 ("Motor1" in Firebase) |
| GPIO33 (ENA) | Pump 2 ("Motor2" in Firebase) |

## Data in Firebase

| Path | Value |
|---|---|
| `ESP32/Sensor/a` | pH value, written as an integer |
| `ESP32/Sensor/b` | TDS value scaled to 0-1000, written as an integer |
| `ESP32/Sensor/c` | Water level sensor state (0 or 1) |
| `ESP32/Motor1/digital` | `true` turns pump 1 on |
| `ESP32/Motor2/digital` | `true` turns pump 2 on |

## Setup

### 1. Firebase

1. Create a Firebase project and a **Realtime Database**.
2. Enable **Anonymous** sign-in (the ESP32 signs up anonymously).
3. Create `ESP32/Motor1/digital` and `ESP32/Motor2/digital` as booleans.
4. Set the database rules so the ESP32 can read and write and the app can read. Keep them as strict as you can and do not leave test-mode rules open.

### 2. ESP32 firmware

The sketch is in [`firmware/smart_hydroponic_esp32/`](firmware/smart_hydroponic_esp32/smart_hydroponic_esp32.ino).

1. Copy `secrets.example.h` to `secrets.h` and fill in your WiFi name, WiFi password, Firebase web API key and database URL. `secrets.h` is ignored by git, so your credentials are never uploaded.
2. In the Arduino IDE, install the ESP32 board package and choose **ESP32 Dev Module**.
3. Install the library `Firebase Arduino Client Library for ESP8266 and ESP32` (provides `Firebase_ESP_Client.h`).
4. Upload the sketch. It prints its status to the Serial Monitor at 115200 baud.

### 3. Android app

The app is in [`android-app/`](android-app/) (Java, built with Android Studio).

1. Register an Android app in your Firebase project with the package name `com.example.hydroponicapp`.
2. Download its `google-services.json` and put it in `android-app/app/` (see `google-services.json.example`). The real file is ignored by git.
3. Open the `android-app` folder in Android Studio and run it.

## Known issues

This is an early student project and the Android app is buggy. These are my mistakes, left as they were in the original project:

- **The app lags one reading behind.** The progress bars are updated before the new value is read, so they show the previous reading. The pH number on screen has the same problem. The TDS and water level numbers are current.
- **Some of the screen is placeholder.** The Motor1 and Motor2 timers run a fixed countdown and the sliders do nothing. The app only monitors and never sends commands.
- **pH and TDS lose their decimals.** The sketch writes them to Firebase as integers.
- **The readings are not calibrated.** The pH and TDS values are rough conversions of the raw analog readings and were never checked against a reference solution.

What does work is the main path: the ESP32 sends the three readings to Firebase and the app shows them live. The pumps follow the Firebase flags, which you can change in the Firebase console.

## Notes

- `page4.xml` is the app screen in use; `page1.xml` to `page3.xml` are earlier versions of it.
- The project report also describes an LCD readout and a timed pump cycle, and mentions Blynk and ESP8266 in places. The build in this repository uses an ESP32, Firebase and the Android app, and the sketch does not include the LCD or the timed cycle.
- The photo is of my classmate's build. The full project report is not included in this repository.

## Repository layout

```
firmware/    ESP32 sketch (secrets.example.h shows the credentials it needs)
android-app/ Android Studio project that displays the Firebase data
images/      Photo of the finished tower
```
