# まぶ Android アプリ集

[English](README.md) | [日本語](README.ja.md)


[![Build APKs](https://github.com/i-mabu/mabu-android-apps/actions/workflows/build.yml/badge.svg)](https://github.com/i-mabu/mabu-android-apps/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

![アイコン一覧](docs/icons.png)

オフラインで動く、軽い便利アプリ36本と、それを用途別にまとめた5本です。広告なし・アカウントなし・通信なし。

## まとめ版（おすすめ）

36本を用途別に5本へまとめた版です。入れるのはこの5本だけで全部使えます。
単体版もそのまま残してあるので、好きなものだけ入れることもできます。

| APK | アプリ | 中身 |
| --- | --- | --- |
| `mabu-daily.apk` | まぶ日常 | メモ・お小遣い帳・習慣・日記・カウントダウン・読書 |
| `mabu-tools.apk` | まぶ道具箱 | 開発ツール・計算・文章整形・色見本・料理換算・確率・ローン計算・バーコード・モールス信号 |
| `mabu-body.apk` | まぶ体と集中 | 集中タイマー・健康・サウンド・センサー・反射神経・タイピング |
| `mabu-play.apk` | まぶ学びと遊び | 単語帳・漢字クイズ・抽選・カウンター・リバーシ・月齢・数独・マインスイーパー・しりとり・星座 |
| `mabu-record.apk` | まぶ記録と備え | 画像・録音・防災・電車メモ・作業ログ |

まとめ版のソースは `tools/make_suites.py` が単体版から生成します。
データは端末の中だけに保存されます。Android 8.0（API 26）以上。

APKは [Releases](https://github.com/i-mabu/mabu-android-apps/releases) からダウンロードできます。

## アプリ一覧

| APK | アプリ | できること |
| --- | --- | --- |
| `mabu-memo.apk` | まぶメモ | クイックメモ、検索、ピン留め、買い物・持ち物・やることテンプレート、タップで切り替えるチェックリスト表示、コピー・共有 |
| `mabu-devtools.apk` | まぶ開発ツール | Discord Snowflake分解、Unix時刻変換、JSON整形・圧縮、Base64・URL変換、SHA-256/1、UUID・パスワード生成、色変換（HEX/RGB/HSL＋プレビュー）、文字数（Discord 2000字の残り付き） |
| `mabu-focus.apk` | まぶ集中タイマー | 集中・休憩・寝落ちプリセット、円形プログレス、終了予定時刻、音・振動・通知、画面を消さない設定、今日の合計と完了回数の記録 |
| `mabu-sensors.apk` | まぶセンサー | 懐中電灯、SOS点滅、画面ライト、コンパス（16方位）、水準器、明るさ・気圧、バッテリー・空き容量などの端末情報 |
| `mabu-calc.apk` | まぶ計算 | 税込・税抜（8%/10%）、割り勘（100円単位で集める場合の差額付き）、割引、単位変換、日数計算 |
| `mabu-money.apk` | まぶお小遣い帳 | 収入・支出の記録、今月の収支とカテゴリ別集計、予算の残りと1日あたりの目安、CSVコピー・共有 |
| `mabu-habit.apk` | まぶ習慣 | 習慣の追加（プリセット付き）、今日のチェック、連続記録、直近7日の達成状況 |
| `mabu-lottery.apk` | まぶ抽選 | ルーレットで1人選ぶ、順番決め、チーム分け、サイコロ、コイン、ランダムな数字、おみくじ |
| `mabu-sound.apk` | まぶサウンド | メトロノーム（タップでBPM測定・拍子切替）、基準音（A4=440Hz）、環境ノイズ（ホワイト/ピンク/ブラウン/雨っぽい・スリープタイマー） |
| `mabu-image.apk` | まぶ画像 | 画像の回転・反転、モノクロ/セピア/色反転/明るさ/鮮やかさ、横幅指定の縮小、JPEG品質指定、ギャラリー保存・共有 |
| `mabu-text.apk` | まぶ文章整形 | ひらがな⇔カタカナ、全角⇔半角、重複行削除、行の並び替え、空白整理、番号リスト化、Discord引用・コードブロック・スポイラー、置換 |
| `mabu-health.apk` | まぶ健康 | 水分記録（目標と進み具合）、BMI計算、睡眠サイクル（90分周期の就寝・起床候補） |
| `mabu-flashcard.apk` | まぶ単語帳 | めくって覚えるカード、シャッフル、覚えた管理、まとめて追加、英単語サンプル |
| `mabu-counter.apk` | まぶカウンター | 複数カウンター、大きな±ボタン、刻み幅切替、合計表示 |
| `mabu-palette.apk` | まぶ色見本 | 基準色からの配色生成（類似色・補色・三色・同系色）、WCAGコントラスト確認、お気に入り |
| `mabu-disaster.apk` | まぶ防災 | 緊急メモ、持ち出しチェック、地震エネルギー計算、SOSモールス（振動・画面点滅） |
| `mabu-countdown.apk` | まぶカウントダウン | 予定・誕生日までの日数、毎年繰り返し対応、近い順に表示 |
| `mabu-reading.apk` | まぶ読書 | 本の記録（読みたい・読書中・読了）、ページ進捗、★評価、メモ |
| `mabu-cooking.apk` | まぶ料理換算 | 大さじ・小さじ・カップ⇄ml、材料の重さ、人数倍率、オーブン温度 |
| `mabu-diary.apk` | まぶ日記 | 気分と一緒に日記、検索、連続記録、文字数 |
| `mabu-recorder.apk` | まぶ録音 | ボイスメモの録音・再生・共有・削除 |
| `mabu-train.apk` | まぶ電車メモ | よく乗る電車の時刻を登録し、次発までの分を表示（30秒ごと更新） |
| `mabu-probability.apk` | まぶ確率 | ガチャ排出率と回数から当たる確率、期待値、90%/99%に必要な回数、連続の確率 |
| `mabu-worklog.apk` | まぶ作業ログ | 作業の開始・停止を記録し、今日の合計を作業ごとに集計 |
| `mabu-moon.apk` | まぶ月齢 | 月齢・満ち欠けの図・輝面比、次の満月・新月まで、日付指定 |
| `mabu-kanji.apk` | まぶ漢字クイズ | 難読漢字の読み方4択クイズ40問、スコアと最高連続正解 |
| `mabu-typing.apk` | まぶタイピング | 英語のお題を打ってWPMと正確さを計測、最高記録 |
| `mabu-reaction.apk` | まぶ反射神経 | 緑になったらタップ、反応速度と平均・自己ベスト |
| `mabu-reversi.apk` | まぶリバーシ | CPU対戦リバーシ（あなたは黒、置ける場所表示、パス対応） |
| `mabu-sudoku.apk` | まぶ数独 | 難易度3段階の数独、答え合わせ付き |
| `mabu-minesweeper.apk` | まぶマインスイーパー | 9×9・地雷10個、長押しで旗、最初の一手は安全 |
| `mabu-shiritori.apk` | まぶしりとり | CPU対戦しりとり（ひらがな入力） |
| `mabu-loan.apk` | まぶローン計算 | 元利均等返済の毎月額・総額・残高推移 |
| `mabu-barcode.apk` | まぶバーコード | Code 39バーコード生成（チェック文字付き） |
| `mabu-morse.apk` | まぶモールス信号 | 英数字・カタカナと符号の相互変換、振動再生 |
| `mabu-constellation.apk` | まぶ星座 | 誕生日から星座判定と今日の占い |

## インストール

1. APKをスマホへ送って開きます。
2. 「提供元不明のアプリ」の許可を求められたら、開いたアプリ（ファイルマネージャー等）に許可してください。
3. Play ストアの審査は通っていません（直接配布のAPKです）。ソースはこのフォルダに全部あります。

タイマーはアプリを閉じても終了時刻を覚えているので、開き直せば正しい残り時間に戻ります。
ただしアプリが完全に終了させられている間は、終了の音・通知は出ません（画面を開いたままか、最近のアプリに残しておくのが確実です）。

コンパス・気圧・ライトは端末のセンサー次第で、非対応のものはその旨を表示します。

## ビルド

Gradleを使わず、Android SDK の道具（aapt2 / javac / d8 / zipalign / apksigner）だけでビルドします。
依存ライブラリはゼロで、Java のみです。

```sh
./build.sh
```

- `ANDROID_SDK`（または `ANDROID_HOME`）環境変数で SDK の場所を指定できます。
- 特定のアプリだけビルドする場合は `./build.sh memo habit` のように名前を渡します。
- アイコンとマニフェストは `tools/make_assets.py` が生成します。
- 純粋ロジック（変換・計算・チェックリスト）のテストがビルド前に走ります。
- 配布物（タグ時のRelease）は正式な配布署名鍵で署名します
  （証明書SHA-256: `10:D1:EC:1A:2C:1A:F5:F9:E5:9E:E4:4D:97:FE:A4:73:41:D6:02:67:34:C6:6F:F4:6E:33:C7:73:F2:42:89:8F`）。タグ時に鍵シークレットが
  未登録だとワークフローは失敗します。
- ローカルビルドの署名鍵は `signing/debug.keystore` に作られます。
  公開リポジトリへは鍵を含めないでください。正式鍵版はデバッグ署名の
  旧版から上書き更新できないため、一度アンインストールが必要です。

## 権限について

通信権限（INTERNET）を持つアプリはありません。使う権限は必要なものだけです。
`tools/check_permissions.py` がビルド前に全マニフェストを許可リストで監査します。

| アプリ | 権限 | 用途 |
| --- | --- | --- |
| まぶ集中タイマー | 通知・振動 | 終了のお知らせ |
| まぶセンサー | ライト・振動 | 懐中電灯とSOS点滅 |
| まぶ抽選 | 振動 | 結果が出たときの合図 |
| まぶカウンター | 振動 | 数えたときの合図 |
| まぶ防災 | 振動 | SOSモールス信号 |
| まぶ録音 | マイク | ボイスメモの録音 |
| まぶ反射神経 | 振動 | 結果が出たときの合図 |
| まぶモールス信号 | 振動 | 符号の振動再生 |
| まぶサウンド | スリープ抑止 | 再生中に止まらないように |
| まぶ画像 | ストレージ書き込み（Android 9以下） | ギャラリーへの保存 |

## 構成

```text
common/          全アプリ共通の見た目・部品（jp.mabu.common.Ui）
apps/memo/       まぶメモ
apps/devtools/   まぶ開発ツール
apps/focus/      まぶ集中タイマー
apps/sensors/    まぶセンサー
apps/calc/       まぶ計算
apps/money/      まぶお小遣い帳
apps/habit/      まぶ習慣
apps/lottery/    まぶ抽選
apps/sound/      まぶサウンド
apps/image/      まぶ画像
apps/text/       まぶ文章整形
apps/health/     まぶ健康
apps/flashcard/  まぶ単語帳
apps/counter/    まぶカウンター
apps/palette/    まぶ色見本
apps/disaster/   まぶ防災
apps/countdown/  まぶカウントダウン
apps/reading/    まぶ読書
apps/cooking/    まぶ料理換算
apps/diary/      まぶ日記
apps/recorder/   まぶ録音
apps/train/      まぶ電車メモ
apps/probability/ まぶ確率
apps/worklog/    まぶ作業ログ
apps/moon/       まぶ月齢
apps/kanji/      まぶ漢字クイズ
apps/typing/     まぶタイピング
apps/reaction/   まぶ反射神経
apps/reversi/    まぶリバーシ
apps/sudoku/     まぶ数独
apps/minesweeper/ まぶマインスイーパー
apps/shiritori/  まぶしりとり
apps/loan/       まぶローン計算
apps/barcode/    まぶバーコード
apps/morse/      まぶモールス信号
apps/constellation/ まぶ星座
apps/daily/      まぶ日常（まとめ版）
apps/tools/      まぶ道具箱（まとめ版）
apps/body/       まぶ体と集中（まとめ版）
apps/play/       まぶ学びと遊び（まとめ版）
apps/record/     まぶ記録と備え（まとめ版）
tests/           ロジックテスト
tools/           アイコン・マニフェスト生成
dist/            ビルド済みAPK
```

## ライセンス

[MIT License](LICENSE) です。
