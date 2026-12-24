package jp.mabu.play.counter;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import jp.mabu.common.Ui;

// 📌 まぶカウンター（複数カウンター・大きなボタン・合計）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(251, 113, 133);
    private SharedPreferences prefs;
    private final List<JSONObject> counters = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("counter", MODE_PRIVATE);
        load();
        if (counters.isEmpty()) {
            addCounter("カウンター1");
        }
        buildUi();
    }

    private void load() {
        counters.clear();
        try {
            JSONArray array = new JSONArray(prefs.getString("counters", "[]"));
            for (int i = 0; i < array.length(); i++) {
                counters.add(array.getJSONObject(i));
            }
        } catch (Exception ignored) { }
    }

    private void save() {
        JSONArray array = new JSONArray();
        for (JSONObject counter : counters) {
            array.put(counter);
        }
        prefs.edit().putString("counters", array.toString()).apply();
    }

    private void addCounter(String name) {
        try {
            JSONObject counter = new JSONObject();
            counter.put("name", name);
            counter.put("value", 0);
            counter.put("step", 1);
            counters.add(counter);
            save();
        } catch (Exception ignored) { }
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        long total = 0;
        for (JSONObject counter : counters) {
            total += counter.optLong("value");
        }
        Ui.title(root, "まぶカウンター",
                "人数・在庫・回数を数えます。合計は " + total + " です。", ACCENT);
        for (JSONObject counter : counters) {
            counterCard(root, counter);
        }
        LinearLayout addCard = Ui.card(root);
        Ui.label(addCard, "＋ カウンターを追加");
        EditText name = Ui.input(addCard, "名前（例: 入場者、りんご）", false);
        Button add = Ui.button(addCard, "追加する", ACCENT, true);
        add.setOnClickListener(v -> {
            String value = name.getText().toString().trim();
            addCounter(value.isEmpty()
                    ? "カウンター" + (counters.size() + 1) : value);
            buildUi();
        });
    }

    private void counterCard(LinearLayout root, JSONObject counter) {
        LinearLayout card = Ui.card(root);
        Ui.text(card, counter.optString("name"), 18, Ui.TEXT, true);
        TextView value = Ui.text(card, String.valueOf(counter.optLong("value")),
                56, Ui.TEXT, true);
        value.setGravity(Gravity.CENTER);
        value.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        long step = Math.max(1, counter.optLong("step", 1));
        LinearLayout row = Ui.row(card);
        Button minus = Ui.rowButton(row, "−" + step, ACCENT, false);
        minus.setTextSize(22);
        minus.setMinHeight(Ui.dp(this, 72));
        minus.setOnClickListener(v -> change(counter, -step));
        Button plus = Ui.rowButton(row, "＋" + step, ACCENT, true);
        plus.setTextSize(22);
        plus.setMinHeight(Ui.dp(this, 72));
        plus.setOnClickListener(v -> change(counter, step));
        LinearLayout row2 = Ui.row(card);
        for (long stepOption : new long[] {1, 5, 10, 100}) {
            Button button = Ui.rowButton(row2, "±" + stepOption, ACCENT,
                    step == stepOption);
            button.setOnClickListener(v -> {
                try {
                    counter.put("step", stepOption);
                } catch (Exception ignored) { }
                save();
                buildUi();
            });
        }
        LinearLayout row3 = Ui.row(card);
        Button reset = Ui.rowButton(row3, "0に戻す", ACCENT, false);
        reset.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("0に戻しますか？")
                .setMessage(counter.optString("name") + " は現在 "
                        + counter.optLong("value") + " です。")
                .setPositiveButton("戻す", (d, w) -> {
                    try {
                        counter.put("value", 0);
                    } catch (Exception ignored) { }
                    save();
                    buildUi();
                })
                .setNegativeButton("やめる", null)
                .show());
        Button delete = Ui.rowButton(row3, "削除", ACCENT, false);
        delete.setTextColor(Ui.DANGER);
        delete.setOnClickListener(v -> {
            if (counters.size() <= 1) {
                Ui.toast(this, "最後の1つは削除できません");
                return;
            }
            new AlertDialog.Builder(this)
                    .setTitle("カウンターを削除しますか？")
                    .setMessage(counter.optString("name"))
                    .setPositiveButton("削除", (d, w) -> {
                        counters.remove(counter);
                        save();
                        buildUi();
                    })
                    .setNegativeButton("やめる", null)
                    .show();
        });
    }

    private void change(JSONObject counter, long delta) {
        try {
            counter.put("value", counter.optLong("value") + delta);
        } catch (Exception ignored) { }
        save();
        Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (vibrator != null) {
            vibrator.vibrate(VibrationEffect.createOneShot(
                    30, VibrationEffect.DEFAULT_AMPLITUDE));
        }
        buildUi();
    }
}
