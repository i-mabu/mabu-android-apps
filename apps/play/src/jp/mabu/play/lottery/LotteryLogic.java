package jp.mabu.play.lottery;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// 📌 抽選処理（Android非依存・テスト可能）
public final class LotteryLogic {
    private LotteryLogic() {
    }

    // 💡 改行・カンマ区切りの候補を読み取る
    public static List<String> parseNames(String input) {
        List<String> names = new ArrayList<>();
        if (input == null) {
            return names;
        }
        for (String part : input.split("[\\n,、]")) {
            String name = part.trim();
            if (!name.isEmpty()) {
                names.add(name);
            }
        }
        return names;
    }

    public static List<String> shuffled(List<String> names, Random random) {
        List<String> copy = new ArrayList<>(names);
        Collections.shuffle(copy, random);
        return copy;
    }

    // 💡 チーム分け（人数がなるべく均等になるよう順番に配る）
    public static List<List<String>> teams(List<String> names, int teamCount, Random random) {
        int count = Math.max(1, Math.min(teamCount, Math.max(1, names.size())));
        List<List<String>> result = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            result.add(new ArrayList<>());
        }
        List<String> order = shuffled(names, random);
        for (int i = 0; i < order.size(); i++) {
            result.get(i % count).add(order.get(i));
        }
        return result;
    }

    public static String formatTeams(List<List<String>> teams) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < teams.size(); i++) {
            out.append("チーム").append(i + 1).append(": ")
                    .append(String.join("、", teams.get(i)));
            if (i < teams.size() - 1) {
                out.append('\n');
            }
        }
        return out.toString();
    }

    public static String formatOrder(List<String> names) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < names.size(); i++) {
            out.append(i + 1).append(". ").append(names.get(i));
            if (i < names.size() - 1) {
                out.append('\n');
            }
        }
        return out.toString();
    }
}
