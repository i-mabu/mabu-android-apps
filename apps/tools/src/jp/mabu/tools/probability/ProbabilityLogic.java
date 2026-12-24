package jp.mabu.tools.probability;

import java.util.Locale;

// 📌 確率計算（Android非依存・テスト可能）
public final class ProbabilityLogic {
    private ProbabilityLogic() {
    }

    // 💡 排出率p%をn回引いて1回以上当たる確率
    public static double atLeastOnce(double ratePercent, int draws) {
        double p = ratePercent / 100.0;
        return (1 - Math.pow(1 - p, draws)) * 100;
    }

    public static String gacha(double ratePercent, int draws) {
        if (ratePercent <= 0 || ratePercent > 100 || draws <= 0) {
            throw new IllegalArgumentException("排出率と回数を入力してください");
        }
        double probability = atLeastOnce(ratePercent, draws);
        double expected = 100.0 / ratePercent;
        int for90 = drawsFor(ratePercent, 90);
        int for99 = drawsFor(ratePercent, 99);
        return String.format(Locale.JAPAN,
                "排出率 %.2f%% を %d 回引くと%n1回以上当たる確率: %.2f%%%n"
                        + "期待値（平均で当たるまで）: 約 %.0f 回%n"
                        + "90%%の確率で当たるには: %d 回%n"
                        + "99%%の確率で当たるには: %d 回",
                ratePercent, draws, probability, expected, for90, for99);
    }

    public static int drawsFor(double ratePercent, double targetPercent) {
        double p = ratePercent / 100.0;
        if (p >= 1) {
            return 1;
        }
        return (int) Math.ceil(Math.log(1 - targetPercent / 100.0) / Math.log(1 - p));
    }

    // 💡 コイン・サイコロの連続
    public static String streak(String label, double ratePercent, int times) {
        double probability = Math.pow(ratePercent / 100.0, times) * 100;
        return String.format(Locale.JAPAN,
                "%s が %d 回連続で起きる確率: %.4f%%（約 %.0f 回に1回）",
                label, times, probability,
                probability > 0 ? 100 / probability : 0);
    }
}
