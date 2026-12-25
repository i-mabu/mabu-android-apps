# Mabu Android Apps

[English](README.md) | [日本語](README.ja.md)

[![Build APKs](https://github.com/i-mabu/mabu-android-apps/actions/workflows/build.yml/badge.svg)](https://github.com/i-mabu/mabu-android-apps/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

![App icons](docs/icons.png)

36 small, offline utility apps, plus 5 suite apps that bundle them by purpose.
No ads, no accounts, no network access. The app UI is in Japanese.

## Suite apps (recommended)

The 36 apps grouped into 5 suites. Installing just these 5 gives you everything;
the individual apps remain available if you only want some of them.

| APK | App | Contents |
| --- | --- | --- |
| `mabu-daily.apk` | まぶ日常 (Daily) | Memo, allowance book, habits, diary, countdown, reading log |
| `mabu-tools.apk` | まぶ道具箱 (Toolbox) | Dev tools, calculator, text formatter, color palette, cooking conversion, probability, loan calculator, barcode, Morse code |
| `mabu-body.apk` | まぶ体と集中 (Body & Focus) | Focus timer, health, sound, sensors, reaction test, typing |
| `mabu-play.apk` | まぶ学びと遊び (Learn & Play) | Flashcards, kanji quiz, lottery, counter, reversi, moon phase, sudoku, minesweeper, shiritori, constellation |
| `mabu-record.apk` | まぶ記録と備え (Records & Preparedness) | Image tools, recorder, disaster prep, train memo, work log |

Suite sources are generated from the individual apps by `tools/make_suites.py`.
Data is stored only on the device. Android 8.0 (API 26) or later.

APKs are available from [Releases](https://github.com/i-mabu/mabu-android-apps/releases).

## App list

| APK | App | What it does |
| --- | --- | --- |
| `mabu-memo.apk` | まぶメモ (Memo) | Quick memos, search, pinning, shopping/packing/to-do templates, tap-to-toggle checklist view, copy/share |
| `mabu-devtools.apk` | まぶ開発ツール (Dev Tools) | Discord Snowflake decoding, Unix time conversion, JSON format/minify, Base64/URL conversion, SHA-256/1, UUID/password generation, color conversion (HEX/RGB/HSL with preview), character count (with remaining Discord 2000-char limit) |
| `mabu-focus.apk` | まぶ集中タイマー (Focus Timer) | Focus/break/sleep presets, circular progress, scheduled end time, sound/vibration/notification, keep-screen-on, daily totals and completion counts |
| `mabu-sensors.apk` | まぶセンサー (Sensors) | Flashlight, SOS blinking, screen light, compass (16 directions), level, brightness/pressure, battery and free-space info |
| `mabu-calc.apk` | まぶ計算 (Calculator) | Tax-included/excluded prices (8%/10%), bill splitting (with rounding-up difference), discounts, unit conversion, day counting |
| `mabu-money.apk` | まぶお小遣い帳 (Allowance Book) | Income/expense records, monthly balance and per-category totals, remaining budget and daily guideline, CSV copy/share |
| `mabu-habit.apk` | まぶ習慣 (Habits) | Habit tracking with presets, daily check-off, streaks, last-7-days status |
| `mabu-lottery.apk` | まぶ抽選 (Lottery) | Roulette picker, ordering, team splitting, dice, coins, random numbers, fortune slips |
| `mabu-sound.apk` | まぶサウンド (Sound) | Metronome (tap BPM, time signatures), reference tone (A4=440Hz), ambient noise (white/pink/brown/rain-like, sleep timer) |
| `mabu-image.apk` | まぶ画像 (Image) | Rotate/flip, monochrome/sepia/invert/brightness/vividness, width-based downscaling, JPEG quality, save to gallery/share |
| `mabu-text.apk` | まぶ文章整形 (Text Formatter) | Hiragana/katakana, full-width/half-width, duplicate-line removal, line sorting, whitespace cleanup, numbered lists, Discord quote/code-block/spoiler, find & replace |
| `mabu-health.apk` | まぶ健康 (Health) | Water intake log (goal and progress), BMI, sleep cycles (90-minute bedtime/wake candidates) |
| `mabu-flashcard.apk` | まぶ単語帳 (Flashcards) | Flip cards, shuffle, learned tracking, bulk add, sample English words |
| `mabu-counter.apk` | まぶカウンター (Counter) | Multiple counters, large +/- buttons, step sizes, totals |
| `mabu-palette.apk` | まぶ色見本 (Color Palette) | Palette generation from a base color (analogous/complementary/triadic/monochromatic), WCAG contrast check, favorites |
| `mabu-disaster.apk` | まぶ防災 (Disaster Prep) | Emergency memo, go-bag checklist, earthquake energy calculator, SOS Morse (vibration/screen blinking) |
| `mabu-countdown.apk` | まぶカウントダウン (Countdown) | Days until events/birthdays, yearly repeats, sorted by nearest |
| `mabu-reading.apk` | まぶ読書 (Reading Log) | Book log (want to read/reading/finished), page progress, star ratings, notes |
| `mabu-cooking.apk` | まぶ料理換算 (Cooking Conversion) | Tbsp/tsp/cup to ml, ingredient weights, serving scaling, oven temperatures |
| `mabu-diary.apk` | まぶ日記 (Diary) | Diary with mood, search, streaks, character count |
| `mabu-recorder.apk` | まぶ録音 (Recorder) | Voice memo recording, playback, sharing, deletion |
| `mabu-train.apk` | まぶ電車メモ (Train Memo) | Save regular train times and see minutes until the next departure (updates every 30 seconds) |
| `mabu-probability.apk` | まぶ確率 (Probability) | Gacha pull probability, expected pulls, pulls needed for 90%/99%, streak probability |
| `mabu-worklog.apk` | まぶ作業ログ (Work Log) | Start/stop work sessions, daily totals per task |
| `mabu-moon.apk` | まぶ月齢 (Moon Phase) | Moon age, phase diagram, illuminated fraction, next full/new moon, date selection |
| `mabu-kanji.apk` | まぶ漢字クイズ (Kanji Quiz) | 40 four-choice questions on hard-to-read kanji, score and best streak |
| `mabu-typing.apk` | まぶタイピング (Typing) | Type English prompts; measures WPM and accuracy, best records |
| `mabu-reaction.apk` | まぶ反射神経 (Reaction) | Tap when it turns green; reaction time, average, personal best |
| `mabu-reversi.apk` | まぶリバーシ (Reversi) | Reversi vs CPU (you play black, legal moves shown, pass support) |
| `mabu-sudoku.apk` | まぶ数独 (Sudoku) | Sudoku in 3 difficulty levels, with answer checking |
| `mabu-minesweeper.apk` | まぶマインスイーパー (Minesweeper) | 9x9 with 10 mines, long-press flags, safe first move |
| `mabu-shiritori.apk` | まぶしりとり (Shiritori) | Shiritori word game vs CPU (hiragana input) |
| `mabu-loan.apk` | まぶローン計算 (Loan Calculator) | Equal-payment loan monthly amount, total, and balance over time |
| `mabu-barcode.apk` | まぶバーコード (Barcode) | Code 39 barcode generation (with check character) |
| `mabu-morse.apk` | まぶモールス信号 (Morse Code) | Alphanumeric/katakana and Morse conversion, vibration playback |
| `mabu-constellation.apk` | まぶ星座 (Constellation) | Zodiac sign from birthday and today's fortune |

## Installation

1. Send the APK to your phone and open it.
2. If asked to allow installs from unknown sources, allow it for the app you opened it with (file manager, etc.).
3. The APKs have not passed Play Store review (direct distribution). The full source is in this repository.

Timers remember their end time even if the app is closed, so reopening shows the correct remaining time.
However, if the app has been fully killed, the finish sound/notification will not fire
(keep the screen open or leave it in recent apps to be sure).

Compass, pressure, and flashlight depend on device sensors; unsupported features say so in the app.

## Building

Built without Gradle, using only Android SDK tools (aapt2 / javac / d8 / zipalign / apksigner).
Zero library dependencies; Java only.

```sh
./build.sh
```

- Set `ANDROID_SDK` (or `ANDROID_HOME`) to point at your SDK.
- Build specific apps by passing names, e.g. `./build.sh memo habit`.
- Icons and manifests are generated by `tools/make_assets.py`.
- Pure-logic tests (conversion, calculation, checklists) run before the build.
- Tagged releases are signed with the official release key
  (certificate SHA-256: `10:D1:EC:1A:2C:1A:F5:F9:E5:9E:E4:4D:97:FE:A4:73:41:D6:02:67:34:C6:6F:F4:6E:33:C7:73:F2:42:89:8F`); the workflow fails on tags
  if the key secret is not registered.
- Local builds create a debug key at `signing/debug.keystore`. Never commit
  signing keys. Release-key builds cannot update over debug-signed ones;
  uninstall first.
  Do not include the key in a public repository.

## Permissions

No app holds the INTERNET permission. Only the permissions each app needs.
`tools/check_permissions.py` audits every manifest against an allowlist before building:

| App | Permission | Purpose |
| --- | --- | --- |
| Focus Timer | Notifications, vibration | Finish alerts |
| Sensors | Flashlight, vibration | Torch and SOS blinking |
| Lottery | Vibration | Result feedback |
| Counter | Vibration | Count feedback |
| Disaster Prep | Vibration | SOS Morse signal |
| Recorder | Microphone | Voice memo recording |
| Reaction | Vibration | Result feedback |
| Morse Code | Vibration | Morse vibration playback |
| Sound | Wake lock | Keep playing without stopping |
| Image | Storage write (Android 9 and below) | Saving to the gallery |

## Layout

```text
common/          Shared UI components for all apps (jp.mabu.common.Ui)
apps/<name>/     One directory per app (36 individual + 5 suites: daily/tools/body/play/record)
tests/           Logic tests
tools/           Icon/manifest generation
dist/            Built APKs
```

See [README.ja.md](README.ja.md) for the full per-directory listing.

## License

[MIT License](LICENSE).
