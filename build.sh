#!/usr/bin/env bash
# 📌 Gradleを使わず Android SDK の道具だけで全APKをビルドする
set -euo pipefail
cd "$(dirname "$0")"

SDK="${ANDROID_SDK:-${ANDROID_HOME:-$HOME/workspace/android-sdk}}"
if [ -z "${JAVA_HOME:-}" ] && [ -d "$SDK/jdk-17.0.21.1+2" ]; then
  export JAVA_HOME="$SDK/jdk-17.0.21.1+2"
fi
if [ -n "${JAVA_HOME:-}" ]; then
  export PATH="$JAVA_HOME/bin:$PATH"
fi
BT="$SDK/build-tools/34.0.0"
if [ ! -d "$BT" ]; then
  BT="$(ls -d "$SDK"/build-tools/*/ | sort -V | tail -1)"
fi
ANDROID_JAR="$SDK/platforms/android-34/android.jar"
if [ ! -f "$ANDROID_JAR" ]; then
  ANDROID_JAR="$(ls "$SDK"/platforms/*/android.jar | sort -V | tail -1)"
fi
# 🔐 署名鍵: 既定はデバッグ署名。正式鍵は環境変数で指定する（値はファイルに書かない）
# 💡 RELEASE_KEYSTORE / RELEASE_KEYSTORE_PASS / RELEASE_KEY_ALIAS / RELEASE_KEY_PASS
KEYSTORE="${RELEASE_KEYSTORE:-signing/debug.keystore}"
KEYSTORE_PASS="${RELEASE_KEYSTORE_PASS:-android}"
KEY_ALIAS="${RELEASE_KEY_ALIAS:-mabu-debug}"
KEY_PASS="${RELEASE_KEY_PASS:-$KEYSTORE_PASS}"

mkdir -p dist signing build
# 💡 Pillowが無い環境では、コミット済みのアイコン・マニフェストをそのまま使う
if python3 -c "import PIL" 2>/dev/null; then
  python3 tools/make_assets.py
  python3 tools/make_suites.py
else
  echo "Pillow not found: using committed icons and manifests"
fi

# 🔐 署名鍵が無ければ作る（デバッグ署名・上書き更新用に固定）
if [ ! -f "$KEYSTORE" ]; then
  if [ "$KEYSTORE" = "signing/debug.keystore" ]; then
    keytool -genkeypair -keystore "$KEYSTORE" -storepass android -keypass android \
      -alias mabu-debug -keyalg RSA -keysize 2048 -validity 10000 \
      -dname "CN=Mabu Debug, O=Mabu, C=JP" >/dev/null
  else
    echo "鍵ストアが見つかりません: $KEYSTORE" >&2; exit 1
  fi
fi

# 🔐 権限監査（通信権限なし・最小権限の約束を守る）
python3 tools/check_permissions.py

# 🧪 純粋ロジックのテスト
echo "== logic tests =="
rm -rf build/test-classes && mkdir -p build/test-classes
javac -encoding UTF-8 -d build/test-classes \
  apps/devtools/src/jp/mabu/devtools/DevLogic.java \
  apps/calc/src/jp/mabu/calc/CalcLogic.java \
  apps/memo/src/jp/mabu/memo/MemoLogic.java \
  apps/money/src/jp/mabu/money/MoneyLogic.java \
  apps/habit/src/jp/mabu/habit/HabitLogic.java \
  apps/lottery/src/jp/mabu/lottery/LotteryLogic.java \
  apps/text/src/jp/mabu/text/TextLogic.java \
  apps/health/src/jp/mabu/health/HealthLogic.java \
  apps/flashcard/src/jp/mabu/flashcard/FlashcardLogic.java \
  apps/palette/src/jp/mabu/palette/PaletteLogic.java \
  apps/disaster/src/jp/mabu/disaster/DisasterLogic.java \
  apps/countdown/src/jp/mabu/countdown/CountdownLogic.java \
  apps/reading/src/jp/mabu/reading/ReadingLogic.java \
  apps/cooking/src/jp/mabu/cooking/CookingLogic.java \
  apps/train/src/jp/mabu/train/TrainLogic.java \
  apps/probability/src/jp/mabu/probability/ProbabilityLogic.java \
  apps/worklog/src/jp/mabu/worklog/WorklogLogic.java \
  apps/moon/src/jp/mabu/moon/MoonLogic.java \
  apps/reversi/src/jp/mabu/reversi/ReversiLogic.java \
  apps/sudoku/src/jp/mabu/sudoku/SudokuLogic.java \
  apps/minesweeper/src/jp/mabu/minesweeper/MinesweeperLogic.java \
  apps/loan/src/jp/mabu/loan/LoanLogic.java \
  apps/barcode/src/jp/mabu/barcode/BarcodeLogic.java \
  apps/morse/src/jp/mabu/morse/MorseLogic.java \
  apps/constellation/src/jp/mabu/constellation/ConstellationLogic.java \
  tests/TestMain.java
