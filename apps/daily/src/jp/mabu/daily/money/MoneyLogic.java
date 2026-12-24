package jp.mabu.daily.money;

import java.util.Locale;

// 📌 お小遣い帳の集計処理（Android非依存・テスト可能）
public final class MoneyLogic {
    public static final String[] CATEGORIES = {
        "食費", "交通", "日用品", "趣味", "サーバー・課金", "医療", "その他", "収入"
    };

    private MoneyLogic() {
    }

    public static String yen(long value) {
        return String.format(Locale.JAPAN, "%,d円", value);
    }

    public static String signedYen(long value) {
        return (value > 0 ? "+" : "") + yen(value);
    }

    // 💡 CSVの1行（カンマと引用符を逃がす）
    public static String csvRow(String date, String category, long amount, String memo) {
        return escape(date) + "," + escape(category) + "," + amount + "," + escape(memo);
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    // 💡 今月の残り日数と1日あたり使える額
    public static String dailyBudget(long balance, int dayOfMonth, int daysInMonth) {
        int remainingDays = Math.max(1, daysInMonth - dayOfMonth + 1);
        long perDay = balance / remainingDays;
        return "今月あと " + remainingDays + " 日・1日あたり "
                + yen(perDay) + " まで";
    }
}
