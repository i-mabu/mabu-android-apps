#!/usr/bin/env python3
# 🔐 全アプリのマニフェスト権限を許可リストで監査する
# 💡 通信権限なし・最小権限という約束をビルド前に機械的に守る
import glob
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

# 💡 用途をREADMEへ明記済みの権限だけを許可する
ALLOWED = {
    "android.permission.FLASHLIGHT",
    "android.permission.POST_NOTIFICATIONS",
    "android.permission.RECORD_AUDIO",
    "android.permission.VIBRATE",
    "android.permission.WAKE_LOCK",
    "android.permission.WRITE_EXTERNAL_STORAGE",
}


def main() -> int:
    manifests = sorted(glob.glob(os.path.join(ROOT, "apps", "*", "AndroidManifest.xml")))
    if not manifests:
        print("AndroidManifest.xml が見つかりません", file=sys.stderr)
        return 1
    problems = []
    checked = 0
    for path in manifests:
        text = open(path, encoding="utf-8").read()
        for name in re.findall(r'<uses-permission[^>]*android:name="([^"]+)"', text):
            checked += 1
            if name not in ALLOWED:
                problems.append(f"{os.path.relpath(path, ROOT)}: {name}")
    if problems:
        print("許可リスト外の権限があります:", file=sys.stderr)
        for problem in problems:
            print(f"  {problem}", file=sys.stderr)
        return 1
    print(f"permission audit ok: {len(manifests)} manifests, {checked} permissions")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
