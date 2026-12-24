package jp.mabu.tools.text;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

// 📌 文章整形処理（Android非依存・テスト可能）
public final class TextLogic {
    private TextLogic() {
    }

    // 💡 ひらがな→カタカナ
    public static String toKatakana(String input) {
        StringBuilder out = new StringBuilder();
        for (char c : input.toCharArray()) {
            if (c >= 'ぁ' && c <= 'ゖ') {
                out.append((char) (c + 0x60));
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    // 💡 カタカナ→ひらがな（長音符はそのまま）
    public static String toHiragana(String input) {
        StringBuilder out = new StringBuilder();
        for (char c : input.toCharArray()) {
            if (c >= 'ァ' && c <= 'ヶ') {
                out.append((char) (c - 0x60));
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    // 💡 全角英数・記号→半角
    public static String toHalfWidth(String input) {
        StringBuilder out = new StringBuilder();
        for (char c : input.toCharArray()) {
            if (c >= '！' && c <= '～') {
                out.append((char) (c - 0xFEE0));
            } else if (c == '　') {
                out.append(' ');
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    // 💡 半角英数・記号→全角
    public static String toFullWidth(String input) {
        StringBuilder out = new StringBuilder();
        for (char c : input.toCharArray()) {
            if (c >= '!' && c <= '~') {
                out.append((char) (c + 0xFEE0));
            } else if (c == ' ') {
                out.append('　');
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    // 💡 重複行を消す（順序は保つ・空行は1つに）
    public static String dedupeLines(String input) {
        LinkedHashSet<String> seen = new LinkedHashSet<>();
        for (String line : input.split("\n", -1)) {
            seen.add(line);
        }
        return String.join("\n", seen);
    }

    public static String sortLines(String input, boolean reverse) {
        List<String> lines = new ArrayList<>();
        for (String line : input.split("\n", -1)) {
            if (!line.trim().isEmpty()) {
                lines.add(line);
            }
        }
        Collections.sort(lines);
        if (reverse) {
            Collections.reverse(lines);
        }
        return String.join("\n", lines);
    }

    // 💡 行頭・行末の空白と連続空行を整える
    public static String trimLines(String input) {
        StringBuilder out = new StringBuilder();
        boolean lastBlank = true;
        for (String line : input.split("\n", -1)) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                if (!lastBlank) {
                    out.append('\n');
                    lastBlank = true;
                }
                continue;
            }
            if (out.length() > 0 && !lastBlank) {
                out.append('\n');
            } else if (out.length() > 0 && lastBlank
                    && out.charAt(out.length() - 1) != '\n') {
                out.append('\n');
            }
            out.append(trimmed);
            lastBlank = false;
        }
        return out.toString().trim();
    }

    // 💡 Discord向け装飾
    public static String discordQuote(String input) {
        StringBuilder out = new StringBuilder();
        String[] lines = input.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            out.append("> ").append(lines[i]);
            if (i < lines.length - 1) {
                out.append('\n');
            }
        }
        return out.toString();
    }

    public static String discordCodeBlock(String input) {
        return "```\n" + input + "\n```";
    }

    public static String discordSpoiler(String input) {
        return "||" + input + "||";
    }

    // 💡 番号付きリスト化
    public static String numberedList(String input) {
        StringBuilder out = new StringBuilder();
        int number = 1;
        for (String line : input.split("\n", -1)) {
            if (line.trim().isEmpty()) {
                continue;
            }
            if (number > 1) {
                out.append('\n');
            }
            out.append(number++).append(". ").append(line.trim());
        }
        return out.toString();
    }
}
