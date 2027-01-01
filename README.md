<div align="center">
  <img width="120" alt="Nerdsa icon" src="https://github.com/user-attachments/assets/c2c9ca8f-0282-4ea2-8c39-d98268b1d309" />
</div>

# Nerdsa

### Master data structures and algorithms in Python, entirely offline.

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Python](https://img.shields.io/badge/Python-3.12-3776AB?logo=python&logoColor=white)](https://www.python.org/)

Nerdsa is a focused Android learning app for developing DSA problem-solving skills through curated patterns, guided explanations, Python coding practice, and local progress tracking.

No account. No backend. No internet required at runtime.

## What You Get

| | |
|---|---|
| **20 DSA patterns** | Learn each pattern through a clear idea, use cases, template, complexity analysis, and dry run. |
| **100 curated problems** | Practice five problems for every pattern, from fundamentals to advanced variations. |
| **On-device judging** | Run Python solutions against sample and hidden tests inside the app. |
| **Professional code editor** | Use line numbers, syntax highlighting, smart indentation, bracket pairing, and shortcut controls. |
| **Personal progress tracking** | Monitor streaks, solved problems, submission history, saved drafts, and daily activity. |
| **Python playground** | Experiment with arbitrary Python code and custom standard input. |
| **Private by design** | Your learning data stays on the device, with no login or network dependency. |

## Learning Experience

- Start with a pattern overview and understand when it applies.
- Study the reusable approach and time/space complexity.
- Follow a dry run before implementing your solution.
- Write Python in a purpose-built editor.
- Validate against bundled sample and edge test cases.
- Review submission outcomes, runtime, and memory usage.
- Build consistency with streaks and practice activity.

## Judge Results

| Result | Meaning |
|---|---|
| `Accepted` | Your solution produced the correct output for all tests. |
| `Wrong Answer` | The solution ran successfully but returned an incorrect result. |
| `Runtime Error` | The solution raised an exception or stopped with an execution error. |
| `Time Limit Exceeded` | The solution did not finish within the allowed execution time. |

The judge supports order-independent output, in-place edits, linked lists, trees, and isolated problem execution.

## Tech Stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Persistence | Room 2.6.1, Jetpack DataStore |
| Python runtime | Chaquopy 16.1.0, Python 3.12 |
| Scheduling | AlarmManager, BroadcastReceiver |
| Build targets | Android SDK 35, minimum SDK 26 |
| Package | `com.nerpy.dsa` |

Python executes in a separate `:python_runner` process, allowing long-running or infinite-loop solutions to be stopped without terminating the app.

## Project Structure

```text
app/src/main/
├── assets/patterns/      # 20 pattern files and 100 problem definitions
├── java/com/nerpy/dsa/
│   ├── data/             # Room database, repositories, models, preferences
│   ├── reminder/         # Offline reminder scheduling and receivers
│   ├── runner/           # Python service and Android runner client
│   └── ui/
│       ├── components/   # Editor, test cases, result card, activity views
│       ├── navigation/   # Compose navigation graph
│       ├── screens/      # Home, patterns, problems, playground, settings
│       └── theme/        # Material 3 theme and bundled typography
├── python/               # On-device Python judge and data structures
└── res/                  # Mascot assets, launcher icons, fonts, and resources

tools/
├── build_all_patterns.py
├── gen_*.py
├── verify_content.py
└── reference_solutions/
```

## Development

### Requirements

- Android SDK 35
- Java 17 or newer
- A `local.properties` file containing `sdk.dir=<Android SDK path>`

### Build

```bash
./gradlew assembleDebug --no-daemon
```

### Run tests

```bash
./gradlew testDebugUnitTest --no-daemon
```

### Verify pattern content

Reference solutions are used only in host-side verification and are not packaged in the APK.

```bash
python3 tools/verify_content.py
```

## Contributing

Contributions are welcome. Before submitting a change, please:

1. Keep the implementation consistent with the existing Kotlin and Compose architecture.
2. Add or update focused unit tests when behavior changes.
3. Run the relevant Gradle tests and content verification.
4. Use clear commit messages and concise pull request descriptions.

## License

License details have not been added to this repository yet.
