#!/usr/bin/env python3
# 📌 アイコンとマニフェスト・文字列リソースを生成する
import os
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
FONT_CANDIDATES = [
    os.environ.get("MABU_FONT", ""),
    "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc",
    "/usr/share/fonts/truetype/noto/NotoSansCJK-Regular.ttc",
    "/usr/share/fonts/noto-cjk/NotoSansCJK-Regular.ttc",
]
FONT = next((f for f in FONT_CANDIDATES if f and os.path.exists(f)), None)

# 💡 アプリ定義（フォルダ名、表示名、パッケージ、記号、色、権限）
APPS = [
    ("memo", "まぶメモ", "jp.mabu.memo", "メ", (255, 196, 86), []),
    ("devtools", "まぶ開発ツール", "jp.mabu.devtools", "開", (94, 234, 212), []),
    ("focus", "まぶ集中タイマー", "jp.mabu.focus", "集", (167, 139, 250),
     ["android.permission.VIBRATE", "android.permission.POST_NOTIFICATIONS",
      "android.permission.WAKE_LOCK"]),
    ("sensors", "まぶセンサー", "jp.mabu.sensors", "方", (125, 211, 252),
     ["android.permission.FLASHLIGHT", "android.permission.VIBRATE"]),
    ("calc", "まぶ計算", "jp.mabu.calc", "算", (134, 239, 172), []),
    ("money", "まぶお小遣い帳", "jp.mabu.money", "円", (250, 204, 21), []),
    ("habit", "まぶ習慣", "jp.mabu.habit", "習", (249, 168, 212), []),
    ("lottery", "まぶ抽選", "jp.mabu.lottery", "抽", (251, 146, 60),
     ["android.permission.VIBRATE"]),
    ("sound", "まぶサウンド", "jp.mabu.sound", "音", (96, 165, 250),
     ["android.permission.WAKE_LOCK"]),
    ("image", "まぶ画像", "jp.mabu.image", "画", (232, 121, 249),
     ["android.permission.WRITE_EXTERNAL_STORAGE|28"]),
    ("text", "まぶ文章整形", "jp.mabu.text", "文", (163, 230, 53), []),
    ("health", "まぶ健康", "jp.mabu.health", "健", (52, 211, 153), []),
    ("flashcard", "まぶ単語帳", "jp.mabu.flashcard", "単", (129, 140, 248), []),
    ("counter", "まぶカウンター", "jp.mabu.counter", "数", (251, 113, 133),
     ["android.permission.VIBRATE"]),
    ("palette", "まぶ色見本", "jp.mabu.palette", "色", (192, 132, 252), []),
    ("disaster", "まぶ防災", "jp.mabu.disaster", "防", (248, 113, 113),
     ["android.permission.VIBRATE"]),
    ("countdown", "まぶカウントダウン", "jp.mabu.countdown", "日", (45, 212, 191), []),
    ("reading", "まぶ読書", "jp.mabu.reading", "読", (245, 158, 11), []),
    ("cooking", "まぶ料理換算", "jp.mabu.cooking", "料", (234, 88, 12), []),
    ("diary", "まぶ日記", "jp.mabu.diary", "記", (250, 204, 21), []),
    ("recorder", "まぶ録音", "jp.mabu.recorder", "録", (185, 28, 28),
     ["android.permission.RECORD_AUDIO"]),
    ("train", "まぶ電車メモ", "jp.mabu.train", "駅", (14, 165, 233), []),
    ("probability", "まぶ確率", "jp.mabu.probability", "確", (139, 92, 246), []),
    ("worklog", "まぶ作業ログ", "jp.mabu.worklog", "作", (5, 150, 105), []),
    ("moon", "まぶ月齢", "jp.mabu.moon", "月", (148, 163, 184), []),
    ("kanji", "まぶ漢字クイズ", "jp.mabu.kanji", "漢", (153, 27, 27), []),
    ("typing", "まぶタイピング", "jp.mabu.typing", "打", (6, 182, 212), []),
    ("reaction", "まぶ反射神経", "jp.mabu.reaction", "反", (251, 113, 133),
     ["android.permission.VIBRATE"]),
    ("reversi", "まぶリバーシ", "jp.mabu.reversi", "盤", (22, 163, 74), []),
    ("sudoku", "まぶ数独", "jp.mabu.sudoku", "独", (99, 102, 241), []),
    ("minesweeper", "まぶマインスイーパー", "jp.mabu.minesweeper", "雷", (239, 68, 68), []),
    ("shiritori", "まぶしりとり", "jp.mabu.shiritori", "尻", (236, 72, 153), []),
    ("loan", "まぶローン計算", "jp.mabu.loan", "貸", (14, 165, 233), []),
    ("barcode", "まぶバーコード", "jp.mabu.barcode", "条", (20, 184, 166), []),
    ("morse", "まぶモールス信号", "jp.mabu.morse", "符", (245, 158, 11),
     ["android.permission.VIBRATE"]),
    ("constellation", "まぶ星座", "jp.mabu.constellation", "星", (129, 140, 248), []),
]

