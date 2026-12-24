package jp.mabu.body.health;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// 📌 健康計算（Android非依存・テスト可能）
public final class HealthLogic {
    private HealthLogic() {
    }

    // 💡 BMIと区分（日本肥満学会の区分）
    public static String bmi(double heightCm, double weightKg) {
        if (heightCm <= 0 || weightKg <= 0) {
            throw new IllegalArgumentException("身長と体重を入力してください");
        }
        double heightM = heightCm / 100.0;
        double value = weightKg / (heightM * heightM);
        String category;
        if (value < 18.5) {
            category = "低体重";
        } else if (value < 25) {
            category = "普通体重";
        } else if (value < 30) {
            category = "肥満（1度）";
        } else if (value < 35) {
            category = "肥満（2度）";
        } else if (value < 40) {
            category = "肥満（3度）";
        } else {
            category = "肥満（4度）";
        }
        double standard = 22 * heightM * heightM;
        return String.format(Locale.JAPAN,
                "BMI: %.1f（%s）%n標準体重（BMI 22）: %.1f kg", value, category, standard);
    }

    // 💡 起床時刻から、90分周期で逆算した就寝候補
    public static String bedtimesForWake(LocalTime wake) {
        StringBuilder out = new StringBuilder();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("HH:mm", Locale.JAPAN);
        for (int cycles = 6; cycles >= 3; cycles--) {
            LocalTime bed = wake.minusMinutes(cycles * 90L + 15);
            out.append(cycles).append("周期（")
                    .append(String.format(Locale.JAPAN, "%.1f", cycles * 1.5))
                    .append("時間）: ").append(bed.format(format)).append(" に寝る");
            if (cycles > 3) {
                out.append('\n');
            }
        }
        return out.toString();
    }

    // 💡 今寝た場合の起床候補
    public static String wakeTimesFromNow(LocalTime now) {
        StringBuilder out = new StringBuilder();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("HH:mm", Locale.JAPAN);
        for (int cycles = 3; cycles <= 6; cycles++) {
            LocalTime wake = now.plusMinutes(cycles * 90L + 15);
            out.append(cycles).append("周期（")
                    .append(String.format(Locale.JAPAN, "%.1f", cycles * 1.5))
                    .append("時間）: ").append(wake.format(format)).append(" に起きる");
            if (cycles < 6) {
                out.append('\n');
            }
        }
        return out.toString();
    }
}
