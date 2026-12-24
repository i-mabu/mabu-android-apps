package jp.mabu.play.shiritori;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import jp.mabu.common.Ui;

// 📌 まぶしりとり（CPU対戦・ひらがな）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(236, 72, 153);
    // 💡 CPUが使う言葉（ん で終わるものは入れない）
    private static final String[] WORDS = {
        "りんご", "ごりら", "らっぱ", "ぱんだ", "だるま", "まくら", "らくだ",
        "だんご", "ごま", "まり", "りす", "すいか", "かめ", "めがね", "ねこ",
        "こあら", "らっこ", "こんぱす", "すずめ", "めだか", "かえる", "るすばん",
        "ん", "あめ", "めろん", "あひる", "るびー", "いぬ", "ぬいぐるみ",
        "みかん", "かんがるー", "うさぎ", "ぎんこう", "うみ", "みずうみ",
        "いちご", "ごぼう", "うどん", "あさがお", "おにぎり", "りぼん",
        "ぼうし", "しか", "かばん", "ばなな", "なす", "すし", "しお",
        "おちゃ", "やま", "まち", "ちず", "ずぼん", "ぼたん", "たぬき",
        "きつね", "ねずみ", "みみず", "ずかん", "かんじ", "じかん", "かぜ",
        "ぜんまい", "いす", "すな", "なみ", "みち", "ちょう", "うた",
        "たまご", "ごはん", "はな", "なつ", "つき", "きのこ", "こおり",
        "りょうり", "りんどう", "うきわ", "わに", "にんじん", "じどうしゃ",
        "やさい", "いも", "もも", "もり", "りく", "くま", "まめ", "めん",
        "えんぴつ", "つくえ", "えほん", "ほし", "しろ", "ろうそく", "くも",
        "もち", "ちから", "らんぷ", "ぷりん", "あかり", "りんりん", "ん",
        "さくら", "らむね", "ねぎ", "ぎたー", "たこ", "こめ", "めし",
        "しんぶん", "ぶどう", "うぐいす", "すず", "ずきん", "きんぎょ",
        "ぎゅうにゅう", "うし", "しんごう", "うわぎ", "ぎん", "あおぞら",
        "らんどせる", "るーれっと", "とまと", "とり", "りんごあめ",
    };
    private final Set<String> used = new HashSet<>();
    private final Random random = new Random();
    private String lastWord;
    private int turns;
    private TextView status;
    private TextView history;
    private EditText input;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶしりとり",
                "ひらがなで入力してください。「ん」で終わると負け、同じ言葉は使えません。", ACCENT);
        LinearLayout card = Ui.card(root);
        status = Ui.output(card, "");
        history = Ui.output(card, "");
        input = Ui.input(card, "ことば（ひらがな）", false);
        Button send = Ui.button(card, "言う", ACCENT, true);
        send.setOnClickListener(v -> play());
        Button restart = Ui.button(card, "最初から", ACCENT, false);
        restart.setOnClickListener(v -> newGame());
        newGame();
    }

    private void newGame() {
        used.clear();
        turns = 0;
        lastWord = "しりとり";
        used.add(lastWord);
        status.setText("最初の言葉は「しりとり」です。「り」からどうぞ。");
        history.setText("しりとり");
        input.setText("");
    }

    private void play() {
        String word = input.getText().toString().trim();
        if (word.isEmpty()) {
            return;
        }
        if (!word.matches("[ぁ-んー]+")) {
            status.setText("ひらがなで入力してください。");
            return;
        }
        char need = lastChar(lastWord);
        if (word.charAt(0) != need) {
            status.setText("「" + need + "」から始まる言葉にしてください。");
            return;
        }
        if (used.contains(word)) {
            status.setText("その言葉はもう使われています。");
            return;
        }
        used.add(word);
        turns++;
        history.setText(history.getText() + " → " + word);
        input.setText("");
        if (word.endsWith("ん")) {
            status.setText("「ん」で終わったのであなたの負けです（" + turns + "回続きました）。");
            return;
        }
        String reply = cpuReply(lastChar(word));
        if (reply == null) {
            status.setText("CPUが言葉を思いつきませんでした。あなたの勝ちです（"
                    + turns + "回続きました）。");
            return;
        }
        used.add(reply);
        lastWord = reply;
        history.setText(history.getText() + " → " + reply);
        status.setText("CPU「" + reply + "」。次は「" + lastChar(reply) + "」からです。");
    }

    private String cpuReply(char need) {
        List<String> candidates = new ArrayList<>();
        for (String word : WORDS) {
            if (word.length() > 1 && word.charAt(0) == need
                    && !used.contains(word) && !word.endsWith("ん")) {
                candidates.add(word);
            }
        }
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(random.nextInt(candidates.size()));
    }

    // 💡 小さい文字と長音は、前の文字の音でつなぐ
    private static char lastChar(String word) {
        char last = word.charAt(word.length() - 1);
        if (last == 'ー' && word.length() > 1) {
            last = word.charAt(word.length() - 2);
        }
        String small = "ぁぃぅぇぉゃゅょっ";
        String large = "あいうえおやゆよつ";
        int index = small.indexOf(last);
        return index >= 0 ? large.charAt(index) : last;
    }
}
