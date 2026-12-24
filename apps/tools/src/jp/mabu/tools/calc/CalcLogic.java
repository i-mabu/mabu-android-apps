package jp.mabu.tools.calc;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

// 📌 計算処理（Android非依存・テスト可能）
public final class CalcLogic {
    private CalcLogic() {
    }

    public static String yen(double value) {
        return String.format(Locale.JAPAN, "%,.0f円", value);
    }

    // 💡 税込・税抜
    public static String taxIncluded(double price, double rate) {
        double tax = Math.floor(price * rate + 1e-9);
        return "税込: " + yen(price + tax) + "\n消費税: " + yen(tax)
                + "\n税抜: " + yen(price);
    }

    public static String taxExcluded(double price, double rate) {
        double base = Math.floor(price / (1 + rate) + 1e-9);
        return "税抜: " + yen(base) + "\n消費税: " + yen(price - base)
                + "\n税込: " + yen(price);
    }

    // 💡 割り勘（100円単位で集める場合は幹事の差額も出す）
    public static String split(double total, int people, boolean roundUp100) {
        if (people <= 0) {
            throw new IllegalArgumentException("人数は1人以上で入力してください");
        }
        double exact = total / people;
        if (!roundUp100) {
            return "1人あたり: " + yen(Math.ceil(exact))
                    + "\n（端数切り上げ・合計 " + yen(Math.ceil(exact) * people) + "）";
        }
        double perPerson = Math.ceil(exact / 100.0) * 100;
        double collected = perPerson * people;
        return "1人あたり: " + yen(perPerson)
                + "\n集まる合計: " + yen(collected)
                + "\n差額: " + yen(collected - total)
                + "（幹事が調整・お釣り等）";
    }

    // 💡 割引
    public static String discount(double price, double percentOff) {
        double off = Math.floor(price * percentOff / 100.0);
        return "割引後: " + yen(price - off) + "\n割引額: " + yen(off);
    }

    // 📌 単位変換
    public static final String[] UNITS = {
        "km → m", "m → km", "kg → g", "g → kg", "℃ → ℉", "℉ → ℃",
        "GB → MB", "MB → GB", "時間 → 分", "分 → 時間",
        "坪 → ㎡", "㎡ → 坪", "インチ → cm", "cm → インチ"
    };

    public static String convert(int unitIndex, double value) {
        double result;
        String unit;
        switch (unitIndex) {
            case 0: result = value * 1000; unit = "m"; break;
            case 1: result = value / 1000; unit = "km"; break;
            case 2: result = value * 1000; unit = "g"; break;
            case 3: result = value / 1000; unit = "kg"; break;
            case 4: result = value * 9 / 5 + 32; unit = "℉"; break;
            case 5: result = (value - 32) * 5 / 9; unit = "℃"; break;
            case 6: result = value * 1024; unit = "MB"; break;
            case 7: result = value / 1024; unit = "GB"; break;
            case 8: result = value * 60; unit = "分"; break;
            case 9: result = value / 60; unit = "時間"; break;
            case 10: result = value * 3.305785; unit = "㎡"; break;
            case 11: result = value / 3.305785; unit = "坪"; break;
            case 12: result = value * 2.54; unit = "cm"; break;
            default: result = value / 2.54; unit = "インチ"; break;
        }
        return String.format(Locale.JAPAN, "%,.4f %s", result, unit)
                .replaceAll("\\.?0+ ", " ");
    }

    // 💡 日数差
    public static String daysBetween(String from, String to) {
        LocalDate start = LocalDate.parse(from.trim());
        LocalDate end = LocalDate.parse(to.trim());
        long days = ChronoUnit.DAYS.between(start, end);
        long weeks = Math.abs(days) / 7;
        long rest = Math.abs(days) % 7;
        return start + " → " + end + "\n差: " + days + " 日"
                + "（" + weeks + "週間" + (rest > 0 ? rest + "日" : "") + "）";
    }

    public static String daysFromToday(String date) {
        LocalDate target = LocalDate.parse(date.trim());
        long days = ChronoUnit.DAYS.between(LocalDate.now(), target);
        if (days == 0) {
            return target + " は今日です";
        }
        return target + (days > 0
                ? " まであと " + days + " 日"
                : " から " + (-days) + " 日経ちました");
    }

    public static double parseNumber(String input, String label) {
        try {
            return Double.parseDouble(input.trim().replace(",", ""));
        } catch (Exception e) {
            throw new IllegalArgumentException(label + "を数字で入力してください");
        }
    }
}
