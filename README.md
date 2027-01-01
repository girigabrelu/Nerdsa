# Nerdsa

An offline Android application for learning **20 DSA patterns** and solving **100 coding problems** in **on-device Python** — no login, no backend, and no internet connection required at runtime.

## Features

- **20 DSA Patterns · 100 Problems:** Structured pattern explanations (core idea, when to use, template, dry run, complexity) with 5 curated problems per pattern and **1,004+ verified tests** (including edge cases).
- **Custom Python Code Editor:** Auto-indentation, smart Backspace dedent, bracket/quote pairing, syntax highlighting, line numbers, and a keyboard-docked coding toolbar with shortcut symbols.
- **Offline Python Execution:** Powered by **Chaquopy (Python 3.12)** running inside an isolated `:python_runner` service so infinite loops can be stopped safely without crashing the app.
- **Sample & Hidden Test Judging:** Supports order-independent outputs, in-place edits, linked lists, and trees. Reports `Accepted`, `Wrong Answer`, `Runtime Error`, and `Time Limit Exceeded` with measured runtime and memory.
- **Free Python Playground:** Write and run arbitrary Python snippets with custom stdin and an output console.
- **Progress, Heatmap & Streaks:** Tracks solved problems, saved code drafts, submission history, and daily practice streaks with a GitHub-style **Practice Activity** heatmap backed by Room.
- **Personalized Daily Reminders:** Offline `AlarmManager`-based notifications using your onboarding name, skipping today once you solve a problem and surviving reboots/time-zone changes.
- **Offline Bundled Typography:** Static **Inter** (`400`/`500`/`600`/`700`) for UI reading comfort and **JetBrains Mono** (`400`/`500`/`700`) exclusively for code, I/O, and console output.

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material 3
- **Persistence:** Room (SQLite, v2 with migration) & Jetpack DataStore
- **On-device Python:** Chaquopy 16.1.0 (Python 3.12)
- **Scheduling:** `AlarmManager` + `BroadcastReceiver` (legacy WorkManager cleanup included)
- **Package Name:** `com.nerpy.dsa`
- **Targets:** `minSdk = 26`, `compileSdk = 35`, `targetSdk = 35`

## Project Structure

```text
app/src/main/
├── assets/patterns/      # 20 DSA pattern JSON files + index.json (100 problems)
├── java/com/nerpy/dsa/
│   ├── data/             # Room DB, DAOs, models, repositories, DataStore, greetings
│   ├── reminder/         # AlarmManager scheduler, receivers, legacy worker
│   ├── runner/           # Isolated :python_runner service and client
│   └── ui/
│       ├── components/   # Python editor, edit engine, test cases, result card, heatmap
│       ├── navigation/   # Compose navigation graph
│       ├── screens/      # Home, Onboarding, Patterns, PatternDetail, Problem, Playground, Settings
│       └── theme/        # Material 3 light color scheme and Inter / JetBrains Mono typography
├── python/               # dsa_types.py and judge.py executed by Chaquopy
└── res/                  # Icons, splash mascot assets, bundled TTF fonts, XML themes/strings
tools/                    # Host-side content generation and reference-solution verification scripts
```

## Build & Test

Ensure you have the Android SDK (`compileSdk = 35`) and Java 17/21 installed, plus a `local.properties` pointing to your `sdk.dir`:

```bash
gradle assembleDebug testDebugUnitTest --no-daemon
```

Verify all 20 pattern JSON assets against the host-side reference solutions:

```bash
python3 tools/verify_content.py
```

*(Reference solutions live strictly in `tools/reference_solutions/` and are never packaged inside the APK.)*
