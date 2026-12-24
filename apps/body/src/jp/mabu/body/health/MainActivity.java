package jp.mabu.body.health;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.time.LocalDate;
import java.time.LocalTime;

import jp.mabu.common.Ui;

// 📌 まぶ健康（水分記録・BMI・睡眠サイクル）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(52, 211, 153);
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("health", MODE_PRIVATE);
        buildUi();
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ健康",
                "水分・BMI・睡眠サイクルを、端末の中だけで記録します。", ACCENT);
        waterCard(root);
        bmiCard(root);
        sleepCard(root);
    }

    // 💧 水分記録
    private void waterCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        String today = LocalDate.now().toString();
        int goal = prefs.getInt("waterGoal", 2000);
        int amount = today.equals(prefs.getString("waterDate", ""))
                ? prefs.getInt("waterAmount", 0) : 0;
        Ui.label(card, "💧 今日の水分");
        int percent = goal > 0 ? Math.min(100, amount * 100 / goal) : 0;
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            bar.append(i < percent / 10 ? "●" : "○");
        }
        Ui.text(card, amount + " / " + goal + " ml（" + percent + "%）\n" + bar
                + (amount >= goal ? "\n目標達成 🎉" : "\nあと " + (goal - amount) + " ml"),
                18, Ui.TEXT, true);
        LinearLayout row = Ui.row(card);
        for (int add : new int[] {100, 200, 350, 500}) {
            Button button = Ui.rowButton(row, "＋" + add, ACCENT, add == 200);
            button.setOnClickListener(v -> {
                prefs.edit().putString("waterDate", today)
                        .putInt("waterAmount", amount + add).apply();
                buildUi();
            });
        }
        LinearLayout row2 = Ui.row(card);
        Button undo = Ui.rowButton(row2, "−100（訂正）", ACCENT, false);
        undo.setOnClickListener(v -> {
            prefs.edit().putString("waterDate", today)
                    .putInt("waterAmount", Math.max(0, amount - 100)).apply();
            buildUi();
        });
        Button reset = Ui.rowButton(row2, "リセット", ACCENT, false);
        reset.setOnClickListener(v -> {
            prefs.edit().putString("waterDate", today)
                    .putInt("waterAmount", 0).apply();
            buildUi();
        });
        EditText goalInput = Ui.numberInput(card, "1日の目標（ml）");
        goalInput.setText(String.valueOf(goal));
        Button setGoal = Ui.button(card, "目標を設定", ACCENT, false);
        setGoal.setOnClickListener(v -> {
            try {
                int value = Integer.parseInt(goalInput.getText().toString().trim());
                if (value <= 0) {
                    throw new NumberFormatException();
                }
                prefs.edit().putInt("waterGoal", value).apply();
                buildUi();
            } catch (Exception e) {
                Ui.toast(this, "目標を数字で入力してください");
            }
        });
    }

    // 📏 BMI
    private void bmiCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "📏 BMI");
        EditText height = Ui.numberInput(card, "身長（cm）");
        height.setText(prefs.getString("height", ""));
        EditText weight = Ui.numberInput(card, "体重（kg）");
        weight.setText(prefs.getString("weight", ""));
        TextView output = Ui.output(card, "結果がここに出ます");
        Button calc = Ui.button(card, "計算する", ACCENT, true);
        calc.setOnClickListener(v -> {
            try {
                double h = Double.parseDouble(height.getText().toString().trim());
                double w = Double.parseDouble(weight.getText().toString().trim());
                prefs.edit().putString("height", height.getText().toString())
                        .putString("weight", weight.getText().toString()).apply();
                output.setText(HealthLogic.bmi(h, w));
            } catch (Exception e) {
                output.setText("⚠️ 身長と体重を数字で入力してください");
            }
        });
        Ui.muted(card, "BMIは目安です。体調の判断は医療機関に相談してください。");
    }

    // 🌙 睡眠サイクル
    private void sleepCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "🌙 睡眠サイクル（90分周期）");
        EditText wake = Ui.input(card, "起きたい時刻 HH:mm", false);
        wake.setText("07:00");
        TextView output = Ui.output(card, "候補がここに出ます");
        LinearLayout row = Ui.row(card);
        Button fromWake = Ui.rowButton(row, "起床から逆算", ACCENT, true);
        fromWake.setOnClickListener(v -> {
            try {
                LocalTime time = LocalTime.parse(wake.getText().toString().trim());
                output.setText(HealthLogic.bedtimesForWake(time)
                        + "\n（寝付くまで15分を見込んでいます）");
            } catch (Exception e) {
                output.setText("⚠️ 時刻を HH:mm 形式で入力してください");
            }
        });
        Button fromNow = Ui.rowButton(row, "今寝たら？", ACCENT, false);
        fromNow.setOnClickListener(v -> output.setText(
                HealthLogic.wakeTimesFromNow(LocalTime.now())
                        + "\n（寝付くまで15分を見込んでいます）"));
    }
}
