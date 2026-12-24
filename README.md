# Lettahs

An offline five-letter word guessing game for Android, built with Jetpack Compose and Kotlin. It uses the Yazqueen look: a midnight-blue monotone theme with the Pecita font.

## How to play

- You get six tries to guess a hidden five-letter word.
- After each guess, every tile flips to show how close you were:
  - **Paper (light)**: the letter is in the right spot.
  - **Mid blue**: the letter is in the word but in a different spot.
  - **Deep blue**: the letter isn't in the word.
- **Enter** (submit) is in the bottom-right of the keyboard and **Backspace** is in the bottom-left.
- The ↻ button starts a new word. Giving up on a puzzle after you've made a guess counts as a loss.
- Stats (games played, win %, current and best streak, and how many guesses each win took) are saved on the device.

## Word lists

- `app/src/main/assets/answers.txt` holds about 2,270 common words that can be the answer (no plurals, past tenses, names, or offensive words).
- `app/src/main/assets/valid_guesses.txt` holds every word you're allowed to guess: about 8,600 five-letter words from the public-domain ENABLE word list.

## Development

Requires JDK 17 and the Android SDK (compileSdk 35, minSdk 26).

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Install on an attached Android device
./gradlew installDebug
```
