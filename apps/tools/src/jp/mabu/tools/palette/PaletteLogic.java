package jp.mabu.tools.palette;

import java.util.Locale;

// 📌 色見本の計算（Android非依存・テスト可能）
public final class PaletteLogic {
    private PaletteLogic() {
    }

    public static int[] parseHex(String input) {
        String s = input.trim().toLowerCase(Locale.ROOT);
        if (s.startsWith("#")) {
            s = s.substring(1);
        }
        if (s.length() == 3) {
            s = "" + s.charAt(0) + s.charAt(0) + s.charAt(1) + s.charAt(1)
                    + s.charAt(2) + s.charAt(2);
        }
        if (s.length() != 6) {
            throw new IllegalArgumentException("#RRGGBB 形式で入力してください");
        }
        return new int[] {
            Integer.parseInt(s.substring(0, 2), 16),
            Integer.parseInt(s.substring(2, 4), 16),
            Integer.parseInt(s.substring(4, 6), 16)
        };
    }

    public static String toHex(int[] rgb) {
        return String.format(Locale.JAPAN, "#%02X%02X%02X",
                clamp(rgb[0]), clamp(rgb[1]), clamp(rgb[2]));
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }

    // 💡 RGB→HSL（h:0-360, s/l:0-1）
    public static double[] rgbToHsl(int[] rgb) {
        double r = rgb[0] / 255.0;
        double g = rgb[1] / 255.0;
        double b = rgb[2] / 255.0;
        double max = Math.max(r, Math.max(g, b));
        double min = Math.min(r, Math.min(g, b));
        double lightness = (max + min) / 2;
        double saturation = 0;
        double hue = 0;
        if (max != min) {
            double d = max - min;
            saturation = lightness > 0.5 ? d / (2 - max - min) : d / (max + min);
            if (max == r) {
                hue = ((g - b) / d + (g < b ? 6 : 0)) * 60;
            } else if (max == g) {
                hue = ((b - r) / d + 2) * 60;
            } else {
                hue = ((r - g) / d + 4) * 60;
            }
        }
        return new double[] {hue, saturation, lightness};
    }

    public static int[] hslToRgb(double hue, double saturation, double lightness) {
        double h = ((hue % 360) + 360) % 360 / 360.0;
        double s = Math.max(0, Math.min(1, saturation));
        double l = Math.max(0, Math.min(1, lightness));
        double r;
        double g;
        double b;
        if (s == 0) {
            r = g = b = l;
        } else {
            double q = l < 0.5 ? l * (1 + s) : l + s - l * s;
            double p = 2 * l - q;
            r = hueToRgb(p, q, h + 1.0 / 3);
            g = hueToRgb(p, q, h);
            b = hueToRgb(p, q, h - 1.0 / 3);
        }
        return new int[] {
            (int) Math.round(r * 255),
            (int) Math.round(g * 255),
            (int) Math.round(b * 255)
        };
    }

    private static double hueToRgb(double p, double q, double t) {
        if (t < 0) {
            t += 1;
        }
        if (t > 1) {
            t -= 1;
        }
        if (t < 1.0 / 6) {
            return p + (q - p) * 6 * t;
        }
        if (t < 1.0 / 2) {
            return q;
        }
        if (t < 2.0 / 3) {
            return p + (q - p) * (2.0 / 3 - t) * 6;
        }
        return p;
    }

    // 💡 配色パターン（色相をずらした5色）
    public static String[] harmony(String baseHex, String pattern) {
        double[] hsl = rgbToHsl(parseHex(baseHex));
        double[] offsets;
        switch (pattern) {
            case "complementary":
                offsets = new double[] {0, 180, 0, 180, 0};
                break;
            case "triadic":
                offsets = new double[] {0, 120, 240, 120, 240};
                break;
            case "analogous":
                offsets = new double[] {-60, -30, 0, 30, 60};
                break;
            default:
                offsets = new double[] {0, 0, 0, 0, 0};
                break;
        }
        double[] lightnessSteps = {0.25, 0.4, 0.55, 0.7, 0.85};
        String[] colors = new String[5];
        for (int i = 0; i < 5; i++) {
            double lightness = "mono".equals(pattern)
                    ? lightnessSteps[i] : hsl[2];
            double saturation = "mono".equals(pattern)
                    ? hsl[1] : Math.max(0.35, hsl[1]);
            if (!"mono".equals(pattern) && i >= 3) {
                lightness = Math.min(0.85, hsl[2] + 0.18);
            }
            colors[i] = toHex(hslToRgb(hsl[0] + offsets[i], saturation, lightness));
        }
        return colors;
    }

    // 💡 WCAGコントラスト比
    public static double contrastRatio(String hexA, String hexB) {
        double lumA = luminance(parseHex(hexA));
        double lumB = luminance(parseHex(hexB));
        double lighter = Math.max(lumA, lumB);
        double darker = Math.min(lumA, lumB);
        return (lighter + 0.05) / (darker + 0.05);
    }

    private static double luminance(int[] rgb) {
        double[] channels = new double[3];
        for (int i = 0; i < 3; i++) {
            double c = rgb[i] / 255.0;
            channels[i] = c <= 0.03928 ? c / 12.92
                    : Math.pow((c + 0.055) / 1.055, 2.4);
        }
        return 0.2126 * channels[0] + 0.7152 * channels[1] + 0.0722 * channels[2];
    }

    public static String contrastVerdict(double ratio) {
        StringBuilder out = new StringBuilder();
        out.append(String.format(Locale.JAPAN, "コントラスト比: %.2f : 1%n", ratio));
        out.append("通常文字 AA（4.5以上）: ").append(ratio >= 4.5 ? "合格 ✅" : "不合格").append('\n');
        out.append("大きな文字 AA（3以上）: ").append(ratio >= 3 ? "合格 ✅" : "不合格").append('\n');
        out.append("通常文字 AAA（7以上）: ").append(ratio >= 7 ? "合格 ✅" : "不合格");
        return out.toString();
    }
}
