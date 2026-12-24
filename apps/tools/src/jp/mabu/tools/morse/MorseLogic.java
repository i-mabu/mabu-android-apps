package jp.mabu.tools.morse;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

// 📌 モールス信号の変換（英数字と和文）
public final class MorseLogic {
    private static final Map<Character, String> TABLE = new HashMap<>();
    private static final Map<String, Character> REVERSE = new HashMap<>();

    static {
        String[][] pairs = {
            {"A", ".-"}, {"B", "-..."}, {"C", "-.-."}, {"D", "-.."},
            {"E", "."}, {"F", "..-."}, {"G", "--."}, {"H", "...."},
            {"I", ".."}, {"J", ".---"}, {"K", "-.-"}, {"L", ".-.."},
            {"M", "--"}, {"N", "-."}, {"O", "---"}, {"P", ".--."},
            {"Q", "--.-"}, {"R", ".-."}, {"S", "..."}, {"T", "-"},
            {"U", "..-"}, {"V", "...-"}, {"W", ".--"}, {"X", "-..-"},
            {"Y", "-.--"}, {"Z", "--.."}, {"1", ".----"}, {"2", "..---"},
            {"3", "...--"}, {"4", "....-"}, {"5", "....."}, {"6", "-...."},
            {"7", "--..."}, {"8", "---.."}, {"9", "----."}, {"0", "-----"},
            {"ア", "--.--"}, {"イ", ".-"}, {"ウ", "..-"}, {"エ", "-.---"},
            {"オ", ".-..."}, {"カ", ".-.."}, {"キ", "-.-.."}, {"ク", "...-"},
            {"ケ", "-.--"}, {"コ", "----"}, {"サ", "-.-.-"}, {"シ", "--.-."},
            {"ス", "---.-"}, {"セ", ".---."}, {"ソ", "---."}, {"タ", "-."},
            {"チ", "..-."}, {"ツ", ".--."}, {"テ", ".-.--"}, {"ト", "..-.."},
            {"ナ", ".-."}, {"ニ", "-.-."}, {"ヌ", "...."}, {"ネ", "--.-"},
            {"ノ", "..--"}, {"ハ", "-..."}, {"ヒ", "--..-"}, {"フ", "--.."},
            {"ヘ", "."}, {"ホ", "-.."}, {"マ", "-..-"}, {"ミ", "..-.-"},
            {"ム", "-"}, {"メ", "-...-"}, {"モ", "-..-."}, {"ヤ", ".--"},
            {"ユ", "-..--"}, {"ヨ", "--"}, {"ラ", "..."}, {"リ", "--."},
            {"ル", "-.--."}, {"レ", "---"}, {"ロ", ".-.-"}, {"ワ", "-.-"},
            {"ヲ", ".---"}, {"ン", ".-.-."},
        };
        for (String[] pair : pairs) {
            TABLE.put(pair[0].charAt(0), pair[1]);
            REVERSE.putIfAbsent(pair[1], pair[0].charAt(0));
        }
    }

    private MorseLogic() {
    }

    // 💡 文字列をモールス符号へ（単語の区切りは /）
    public static String encode(String text) {
        StringBuilder result = new StringBuilder();
        for (char ch : text.toUpperCase(Locale.ROOT).toCharArray()) {
            if (ch == ' ' || ch == '　') {
                result.append(" / ");
            } else if (TABLE.containsKey(ch)) {
                if (result.length() > 0
                        && !result.toString().endsWith(" ")) {
                    result.append(' ');
                }
                result.append(TABLE.get(ch));
            }
        }
        return result.toString().trim();
    }

    // 💡 モールス符号を文字列へ
    public static String decode(String morse) {
        StringBuilder result = new StringBuilder();
        for (String token : morse.trim().split("\\s+")) {
            if (token.equals("/")) {
                result.append(' ');
            } else if (REVERSE.containsKey(token)) {
                result.append(REVERSE.get(token));
            } else if (!token.isEmpty()) {
                result.append('?');
            }
        }
        return result.toString();
    }
}
