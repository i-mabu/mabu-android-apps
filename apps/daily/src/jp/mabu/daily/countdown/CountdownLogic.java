package jp.mabu.daily.countdown;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// 📌 カウントダウン計算（Android非依存・テスト可能）
public final class CountdownLogic {
    private CountdownLogic() {
    }

    // 💡 毎年繰り返す予定の次回日付（今年が過ぎていたら来年）
    public static LocalDate nextYearly(LocalDate date, LocalDate today) {
        LocalDate candidate;
        try {
            candidate = LocalDate.of(today.getYear(), date.getMonth(), date.getDayOfMonth());
        } catch (Exception e) {
            // 💡 2月29日は平年では2月28日にする
            candidate = LocalDate.of(today.getYear(), date.getMonth(), 28);
        }
        if (candidate.isBefore(today)) {
            try {
                candidate = LocalDate.of(today.getYear() + 1,
                        date.getMonth(), date.getDayOfMonth());
            } catch (Exception e) {
                candidate = LocalDate.of(today.getYear() + 1, date.getMonth(), 28);
            }
        }
        return candidate;
    }

    public static String describe(LocalDate target, LocalDate today) {
        long days = ChronoUnit.DAYS.between(today, target);
        if (days == 0) {
            return "今日です 🎉";
        }
        if (days == 1) {
            return "明日です";
        }
        if (days > 1) {
            long weeks = days / 7;
            long rest = days % 7;
            return "あと " + days + " 日"
                    + (weeks > 0 ? "（" + weeks + "週間"
                            + (rest > 0 ? rest + "日" : "") + "）" : "");
        }
        return (-days) + " 日前に終わりました";
    }
}
