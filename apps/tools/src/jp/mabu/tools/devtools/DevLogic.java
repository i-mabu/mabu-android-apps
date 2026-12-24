package jp.mabu.tools.devtools;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Locale;
import java.util.UUID;

// 📌 開発ツールの変換処理（Android非依存・テスト可能）
public final class DevLogic {
    public static final long DISCORD_EPOCH = 1420070400000L;
    private static final DateTimeFormatter JST =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.JAPAN)
                    .withZone(ZoneId.of("Asia/Tokyo"));
    private static final DateTimeFormatter UTC =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.JAPAN)
                    .withZone(ZoneId.of("UTC"));

    private DevLogic() {
    }

    // 💡 Discord Snowflake を分解する
    public static String snowflake(String input) {
        long id = Long.parseLong(input.trim());
        long millis = (id >> 22) + DISCORD_EPOCH;
        long worker = (id >> 17) & 0x1F;
        long process = (id >> 12) & 0x1F;
        long increment = id & 0xFFF;
        Instant instant = Instant.ofEpochMilli(millis);
        return "作成日時（日本時間）: " + JST.format(instant) + "\n"
                + "作成日時（UTC）: " + UTC.format(instant) + "\n"
                + "Unixミリ秒: " + millis + "\n"
                + "ワーカーID: " + worker + "\n"
                + "プロセスID: " + process + "\n"
                + "連番: " + increment;
    }

    public static String snowflakeNow() {
        long id = (System.currentTimeMillis() - DISCORD_EPOCH) << 22;
        return id + "\n" + snowflake(String.valueOf(id));
    }

    // 💡 Unix時刻（秒・ミリ秒どちらでも）を日時へ
    public static String unixToDate(String input) {
        long value = Long.parseLong(input.trim());
        long millis = Math.abs(value) < 100_000_000_000L ? value * 1000 : value;
        Instant instant = Instant.ofEpochMilli(millis);
        return "日本時間: " + JST.format(instant) + "\n"
                + "UTC: " + UTC.format(instant) + "\n"
                + "ISO 8601: " + instant + "\n"
                + "秒: " + (millis / 1000) + "\n"
                + "ミリ秒: " + millis;
    }

    public static String nowUnix() {
        long millis = System.currentTimeMillis();
        return unixToDate(String.valueOf(millis));
    }

    // 📌 JSON整形（文字列内の記号を壊さない）
    public static String jsonPretty(String input) {
        StringBuilder out = new StringBuilder();
        int indent = 0;
        boolean inString = false;
        boolean escaped = false;
        String trimmed = input.trim();
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (inString) {
                out.append(c);
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    inString = false;
                }
                continue;
            }
            switch (c) {
                case '"':
                    inString = true;
                    out.append(c);
                    break;
                case '{':
                case '[':
                    out.append(c);
                    // 💡 空の {} [] は改行しない
                    int next = nextNonSpace(trimmed, i + 1);
                    if (next < trimmed.length()
                            && trimmed.charAt(next) != '}' && trimmed.charAt(next) != ']') {
                        indent++;
                        out.append('\n').append(spaces(indent));
                    }
                    break;
                case '}':
                case ']':
                    int prev = prevNonSpace(trimmed, i - 1);
                    if (prev >= 0 && trimmed.charAt(prev) != '{'
                            && trimmed.charAt(prev) != '[') {
                        indent = Math.max(0, indent - 1);
                        out.append('\n').append(spaces(indent));
                    }
                    out.append(c);
                    break;
                case ',':
                    out.append(c).append('\n').append(spaces(indent));
                    break;
                case ':':
                    out.append(": ");
                    break;
                default:
                    if (!Character.isWhitespace(c)) {
                        out.append(c);
                    }
            }
        }
        if (inString) {
            throw new IllegalArgumentException("文字列が閉じていません");
        }
        if (indent != 0) {
            throw new IllegalArgumentException("括弧の対応が合っていません");
        }
        return out.toString();
    }

    public static String jsonMinify(String input) {
        // 💡 整形してから文字列外の空白だけ除く
        String pretty = jsonPretty(input);
        StringBuilder out = new StringBuilder();
        boolean inString = false;
        boolean escaped = false;
        for (int i = 0; i < pretty.length(); i++) {
            char c = pretty.charAt(i);
            if (inString) {
                out.append(c);
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    inString = false;
                }
            } else if (c == '"') {
                inString = true;
                out.append(c);
            } else if (!Character.isWhitespace(c)) {
                out.append(c);
            }
        }
        return out.toString();
    }

    private static String spaces(int indent) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < indent; i++) {
            out.append("  ");
        }
        return out.toString();
    }

    private static int nextNonSpace(String s, int from) {
        int i = from;
        while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
            i++;
        }
        return i;
    }

    private static int prevNonSpace(String s, int from) {
        int i = from;
        while (i >= 0 && Character.isWhitespace(s.charAt(i))) {
            i--;
        }
        return i;
    }

    // 📌 Base64・URL
    public static String base64Encode(String input) {
        return Base64.getEncoder().encodeToString(input.getBytes(StandardCharsets.UTF_8));
    }

    public static String base64Decode(String input) {
        return new String(Base64.getDecoder().decode(input.trim()), StandardCharsets.UTF_8);
    }

    public static String urlEncode(String input) throws Exception {
        return URLEncoder.encode(input, "UTF-8").replace("+", "%20");
    }

    public static String urlDecode(String input) throws Exception {
        return URLDecoder.decode(input, "UTF-8");
    }

    // 📌 ハッシュ・UUID・パスワード
    public static String hash(String algorithm, String input) throws Exception {
        MessageDigest digest = MessageDigest.getInstance(algorithm);
        byte[] bytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
        StringBuilder out = new StringBuilder();
        for (byte b : bytes) {
            out.append(String.format("%02x", b));
        }
        return out.toString();
    }

    public static String uuid() {
        return UUID.randomUUID().toString();
    }

    public static String password(int length, boolean symbols) {
        int len = Math.max(4, Math.min(128, length));
        String chars = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKMNPQRSTUVWXYZ23456789"
                + (symbols ? "!@#$%^&*()-_=+[]{}" : "");
        SecureRandom random = new SecureRandom();
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < len; i++) {
            out.append(chars.charAt(random.nextInt(chars.length())));
        }
        return out.toString();
    }

    // 📌 色変換
    public static int[] parseColor(String input) {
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

    public static String colorInfo(String input) {
        int[] rgb = parseColor(input);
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
        return String.format(Locale.JAPAN,
                "HEX: #%02X%02X%02X%nRGB: rgb(%d, %d, %d)%nHSL: hsl(%.0f, %.0f%%, %.0f%%)",
                rgb[0], rgb[1], rgb[2], rgb[0], rgb[1], rgb[2],
                hue, saturation * 100, lightness * 100);
    }

    // 📌 文字数
    public static String textStats(String input) {
        int chars = input.codePointCount(0, input.length());
        int lines = input.isEmpty() ? 0 : input.split("\n", -1).length;
        int bytes = input.getBytes(StandardCharsets.UTF_8).length;
        String trimmed = input.trim();
        int words = trimmed.isEmpty() ? 0 : trimmed.split("\\s+").length;
        return "文字数: " + chars + "\n"
                + "行数: " + lines + "\n"
                + "単語数（空白区切り）: " + words + "\n"
                + "UTF-8バイト数: " + bytes + "\n"
                + "Discord 2000字まで残り: " + (2000 - chars) + " 字";
    }
}
