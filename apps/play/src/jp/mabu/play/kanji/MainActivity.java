package jp.mabu.play.kanji;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jp.mabu.common.Ui;

// 📌 まぶ漢字クイズ（読み方4択）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(153, 27, 27);
    // 💡 問題: 漢字, 読み, 意味
    private static final String[][] QUESTIONS = {
        {"薔薇", "ばら", "バラの花"},
        {"檸檬", "れもん", "レモン"},
        {"葡萄", "ぶどう", "ブドウ"},
        {"蜜柑", "みかん", "ミカン"},
        {"胡瓜", "きゅうり", "キュウリ"},
        {"南瓜", "かぼちゃ", "カボチャ"},
        {"西瓜", "すいか", "スイカ"},
        {"茄子", "なす", "ナス"},
        {"海老", "えび", "エビ"},
        {"烏賊", "いか", "イカ"},
        {"蛸", "たこ", "タコ"},
        {"鮪", "まぐろ", "マグロ"},
        {"鰻", "うなぎ", "ウナギ"},
        {"蜻蛉", "とんぼ", "トンボ"},
        {"蝉", "せみ", "セミ"},
        {"蜘蛛", "くも", "クモ"},
        {"蝙蝠", "こうもり", "コウモリ"},
        {"梟", "ふくろう", "フクロウ"},
        {"啄木鳥", "きつつき", "キツツキ"},
        {"向日葵", "ひまわり", "ヒマワリ"},
        {"蒲公英", "たんぽぽ", "タンポポ"},
        {"紫陽花", "あじさい", "アジサイ"},
        {"朝顔", "あさがお", "アサガオ"},
        {"躑躅", "つつじ", "ツツジ"},
        {"山茶花", "さざんか", "サザンカ"},
        {"金木犀", "きんもくせい", "キンモクセイ"},
        {"銀杏", "いちょう", "イチョウ"},
        {"楓", "かえで", "カエデ"},
        {"欅", "けやき", "ケヤキ"},
        {"曖昧", "あいまい", "はっきりしないこと"},
        {"挨拶", "あいさつ", "あいさつ"},
        {"贔屓", "ひいき", "特別に目をかけること"},
        {"贅沢", "ぜいたく", "ぜいたく"},
        {"颯爽", "さっそう", "さわやかでかっこいい様子"},
        {"躊躇", "ちゅうちょ", "ためらうこと"},
        {"齟齬", "そご", "食い違い"},
        {"嚆矢", "こうし", "物事のはじまり"},
        {"矜持", "きょうじ", "誇り"},
        {"逡巡", "しゅんじゅん", "ためらって決められないこと"},
        {"邂逅", "かいこう", "思いがけない出会い"},
    };
    private SharedPreferences prefs;
    private final SecureRandom random = new SecureRandom();
    private int currentIndex = -1;
    private int score = 0;
    private int answered = 0;
    private String feedback = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("kanji", MODE_PRIVATE);
        nextQuestion();
        buildUi();
    }

    private void nextQuestion() {
        int next;
        do {
            next = random.nextInt(QUESTIONS.length);
        } while (next == currentIndex);
        currentIndex = next;
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ漢字クイズ",
                "読み方を4択で答えます。全 " + QUESTIONS.length + " 問から出題。", ACCENT);
        LinearLayout card = Ui.card(root);
        Ui.muted(card, "スコア: " + score + " / " + answered
                + "　最高連続正解: " + prefs.getInt("bestStreak", 0));
        String[] question = QUESTIONS[currentIndex];
        TextView kanji = Ui.text(card, question[0], 64, Ui.TEXT, true);
        kanji.setGravity(Gravity.CENTER);
        kanji.setPadding(0, Ui.dp(this, 24), 0, Ui.dp(this, 24));
        if (!feedback.isEmpty()) {
            TextView result = Ui.text(card, feedback, 17, ACCENT, true);
            result.setGravity(Gravity.CENTER);
        }
        List<String> choices = new ArrayList<>();
        choices.add(question[1]);
        while (choices.size() < 4) {
            String candidate = QUESTIONS[random.nextInt(QUESTIONS.length)][1];
            if (!choices.contains(candidate)) {
                choices.add(candidate);
            }
        }
        Collections.shuffle(choices, random);
        for (String choice : choices) {
            Button button = Ui.button(card, choice, ACCENT, false);
            button.setTextSize(18);
            button.setOnClickListener(v -> answer(choice));
        }
    }

    private void answer(String choice) {
        String[] question = QUESTIONS[currentIndex];
        answered++;
        if (choice.equals(question[1])) {
            score++;
            int streak = prefs.getInt("streak", 0) + 1;
            int best = Math.max(prefs.getInt("bestStreak", 0), streak);
            prefs.edit().putInt("streak", streak).putInt("bestStreak", best).apply();
            feedback = "⭕ 正解！「" + question[0] + "」は「" + question[1]
                    + "」（" + question[2] + "）";
        } else {
            prefs.edit().putInt("streak", 0).apply();
            feedback = "❌ 残念。「" + question[0] + "」は「" + question[1]
                    + "」（" + question[2] + "）でした";
        }
        nextQuestion();
        buildUi();
    }
}