SIZES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}


def make_icon(path, char, accent, size):
    # 💡 紺地に月と一文字のアイコン
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    radius = int(size * 0.22)
    d.rounded_rectangle([0, 0, size - 1, size - 1], radius=radius, fill=(15, 20, 32, 255))
    # 🌙 右上の月
    m = size * 0.16
    d.ellipse([size - m * 2.1, m * 0.7, size - m * 0.7, m * 2.1], fill=accent + (255,))
    d.ellipse([size - m * 2.5, m * 0.45, size - m * 1.1, m * 1.85], fill=(15, 20, 32, 255))
    font = ImageFont.truetype(FONT, int(size * 0.52))
    bbox = d.textbbox((0, 0), char, font=font)
    w, h = bbox[2] - bbox[0], bbox[3] - bbox[1]
    d.text(((size - w) / 2 - bbox[0], (size - h) / 2 - bbox[1] + size * 0.04),
           char, font=font, fill=(242, 244, 248, 255))
    # 💡 下辺のアクセント線
    d.rounded_rectangle([size * 0.28, size * 0.86, size * 0.72, size * 0.90],
                        radius=size * 0.02, fill=accent + (255,))
    img.save(path)


def main():
    if FONT is None:
        # 💡 日本語フォントが無い環境では、コミット済みアイコンをそのまま使う
        print("Japanese font not found: skipping icon generation")
        # 💡 マニフェストと文字列だけは生成する
        for folder, name, package, char, accent, permissions in APPS:
            write_manifest(folder, name, package, permissions)
        return
    for folder, name, package, char, accent, permissions in APPS:
        base = os.path.join(ROOT, "apps", folder)
        for density, size in SIZES.items():
            out_dir = os.path.join(base, "res", f"mipmap-{density}")
            os.makedirs(out_dir, exist_ok=True)
            make_icon(os.path.join(out_dir, "ic_launcher.png"), char, accent, size)
        write_manifest(folder, name, package, permissions)
        print("generated", folder)


def write_manifest(folder, name, package, permissions):
        base = os.path.join(ROOT, "apps", folder)
        values = os.path.join(base, "res", "values")
        os.makedirs(values, exist_ok=True)
        with open(os.path.join(values, "strings.xml"), "w", encoding="utf-8") as f:
            f.write('<?xml version="1.0" encoding="utf-8"?>\n'
                    f'<resources><string name="app_name">{name}</string></resources>\n')
        def perm_line(p):
            if "|" in p:
                name, max_sdk = p.split("|")
                return (f'    <uses-permission android:name="{name}"'
                        f' android:maxSdkVersion="{max_sdk}" />')
            return f'    <uses-permission android:name="{p}" />'
        perms = "\n".join(perm_line(p) for p in permissions)
        manifest = f'''<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="{package}"
    android:versionCode="6"
    android:versionName="1.5.0">
{perms}
    <uses-sdk android:minSdkVersion="26" android:targetSdkVersion="34" />
    <application
        android:label="@string/app_name"
        android:icon="@mipmap/ic_launcher"
        android:theme="@android:style/Theme.Material.NoActionBar"
        android:allowBackup="true"
        android:supportsRtl="true">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:configChanges="orientation|screenSize|keyboardHidden">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
'''
        with open(os.path.join(base, "AndroidManifest.xml"), "w", encoding="utf-8") as f:
            f.write(manifest)


if __name__ == "__main__":
    main()
