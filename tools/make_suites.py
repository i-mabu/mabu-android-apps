# 📌 単体アプリ29本を用途別の5本にまとめた版を生成する
import os
import shutil
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_assets import APPS, FONT, make_icon  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
APP_INFO = {app[0]: app for app in APPS}

# 📌 まとめ方（フォルダ, 表示名, アイコン文字, 色, 中身）
SUITES = [
    ("daily", "まぶ日常", "暮", (245, 158, 11),
     ["memo", "money", "habit", "diary", "countdown", "reading"]),
    ("tools", "まぶ道具箱", "箱", (56, 189, 248),
     ["devtools", "calc", "text", "palette", "cooking", "probability", "loan", "barcode", "morse"]),
    ("body", "まぶ体と集中", "体", (52, 211, 153),
     ["focus", "health", "sound", "sensors", "reaction", "typing"]),
    ("play", "まぶ学びと遊び", "遊", (244, 114, 182),
     ["flashcard", "kanji", "lottery", "counter", "reversi", "moon", "sudoku", "minesweeper", "shiritori", "constellation"]),
    ("record", "まぶ記録と備え", "備", (248, 113, 113),
     ["image", "recorder", "disaster", "train", "worklog"]),
]

VERSION_CODE = 7
VERSION_NAME = "1.6.0"


def home_activity(suite, name, accent, members):
    buttons = []
    for member in members:
        label = APP_INFO[member][1]
        buttons.append(f'''        Button {member}Button = Ui.button(card, "{label}", ACCENT, false);
        {member}Button.setTextSize(18);
        {member}Button.setMinHeight(Ui.dp(this, 60));
        {member}Button.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.{suite}.{member}.MainActivity.class)));''')
    return f'''package jp.mabu.{suite};

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

import jp.mabu.common.Ui;

// 📌 {name}（まとめ版の入口）
public class MainActivity extends Activity {{
    private static final int ACCENT = Color.rgb({accent[0]}, {accent[1]}, {accent[2]});

    @Override
    protected void onCreate(Bundle savedInstanceState) {{
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "{name}",
                "{len(members)}本のアプリを1つにまとめました。使いたいものを選んでください。",
                ACCENT);
        LinearLayout card = Ui.card(root);
{chr(10).join(buttons)}
    }}
}}
'''


def manifest(suite, name, members, permissions):
    def perm_line(p):
        # 💡 "権限|maxSdk" 形式を単体版と同じく属性へ展開する
        if "|" in p:
            name, max_sdk = p.split("|")
            return (f'    <uses-permission android:name="{name}"'
                    f' android:maxSdkVersion="{max_sdk}" />')
        return f'    <uses-permission android:name="{p}" />'

    perm_lines = "\n".join(perm_line(p) for p in permissions)
    activities = []
    for member in members:
        label = APP_INFO[member][1]
        activities.append(f'''        <activity
            android:name=".{member}.MainActivity"
            android:label="{label}"
            android:exported="false"
            android:configChanges="orientation|screenSize|keyboardHidden" />''')
    provider = ""
    if "recorder" in members:
        provider = f'''
        <provider
            android:name=".recorder.RecordingProvider"
            android:authorities="jp.mabu.{suite}.files"
            android:exported="true"
            android:grantUriPermissions="true" />'''
    return f'''<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="jp.mabu.{suite}"
    android:versionCode="{VERSION_CODE}"
    android:versionName="{VERSION_NAME}">
{perm_lines}
    <application
        android:label="@string/app_name"
        android:icon="@mipmap/ic_launcher"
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
{chr(10).join(activities)}{provider}
    </application>
</manifest>
'''


def main():
    for suite, name, char, accent, members in SUITES:
        base = os.path.join(ROOT, "apps", suite)
        src_root = os.path.join(base, "src", "jp", "mabu", suite)
        if os.path.isdir(src_root):
            shutil.rmtree(src_root)
        os.makedirs(src_root)
        permissions = []
        for member in members:
            for permission in APP_INFO[member][5]:
                if permission not in permissions:
                    permissions.append(permission)
            member_src = os.path.join(
                ROOT, "apps", member, "src", "jp", "mabu", member)
            dest = os.path.join(src_root, member)
            os.makedirs(dest)
            for filename in os.listdir(member_src):
                if not filename.endswith(".java"):
                    continue
                with open(os.path.join(member_src, filename),
                          encoding="utf-8") as f:
                    source = f.read()
                source = source.replace(
                    f"package jp.mabu.{member};",
                    f"package jp.mabu.{suite}.{member};", 1)
                with open(os.path.join(dest, filename), "w",
                          encoding="utf-8") as f:
                    f.write(source)
        with open(os.path.join(src_root, "MainActivity.java"), "w",
                  encoding="utf-8") as f:
            f.write(home_activity(suite, name, accent, members))
        with open(os.path.join(base, "AndroidManifest.xml"), "w",
                  encoding="utf-8") as f:
            f.write(manifest(suite, name, members, permissions))
        values = os.path.join(base, "res", "values")
        os.makedirs(values, exist_ok=True)
        with open(os.path.join(values, "strings.xml"), "w",
                  encoding="utf-8") as f:
            f.write(f'''<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">{name}</string>
</resources>
''')
        if FONT is not None:
            for folder, size in [("mipmap-mdpi", 48), ("mipmap-hdpi", 72),
                                 ("mipmap-xhdpi", 96), ("mipmap-xxhdpi", 144),
                                 ("mipmap-xxxhdpi", 192)]:
                icon_dir = os.path.join(base, "res", folder)
                os.makedirs(icon_dir, exist_ok=True)
                make_icon(os.path.join(icon_dir, "ic_launcher.png"),
                          char, accent, size)
        print("suite", suite, len(members), "apps")


if __name__ == "__main__":
    main()
