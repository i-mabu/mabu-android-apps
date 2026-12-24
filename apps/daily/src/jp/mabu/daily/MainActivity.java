package jp.mabu.daily;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

import jp.mabu.common.Ui;

// 📌 まぶ日常（まとめ版の入口）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(245, 158, 11);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ日常",
                "6本のアプリを1つにまとめました。使いたいものを選んでください。",
                ACCENT);
        LinearLayout card = Ui.card(root);
        Button memoButton = Ui.button(card, "まぶメモ", ACCENT, false);
        memoButton.setTextSize(18);
        memoButton.setMinHeight(Ui.dp(this, 60));
        memoButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.daily.memo.MainActivity.class)));
        Button moneyButton = Ui.button(card, "まぶお小遣い帳", ACCENT, false);
        moneyButton.setTextSize(18);
        moneyButton.setMinHeight(Ui.dp(this, 60));
        moneyButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.daily.money.MainActivity.class)));
        Button habitButton = Ui.button(card, "まぶ習慣", ACCENT, false);
        habitButton.setTextSize(18);
        habitButton.setMinHeight(Ui.dp(this, 60));
        habitButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.daily.habit.MainActivity.class)));
        Button diaryButton = Ui.button(card, "まぶ日記", ACCENT, false);
        diaryButton.setTextSize(18);
        diaryButton.setMinHeight(Ui.dp(this, 60));
        diaryButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.daily.diary.MainActivity.class)));
        Button countdownButton = Ui.button(card, "まぶカウントダウン", ACCENT, false);
        countdownButton.setTextSize(18);
        countdownButton.setMinHeight(Ui.dp(this, 60));
        countdownButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.daily.countdown.MainActivity.class)));
        Button readingButton = Ui.button(card, "まぶ読書", ACCENT, false);
        readingButton.setTextSize(18);
        readingButton.setMinHeight(Ui.dp(this, 60));
        readingButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.daily.reading.MainActivity.class)));
    }
}
