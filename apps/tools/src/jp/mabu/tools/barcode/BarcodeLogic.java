package jp.mabu.tools.barcode;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

// 📌 Code 39 バーコードの符号化
public final class BarcodeLogic {
    // 💡 各文字の太さパターン（1=細い 2=太い、棒と隙間が交互）
    private static final Map<Character, String> PATTERNS = new HashMap<>();
    private static final String VALUES = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ-. $/+%";

    static {
        String[] patterns = {
            "111221211", "211211112", "112211112", "212211111", "111221112",
            "211221111", "112221111", "111211212", "211211211", "112211211",
            "211112112", "112112112", "212112111", "111122112", "211122111",
            "112122111", "111112212", "211112211", "112112211", "111122211",
            "211111122", "112111122", "212111121", "111121122", "211121121",
            "112121121", "111111222", "211111221", "112111221", "111121221",
            "221111112", "122111112", "222111111", "121121112", "221121111",
            "122121111", "121111212", "221111211", "122111211", "121212111",
            "121211121", "121112121", "111212121",
        };
        for (int i = 0; i < VALUES.length(); i++) {
            PATTERNS.put(VALUES.charAt(i), patterns[i]);
        }
        PATTERNS.put('*', "121121211");
    }

    private BarcodeLogic() {
    }

    public static boolean isValid(String text) {
        if (text.isEmpty()) {
            return false;
        }
        for (char ch : text.toUpperCase(Locale.ROOT).toCharArray()) {
            if (!PATTERNS.containsKey(ch) || ch == '*') {
                return false;
            }
        }
        return true;
    }

    // 💡 モジュラス43のチェック文字
    public static char checkChar(String text) {
        int sum = 0;
        for (char ch : text.toUpperCase(Locale.ROOT).toCharArray()) {
            sum += VALUES.indexOf(ch);
        }
        return VALUES.charAt(sum % 43);
    }

    // 💡 開始・終了記号とチェック文字を含む太さの並び
    public static String encode(String text) {
        String upper = text.toUpperCase(Locale.ROOT);
        String full = "*" + upper + checkChar(upper) + "*";
        StringBuilder result = new StringBuilder();
        for (char ch : full.toCharArray()) {
            if (result.length() > 0) {
                result.append('1');
            }
            result.append(PATTERNS.get(ch));
        }
        return result.toString();
    }
}
