package jp.mabu.daily.memo;

// 📌 メモのチェックリスト処理（Android非依存・テスト可能）
public final class MemoLogic {
    private MemoLogic() {
    }

    // 💡 チェック済み数と総数を数える
    public static int[] checklistProgress(String body) {
        int done = 0;
        int total = 0;
        if (body == null) {
            return new int[] {0, 0};
        }
        for (String line : body.split("\n", -1)) {
            String trimmed = line.trim();
            if (trimmed.startsWith("☑")) {
                done++;
                total++;
            } else if (trimmed.startsWith("☐")) {
                total++;
            }
        }
        return new int[] {done, total};
    }

    // 💡 指定行のチェックを切り替える
    public static String toggleLine(String body, int lineIndex) {
        String[] lines = body.split("\n", -1);
        if (lineIndex < 0 || lineIndex >= lines.length) {
            return body;
        }
        String line = lines[lineIndex];
        if (line.contains("☐")) {
            lines[lineIndex] = line.replaceFirst("☐", "☑");
        } else if (line.contains("☑")) {
            lines[lineIndex] = line.replaceFirst("☑", "☐");
        }
        return String.join("\n", lines);
    }

    // 💡 一覧用のプレビューを作る
    public static String preview(String body, int maxLength) {
        if (body == null) {
            return "";
        }
        String flat = body.replaceAll("\\s+", " ").trim();
        if (flat.length() <= maxLength) {
            return flat;
        }
        return flat.substring(0, maxLength) + "…";
    }

    public static boolean isCheckLine(String line) {
        String trimmed = line.trim();
        return trimmed.startsWith("☐") || trimmed.startsWith("☑");
    }

    public static boolean isChecked(String line) {
        return line.trim().startsWith("☑");
    }
}
