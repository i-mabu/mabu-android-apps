package jp.mabu.play.moon;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

// 📌 月齢計算（Android非依存・テスト可能）
public final class MoonLogic {
    // 💡 朔望月（新月から新月まで）の平均日数
    public static final double SYNODIC = 29.53058867;
    // 💡 既知の新月: 2000-01-06
    private static final LocalDate KNOWN_NEW_MOON = LocalDate.of(2000, 1, 6);

    private MoonLogic() {
    }

    public static double moonAge(LocalDate date) {
        long days = ChronoUnit.DAYS.between(KNOWN_NEW_MOON, date);
        double age = days % SYNODIC;
        return age < 0 ? age + SYNODIC : age;
    }

    public static String phaseName(double age) {
        if (age < 1.5 || age >= 28) {
            return "新月 🌑";
        }
        if (age < 6) {
            return "三日月 🌒";
        }
        if (age < 9) {
            return "上弦の月 🌓";
        }
        if (age < 13.5) {
            return "満ちていく月 🌔";
        }
        if (age < 16.5) {
            return "満月 🌕";
        }
        if (age < 20.5) {
            return "欠けていく月 🌖";
        }
        if (age < 23.5) {
            return "下弦の月 🌗";
        }
        return "有明の月 🌘";
    }

    // 💡 輝面比（光っている割合）の近似
    public static double illumination(double age) {
        return (1 - Math.cos(2 * Math.PI * age / SYNODIC)) / 2 * 100;
    }

    public static String describe(LocalDate date) {
        double age = moonAge(date);
        double untilFull = (SYNODIC / 2 - age + SYNODIC) % SYNODIC;
        double untilNew = (SYNODIC - age) % SYNODIC;
        return String.format(Locale.JAPAN,
                "%s%n月齢 %.1f・%s%n輝面比 約 %.0f%%%n次の満月まで 約 %.0f 日%n次の新月まで 約 %.0f 日",
                date, age, phaseName(age), illumination(age), untilFull, untilNew);
    }
}
