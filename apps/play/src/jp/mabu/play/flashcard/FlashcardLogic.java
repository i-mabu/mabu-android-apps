package jp.mabu.play.flashcard;

import java.util.ArrayList;
import java.util.List;

// 📌 単語帳の読み取り処理（Android非依存・テスト可能）
public final class FlashcardLogic {
    private FlashcardLogic() {
    }

    // 💡 「表,裏」または「表<TAB>裏」の行を読み取る
    public static List<String[]> parseCards(String input) {
        List<String[]> cards = new ArrayList<>();
        if (input == null) {
            return cards;
        }
        for (String line : input.split("\n")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts;
            if (trimmed.contains("\t")) {
                parts = trimmed.split("\t", 2);
            } else if (trimmed.contains(",")) {
                parts = trimmed.split(",", 2);
            } else if (trimmed.contains("、")) {
                parts = trimmed.split("、", 2);
            } else {
                continue;
            }
            String front = parts[0].trim();
            String back = parts.length > 1 ? parts[1].trim() : "";
            if (!front.isEmpty() && !back.isEmpty()) {
                cards.add(new String[] {front, back});
            }
        }
        return cards;
    }
}
