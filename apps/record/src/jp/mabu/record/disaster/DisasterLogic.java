package jp.mabu.record.disaster;

import java.util.Locale;

// 📌 防災計算（Android非依存・テスト可能）
public final class DisasterLogic {
    private DisasterLogic() {
    }

    // 💡 マグニチュードから地震エネルギー（log10 E = 1.5M + 4.8）
    public static String earthquakeEnergy(double magnitude) {
        double joules = Math.pow(10, 1.5 * magnitude + 4.8);
        double tntTons = joules / 4.184e9;
        return String.format(Locale.JAPAN,
                "M%.1f のエネルギー%n約 %.3g ジュール%nTNT換算で約 %,.0f トン",
                magnitude, joules, tntTons);
    }

    // 💡 Mが1増えるとエネルギーは約32倍、0.2で約2倍
    public static String magnitudeComparison(double from, double to) {
        double ratio = Math.pow(10, 1.5 * (to - from));
        return String.format(Locale.JAPAN,
                "M%.1f は M%.1f の約 %,.1f 倍のエネルギーです", to, from, ratio);
    }

    // 📌 モールス信号
    public static String toMorse(String input) {
        StringBuilder out = new StringBuilder();
        for (char c : input.toUpperCase(Locale.ROOT).toCharArray()) {
            String code = morseOf(c);
            if (code != null) {
                if (out.length() > 0) {
                    out.append(' ');
                }
                out.append(code);
            } else if (c == ' ') {
                out.append(" / ");
            }
        }
        return out.toString();
    }

    private static String morseOf(char c) {
        switch (c) {
            case 'A': return ".-";
            case 'B': return "-...";
            case 'C': return "-.-.";
            case 'D': return "-..";
            case 'E': return ".";
            case 'F': return "..-.";
            case 'G': return "--.";
            case 'H': return "....";
            case 'I': return "..";
            case 'J': return ".---";
            case 'K': return "-.-";
            case 'L': return ".-..";
            case 'M': return "--";
            case 'N': return "-.";
            case 'O': return "---";
            case 'P': return ".--.";
            case 'Q': return "--.-";
            case 'R': return ".-.";
            case 'S': return "...";
            case 'T': return "-";
            case 'U': return "..-";
            case 'V': return "...-";
            case 'W': return ".--";
            case 'X': return "-..-";
            case 'Y': return "-.--";
            case 'Z': return "--..";
            case '0': return "-----";
            case '1': return ".----";
            case '2': return "..---";
            case '3': return "...--";
            case '4': return "....-";
            case '5': return ".....";
            case '6': return "-....";
            case '7': return "--...";
            case '8': return "---..";
            case '9': return "----.";
            default: return null;
        }
    }
}
