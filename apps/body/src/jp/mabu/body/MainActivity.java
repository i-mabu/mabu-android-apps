package jp.mabu.body;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

import jp.mabu.common.Ui;

// 📌 まぶ体と集中（まとめ版の入口）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(52, 211, 153);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ体と集中",
                "6本のアプリを1つにまとめました。使いたいものを選んでください。",
                ACCENT);
        LinearLayout card = Ui.card(root);
        Button focusButton = Ui.button(card, "まぶ集中タイマー", ACCENT, false);
        focusButton.setTextSize(18);
        focusButton.setMinHeight(Ui.dp(this, 60));
        focusButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.body.focus.MainActivity.class)));
        Button healthButton = Ui.button(card, "まぶ健康", ACCENT, false);
        healthButton.setTextSize(18);
        healthButton.setMinHeight(Ui.dp(this, 60));
        healthButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.body.health.MainActivity.class)));
        Button soundButton = Ui.button(card, "まぶサウンド", ACCENT, false);
        soundButton.setTextSize(18);
        soundButton.setMinHeight(Ui.dp(this, 60));
        soundButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.body.sound.MainActivity.class)));
        Button sensorsButton = Ui.button(card, "まぶセンサー", ACCENT, false);
        sensorsButton.setTextSize(18);
        sensorsButton.setMinHeight(Ui.dp(this, 60));
        sensorsButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.body.sensors.MainActivity.class)));
        Button reactionButton = Ui.button(card, "まぶ反射神経", ACCENT, false);
        reactionButton.setTextSize(18);
        reactionButton.setMinHeight(Ui.dp(this, 60));
        reactionButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.body.reaction.MainActivity.class)));
        Button typingButton = Ui.button(card, "まぶタイピング", ACCENT, false);
        typingButton.setTextSize(18);
        typingButton.setMinHeight(Ui.dp(this, 60));
        typingButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.body.typing.MainActivity.class)));
    }
}
