package jp.mabu.record;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

import jp.mabu.common.Ui;

// 📌 まぶ記録と備え（まとめ版の入口）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(248, 113, 113);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ記録と備え",
                "5本のアプリを1つにまとめました。使いたいものを選んでください。",
                ACCENT);
        LinearLayout card = Ui.card(root);
        Button imageButton = Ui.button(card, "まぶ画像", ACCENT, false);
        imageButton.setTextSize(18);
        imageButton.setMinHeight(Ui.dp(this, 60));
        imageButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.record.image.MainActivity.class)));
        Button recorderButton = Ui.button(card, "まぶ録音", ACCENT, false);
        recorderButton.setTextSize(18);
        recorderButton.setMinHeight(Ui.dp(this, 60));
        recorderButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.record.recorder.MainActivity.class)));
        Button disasterButton = Ui.button(card, "まぶ防災", ACCENT, false);
        disasterButton.setTextSize(18);
        disasterButton.setMinHeight(Ui.dp(this, 60));
        disasterButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.record.disaster.MainActivity.class)));
        Button trainButton = Ui.button(card, "まぶ電車メモ", ACCENT, false);
        trainButton.setTextSize(18);
        trainButton.setMinHeight(Ui.dp(this, 60));
        trainButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.record.train.MainActivity.class)));
        Button worklogButton = Ui.button(card, "まぶ作業ログ", ACCENT, false);
        worklogButton.setTextSize(18);
        worklogButton.setMinHeight(Ui.dp(this, 60));
        worklogButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.record.worklog.MainActivity.class)));
    }
}
