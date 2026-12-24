package jp.mabu.record.disaster;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.HashSet;
import java.util.Set;

import jp.mabu.common.Ui;

// 📌 まぶ防災（緊急メモ・持ち出しチェック・地震エネルギー・SOS）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(248, 113, 113);
    private static final String[] KIT = {
        "水（1人1日3L目安）", "食料", "携帯トイレ", "モバイルバッテリー",
        "懐中電灯", "常備薬", "現金（小銭も）", "身分証のコピー",
        "タオル・着替え", "衛生用品", "ラジオ", "笛・ホイッスル"
    };
    private SharedPreferences prefs;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean sosRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("disaster", MODE_PRIVATE);
        buildUi();
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ防災",
                "緊急メモと持ち出しチェックを、通信なしで使える形に。", ACCENT);
        memoCard(root);
        kitCard(root);
        quakeCard(root);
        sosCard(root);
    }

    // 📌 緊急メモ
    private void memoCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "🆘 緊急メモ");
        EditText memo = Ui.input(card,
                "家族の連絡先、集合場所、常備薬、アレルギー、避難先など", true);
        memo.setText(prefs.getString("memo", ""));
        memo.setMinHeight(Ui.dp(this, 140));
        LinearLayout row = Ui.row(card);
        Button save = Ui.rowButton(row, "保存する", ACCENT, true);
        save.setOnClickListener(v -> {
            prefs.edit().putString("memo", memo.getText().toString()).apply();
            Ui.toast(this, "保存しました");
        });
        Button share = Ui.rowButton(row, "共有する", ACCENT, false);
        share.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_SUBJECT, "緊急メモ");
            intent.putExtra(Intent.EXTRA_TEXT, memo.getText().toString());
            startActivity(Intent.createChooser(intent, "緊急メモを共有"));
        });
        Ui.muted(card, "メモは端末の中だけに保存されます。災害用伝言ダイヤルは171です。");
    }

    // 🎒 持ち出しチェック
    private void kitCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Set<String> checked = new HashSet<>(
                prefs.getStringSet("kit", new HashSet<>()));
        Ui.label(card, "🎒 持ち出しチェック（" + checked.size() + "/" + KIT.length + "）");
        for (String item : KIT) {
            boolean done = checked.contains(item);
            Button button = Ui.button(card, (done ? "☑ " : "☐ ") + item,
                    ACCENT, done);
            button.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            button.setOnClickListener(v -> {
                Set<String> updated = new HashSet<>(
                        prefs.getStringSet("kit", new HashSet<>()));
                if (done) {
                    updated.remove(item);
                } else {
                    updated.add(item);
                }
                prefs.edit().putStringSet("kit", updated).apply();
                buildUi();
            });
        }
    }

    // 🌋 地震エネルギー
    private void quakeCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "🌋 地震のエネルギー");
        EditText magnitude = Ui.numberInput(card, "マグニチュード（例: 7.0）");
        magnitude.setText("7.0");
        TextView output = Ui.output(card, "結果がここに出ます");
        Button calc = Ui.button(card, "計算する", ACCENT, true);
        calc.setOnClickListener(v -> {
            try {
                double m = Double.parseDouble(magnitude.getText().toString().trim());
                output.setText(DisasterLogic.earthquakeEnergy(m) + "\n"
                        + DisasterLogic.magnitudeComparison(5.0, m) + "\n"
                        + "Mが1増えるとエネルギーは約32倍になります。");
            } catch (Exception e) {
                output.setText("⚠️ マグニチュードを数字で入力してください");
            }
        });
        Ui.muted(card, "震度の目安: 震度5弱で物が落ち始め、震度6弱で立っているのが困難、"
                + "震度7で耐震性の低い建物が倒壊することがあります。");
    }

    // 📌 SOSモールス
    private void sosCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "📡 SOSモールス信号");
        Ui.muted(card, "SOS = " + DisasterLogic.toMorse("SOS")
                + "（短い合図3回・長い合図3回・短い合図3回）");
        EditText text = Ui.input(card, "モールスにしたい英数字", false);
        text.setText("SOS");
        TextView output = Ui.output(card, DisasterLogic.toMorse("SOS"));
        Button convert = Ui.button(card, "モールスへ変換", ACCENT, false);
        convert.setOnClickListener(v -> output.setText(
                DisasterLogic.toMorse(text.getText().toString())));
        LinearLayout row = Ui.row(card);
        Button vibrate = Ui.rowButton(row, "振動でSOS", ACCENT, true);
        vibrate.setOnClickListener(v -> vibrateSos());
        Button flash = Ui.rowButton(row, "画面でSOS点滅", ACCENT, false);
        flash.setOnClickListener(v -> flashSos());
    }

    private void vibrateSos() {
        Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (vibrator == null) {
            return;
        }
        long[] pattern = {0,
                200, 200, 200, 200, 200, 600,
                600, 200, 600, 200, 600, 600,
                200, 200, 200, 200, 200};
        vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1));
        Ui.toast(this, "振動でSOSを送っています");
    }

    // 💡 画面全体を点滅させるSOS（タップで停止）
    private void flashSos() {
        FrameLayout overlay = new FrameLayout(this);
        overlay.setBackgroundColor(Color.BLACK);
        TextView hint = new TextView(this);
        hint.setText("SOS点滅中（タップで停止）");
        hint.setTextColor(Color.GRAY);
        hint.setTextSize(16);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        params.bottomMargin = Ui.dp(this, 48);
        overlay.addView(hint, params);
        setContentView(overlay);
        sosRunning = true;
        int[] durations = {200, 200, 200, 200, 200, 600,
                600, 200, 600, 200, 600, 600,
                200, 200, 200, 200, 200, 1400};
        Runnable[] step = new Runnable[1];
        int[] index = {0};
        step[0] = () -> {
            if (!sosRunning) {
                return;
            }
            overlay.setBackgroundColor(index[0] % 2 == 0 ? Color.WHITE : Color.BLACK);
            handler.postDelayed(step[0], durations[index[0] % durations.length]);
            index[0]++;
        };
        handler.post(step[0]);
        overlay.setOnClickListener(v -> {
            sosRunning = false;
            handler.removeCallbacks(step[0]);
            buildUi();
        });
    }
}
