package jp.mabu.daily.reading;

// 📌 読書進捗の計算（Android非依存・テスト可能）
public final class ReadingLogic {
    private ReadingLogic() {
    }

    public static int progressPercent(int currentPage, int totalPages) {
        if (totalPages <= 0) {
            return 0;
        }
        int percent = currentPage * 100 / totalPages;
        return Math.max(0, Math.min(100, percent));
    }

    public static String progressBar(int currentPage, int totalPages) {
        int percent = progressPercent(currentPage, totalPages);
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            bar.append(i < percent / 10 ? "●" : "○");
        }
        return bar + " " + percent + "%";
    }
}
