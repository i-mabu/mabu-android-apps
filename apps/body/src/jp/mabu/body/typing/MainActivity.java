package jp.mabu.body.typing;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.security.SecureRandom;
import java.util.Locale;

import jp.mabu.common.Ui;

// 📌 まぶタイピング（お題を打って速さと正確さ）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(6, 182, 212);
    private static final String[] SENTENCES = {
        "the quick brown fox jumps over the lazy dog",
        "practice makes perfect every single day",
        "a journey of a thousand miles begins with one step",
        "time and tide wait for no man",
        "knowledge is power and time is money",
        "the early bird catches the worm",
        "actions speak louder than words",
        "better late than never at all",
        "where there is a will there is a way",
        "fortune favors the bold and the brave",
    };
    private SharedPreferences prefs;
    private final SecureRandom random = new SecureRandom();
    private String sentence = "";
    private long startedAt = 0;
    private boolean finished = false;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("typing", MODE_PRIVATE);
        nextSentence();
        buildUi();
    }

    private void nextSentence() {
        sentence = SENTENCES[random.nextInt(SENTENCES.length)];
        startedAt = 0;
        finished = false;
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶタイピング",
                "お題をそのまま打ってください。最初の1文字で計測が始まります。", ACCENT);
        LinearLayout card = Ui.card(root);
        Ui.muted(card, "最高記録: "
                + String.format(Locale.JAPAN, "%.0f", prefs.getFloat("bestWpm", 0))
                + " WPM");
        TextView target = Ui.text(card, sentence, 22, Ui.TEXT, true);
        target.setLineSpacing(0, 1.3f);
        EditText input = Ui.input(card, "ここに打つ", false);
        status = Ui.output(card, "打ち始めると計測します");
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                if (finished) {
                    return;
                }
                if (startedAt == 0 && s.length() > 0) {
                    startedAt = System.currentTimeMillis();
                }
                String typed = s.toString();
                int correct = 0;
                for (int i = 0; i < Math.min(typed.length(), sentence.length()); i++) {
                    if (typed.charAt(i) == sentence.charAt(i)) {
                        correct++;
                    }
                }
                if (typed.equals(sentence)) {
                    finished = true;
                    double minutes = (System.currentTimeMillis() - startedAt) / 60000.0;
                    double wpm = minutes > 0 ? (sentence.length() / 5.0) / minutes : 0;
                    double accuracy = typed.isEmpty() ? 0
                            : correct * 100.0 / typed.length();
                    float best = prefs.getFloat("bestWpm", 0);
                    if (wpm > best) {
                        prefs.edit().putFloat("bestWpm", (float) wpm).apply();
                    }
                    status.setText(String.format(Locale.JAPAN,
                            "🎉 完了！ %.1f WPM・正確さ %.0f%%・%.1f 秒%s",
                            wpm, accuracy, minutes * 60,
                            wpm > best ? "（最高記録更新！）" : ""));
                } else {
                    status.setText(typed.length() + " / " + sentence.length()
                            + " 文字・合っている文字 " + correct);
                }
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
        Button next = Ui.button(card, "次のお題", ACCENT, true);
        next.setOnClickListener(v -> {
            nextSentence();
            buildUi();
        });
    }
}