# 🧪 テスト0件の素通りを防ぐ
java -cp build/test-classes TestMain | tee build/test.log
grep -Eq '^ALL [1-9][0-9]* TESTS PASSED' build/test.log

build_app() {
  local app="$1" out="$2"
  echo "== $app =="
  local work="build/$app"
  rm -rf "$work" && mkdir -p "$work/classes" "$work/dex" "$work/gen"
  "$BT/aapt2" compile --dir "apps/$app/res" -o "$work/res.zip"
  "$BT/aapt2" link -o "$work/unsigned.apk" -I "$ANDROID_JAR" \
    --manifest "apps/$app/AndroidManifest.xml" "$work/res.zip" \
    --java "$work/gen" --min-sdk-version 26 --target-sdk-version 34
  # shellcheck disable=SC2046
  javac -encoding UTF-8 -source 11 -target 11 -classpath "$ANDROID_JAR" \
    -d "$work/classes" \
    $(find common/src "apps/$app/src" "$work/gen" -name '*.java')
  # shellcheck disable=SC2046
  "$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output "$work/dex" \
    $(find "$work/classes" -name '*.class')
  (cd "$work/dex" && zip -q "../unsigned.apk" classes.dex)
  "$BT/zipalign" -f 4 "$work/unsigned.apk" "$work/aligned.apk"
  "$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass "pass:$KEYSTORE_PASS" \
    --key-pass "pass:$KEY_PASS" --ks-key-alias "$KEY_ALIAS" --out "dist/$out" "$work/aligned.apk"
  "$BT/apksigner" verify "dist/$out"
  "$BT/aapt2" dump badging "dist/$out" | grep -E "^(package|sdkVersion|targetSdkVersion|application-label:)"
  sha256sum "dist/$out"
}

# 💡 引数でアプリ名を指定すると、その分だけビルドする
declare -A OUTPUTS=(
  [memo]=mabu-memo.apk [devtools]=mabu-devtools.apk [focus]=mabu-focus.apk
  [sensors]=mabu-sensors.apk [calc]=mabu-calc.apk [money]=mabu-money.apk
  [habit]=mabu-habit.apk [lottery]=mabu-lottery.apk [sound]=mabu-sound.apk
  [image]=mabu-image.apk [text]=mabu-text.apk [health]=mabu-health.apk
  [flashcard]=mabu-flashcard.apk [counter]=mabu-counter.apk
  [palette]=mabu-palette.apk [disaster]=mabu-disaster.apk
  [countdown]=mabu-countdown.apk [reading]=mabu-reading.apk
  [cooking]=mabu-cooking.apk [diary]=mabu-diary.apk
  [recorder]=mabu-recorder.apk [train]=mabu-train.apk
  [probability]=mabu-probability.apk [worklog]=mabu-worklog.apk
  [moon]=mabu-moon.apk [kanji]=mabu-kanji.apk [typing]=mabu-typing.apk
  [reaction]=mabu-reaction.apk [reversi]=mabu-reversi.apk
  [daily]=mabu-daily.apk [tools]=mabu-tools.apk [body]=mabu-body.apk
  [play]=mabu-play.apk [record]=mabu-record.apk
  [sudoku]=mabu-sudoku.apk [minesweeper]=mabu-minesweeper.apk
  [shiritori]=mabu-shiritori.apk [loan]=mabu-loan.apk
  [barcode]=mabu-barcode.apk [morse]=mabu-morse.apk
  [constellation]=mabu-constellation.apk
)
if [ "$#" -gt 0 ]; then
  TARGETS=("$@")
else
  TARGETS=(memo devtools focus sensors calc money habit lottery sound image text health flashcard counter palette disaster countdown reading cooking diary recorder train probability worklog moon kanji typing reaction reversi daily tools body play record sudoku minesweeper shiritori loan barcode morse constellation)
fi
for app in "${TARGETS[@]}"; do
  build_app "$app" "${OUTPUTS[$app]}"
done
echo "ALL BUILT"
ls -lh dist/
