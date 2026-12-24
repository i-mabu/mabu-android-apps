package jp.mabu.daily.habit;

import java.time.LocalDate;
import java.util.Set;

// 📌 習慣の連続記録処理（Android非依存・テスト可能）
public final class HabitLogic {
    private HabitLogic() {
    }

    // 💡 今日（未達成なら昨日）から遡る連続日数
    public static int streak(Set<String> doneDates, LocalDate today) {
        LocalDate cursor = today;
        if (!doneDates.contains(cursor.toString())) {
            cursor = cursor.minusDays(1);
        }
        int count = 0;
        while (doneDates.contains(cursor.toString())) {
            count++;
            cursor = cursor.minusDays(1);
        }
        return count;
    }

    // 💡 直近7日の達成数
    public static int last7Days(Set<String> doneDates, LocalDate today) {
        int count = 0;
        for (int i = 0; i < 7; i++) {
            if (doneDates.contains(today.minusDays(i).toString())) {
                count++;
            }
        }
        return count;
    }

    // 💡 直近7日を古い順に ●○ で表す
    public static String weekDots(Set<String> doneDates, LocalDate today) {
        StringBuilder out = new StringBuilder();
        for (int i = 6; i >= 0; i--) {
            out.append(doneDates.contains(today.minusDays(i).toString()) ? "●" : "○");
            if (i > 0) {
                out.append(' ');
            }
        }
        return out.toString();
    }
}
