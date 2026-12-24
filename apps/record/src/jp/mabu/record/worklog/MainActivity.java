package jp.mabu.record.worklog;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jp.mabu.common.Ui;

// 📌 まぶ作業ログ（作業時間の記録・今日の合計）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(5, 150, 105);
    private final Handler handler = new Handler(Looper.getMainLooper());
    private SharedPreferences prefs;
    private final List<JSONObject> logs = new ArrayList<>();
    private TextView runningView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("worklog", MODE_PRIVATE);
        load();
        buildUi();
        tick();
    }

    private void load() {
        logs.clear();
        try {
            JSONArray array = new JSONArray(prefs.getString("logs", "[]"));
            for (int i = 0; i < array.length(); i++) {
                logs.add(array.getJSONObject(i));
            }
        } catch (Exception ignored) { }
    }

    private void save() {
        JSONArray array = new JSONArray();
        for (JSONObject log : logs) {
            array.put(log);
        }
        prefs.edit().putString("logs", array.toString()).apply();
    }

    private boolean isRunning() {
        return prefs.getLong("startedAt", 0) > 0;
    }

    private void tick() {
        handler.postDelayed(() -> {
            if (isRunning() && runningView != null) {
                long elapsed = System.currentTimeMillis()
                        - prefs.getLong("startedAt", 0);
                runningView.setText("▶ " + prefs.getString("runningName", "")
                        + "　" + WorklogLogic.formatDuration(elapsed));
            }
            tick();
        }, 1000);
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ作業ログ",
                "作業を始めたら開始、終わったら停止。今日の合計が出ます。", ACCENT);
        controlCard(root);
        summaryCard(root);
        historyCard(root);
    }

    private void controlCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        if (isRunning()) {
            long elapsed = System.currentTimeMillis()
                    - prefs.getLong("startedAt", 0);
            runningView = Ui.text(card, "▶ " + prefs.getString("runningName", "")
                    + "　" + WorklogLogic.formatDuration(elapsed),
                    22, ACCENT, true);
            Button stop = Ui.button(card, "⏹ 停止して記録する", ACCENT, true);
            stop.setMinHeight(Ui.dp(this, 60));
            stop.setOnClickListener(v -> {
                try {
                    JSONObject log = new JSONObject();
                    log.put("name", prefs.getString("runningName", ""));
                    log.put("date", LocalDate.now().toString());
                    log.put("millis", System.currentTimeMillis()
                            - prefs.getLong("startedAt", 0));
                    logs.add(0, log);
                    save();
                } catch (Exception ignored) { }
                prefs.edit().remove("startedAt").remove("runningName").apply();
                buildUi();
            });
        } else {
            runningView = null;
            EditText name = Ui.input(card, "作業名（例: 開発、勉強、掃除）", false);
            Button start = Ui.button(card, "▶ 開始する", ACCENT, true);
            start.setMinHeight(Ui.dp(this, 60));
            start.setOnClickListener(v -> {
                String value = name.getText().toString().trim();
                if (value.isEmpty()) {
                    Ui.toast(this, "作業名を入力してください");
                    return;
                }
                prefs.edit()
                        .putLong("startedAt", System.currentTimeMillis())
                        .putString("runningName", value)
                        .apply();
                buildUi();
            });
        }
    }

    private void summaryCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        String today = LocalDate.now().toString();
        Map<String, Long> byName = new LinkedHashMap<>();
        long total = 0;
        for (JSONObject log : logs) {
            if (today.equals(log.optString("date"))) {
                byName.merge(log.optString("name"), log.optLong("millis"),
                        Long::sum);
                total += log.optLong("millis");
            }
        }
        Ui.label(card, "📊 今日の合計: " + WorklogLogic.formatDuration(total));
        if (byName.isEmpty()) {
            Ui.muted(card, "今日の記録はまだありません。");
        }
        for (Map.Entry<String, Long> entry : byName.entrySet()) {
            Ui.text(card, entry.getKey() + "　"
                    + WorklogLogic.formatDuration(entry.getValue()),
                    16, Ui.TEXT, false);
        }
    }

    private void historyCard(LinearLayout root) {
        if (logs.isEmpty()) {
            return;
        }
        LinearLayout card = Ui.card(root);
        Ui.label(card, "🧾 履歴（" + logs.size() + "件）");
        for (JSONObject log : new ArrayList<>(logs)) {
            LinearLayout row = Ui.row(card);
            TextView text = new TextView(this);
            text.setText(log.optString("date") + "　" + log.optString("name")
                    + "　" + WorklogLogic.formatDuration(log.optLong("millis")));
            text.setTextColor(Ui.TEXT);
            text.setTextSize(15);
            text.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 6));
            row.addView(text, new LinearLayout.LayoutParams(0,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            Button delete = Ui.rowButton(row, "削除", ACCENT, false);
            delete.setTextColor(Ui.DANGER);
            delete.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle("記録を削除しますか？")
                    .setMessage(text.getText())
                    .setPositiveButton("削除", (d, w) -> {
                        logs.remove(log);
                        save();
                        buildUi();
                    })
                    .setNegativeButton("やめる", null)
                    .show());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
