package jp.mabu.play.constellation;

// 📌 星座の判定
public final class ConstellationLogic {
    // 💡 星座名と開始日（月×100+日）
    private static final String[] NAMES = {
        "やぎ座", "みずがめ座", "うお座", "おひつじ座", "おうし座", "ふたご座",
        "かに座", "しし座", "おとめ座", "てんびん座", "さそり座", "いて座",
        "やぎ座",
    };
    private static final int[] STARTS = {
        101, 120, 219, 321, 420, 521, 622, 723, 823, 923, 1024, 1123, 1222,
    };

    private ConstellationLogic() {
    }

    public static String sign(int month, int day) {
        int value = month * 100 + day;
        String result = NAMES[0];
        for (int i = 0; i < STARTS.length; i++) {
            if (value >= STARTS[i]) {
                result = NAMES[i];
            }
        }
        return result;
    }

    public static boolean isValidDate(int month, int day) {
        if (month < 1 || month > 12 || day < 1) {
            return false;
        }
        int[] days = {31, 29, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
        return day <= days[month - 1];
    }
}
