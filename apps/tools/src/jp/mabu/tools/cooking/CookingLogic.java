package jp.mabu.tools.cooking;

import java.util.Locale;

// 📌 料理換算（Android非依存・テスト可能）
public final class CookingLogic {
    private CookingLogic() {
    }

    // 💡 大さじ1=15ml、小さじ1=5ml、カップ1=200ml
    public static String spoonToMl(double tablespoons, double teaspoons, double cups) {
        double ml = tablespoons * 15 + teaspoons * 5 + cups * 200;
        return String.format(Locale.JAPAN,
                "合計 %.0f ml（大さじ %.1f 杯分）", ml, ml / 15);
    }

    public static String mlToSpoons(double ml) {
        return String.format(Locale.JAPAN,
                "%.0f ml = 大さじ %.2f 杯 / 小さじ %.1f 杯 / カップ %.2f 杯",
                ml, ml / 15, ml / 5, ml / 200);
    }

    // 💡 材料ごとの重さ目安（大さじ1あたりグラム）
    public static String ingredientGrams(String ingredient, double tablespoons) {
        double perTablespoon;
        switch (ingredient) {
            case "砂糖":
                perTablespoon = 9;
                break;
            case "塩":
                perTablespoon = 18;
                break;
            case "小麦粉":
                perTablespoon = 9;
                break;
            case "片栗粉":
                perTablespoon = 9;
                break;
            case "パン粉":
                perTablespoon = 3;
                break;
            case "味噌":
                perTablespoon = 18;
                break;
            case "バター":
                perTablespoon = 12;
                break;
            default:
                perTablespoon = 15;
                break;
        }
        return String.format(Locale.JAPAN, "%s 大さじ%.1f = 約 %.0f g",
                ingredient, tablespoons, perTablespoon * tablespoons);
    }

    // 💡 人数に合わせた倍率
    public static String scaleRecipe(double baseServings, double targetServings) {
        if (baseServings <= 0) {
            throw new IllegalArgumentException("元の人数を入力してください");
        }
        double ratio = targetServings / baseServings;
        return String.format(Locale.JAPAN,
                "%.0f人分 → %.0f人分は %.2f 倍です。%n例: 大さじ2 → 大さじ%.1f、100g → %.0f g",
                baseServings, targetServings, ratio, 2 * ratio, 100 * ratio);
    }

    public static String ovenTemp(double celsius) {
        double fahrenheit = celsius * 9 / 5 + 32;
        return String.format(Locale.JAPAN, "%.0f℃ = %.0f℉", celsius, fahrenheit);
    }
}
