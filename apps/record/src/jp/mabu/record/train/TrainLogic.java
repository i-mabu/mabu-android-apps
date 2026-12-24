package jp.mabu.record.train;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

// 📌 電車メモの計算（Android非依存・テスト可能）
public final class TrainLogic {
    private TrainLogic() {
    }

    public static List<LocalTime> parseTimes(String input) {
        List<LocalTime> times = new ArrayList<>();
        if (input == null) {
            return times;
        }
        for (String part : input.split("[,、\\s]+")) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                times.add(LocalTime.parse(trimmed));
            } catch (Exception ignored) { }
        }
        Collections.sort(times);
        return times;
    }

    // 💡 次の発車と、その次まで
    public static String nextDepartures(List<LocalTime> times, LocalTime now) {
        if (times.isEmpty()) {
            return "時刻が登録されていません";
        }
        DateTimeFormatter format = DateTimeFormatter.ofPattern("HH:mm", Locale.JAPAN);
        StringBuilder out = new StringBuilder();
        int shown = 0;
        for (LocalTime time : times) {
            if (!time.isBefore(now) && shown < 3) {
                long minutes = java.time.Duration.between(now, time).toMinutes();
                out.append(shown == 0 ? "🚃 次は " : "その次は ")
                        .append(time.format(format))
                        .append("（あと ").append(minutes).append(" 分）");
                if (shown < 2) {
                    out.append('\n');
                }
                shown++;
            }
        }
        if (shown == 0) {
            out.append("今日の登録時刻は終わりました。\n明日の始発は ")
                    .append(times.get(0).format(format)).append(" です");
        }
        return out.toString().trim();
    }
}
