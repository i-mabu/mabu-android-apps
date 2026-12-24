package jp.mabu.record.worklog;

import java.util.Locale;

// 📌 作業時間の表示（Android非依存・テスト可能）
public final class WorklogLogic {
    private WorklogLogic() {
    }

    public static String formatDuration(long millis) {
        long seconds = millis / 1000;
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long rest = seconds % 60;
        if (hours > 0) {
            return String.format(Locale.JAPAN, "%d時間%02d分", hours, minutes);
        }
        if (minutes > 0) {
            return String.format(Locale.JAPAN, "%d分%02d秒", minutes, rest);
        }
        return rest + "秒";
    }
}
