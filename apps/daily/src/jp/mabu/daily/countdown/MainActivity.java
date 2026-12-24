package jp.mabu.daily.countdown;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import jp.mabu.common.Ui;

// 📌 まぶカウントダウン（予定・誕生日までの日数）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(45, 212, 191);
    private SharedPreferences prefs;
    private final List<JSONObject> events = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("countdown", MODE_PRIVATE);
        load();
        buildUi();
    }

    private void load() {
        events.clear();
        try {
            JSONArray array = new JSONArray(prefs.getString("events", "[]"));
            for (int i = 0; i < array.length(); i++) {
                events.add(array.getJSONObject(i));
            }
        } catch (Exception ignored) { }
    }

    private void save() {
        JSONArray array = new JSONArray();
        for (JSONObject event : events) {
            array.put(event);
        }
        prefs.edit().putString("events", array.toString()).apply();
    }

    private LocalDate targetOf(JSONObject event, LocalDate today) {
        LocalDate date = LocalDate.parse(event.optString("date"));
        return event.optBoolean("yearly")
                ? CountdownLogic.nextYearly(date, today) : date;
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        LocalDate today = LocalDate.now();
        Ui.title(root, "まぶカウントダウン",
                "予定や誕生日まで、あと何日かを見ます。", ACCENT);

        List<JSONObject> sorted = new ArrayList<>(events);
        sorted.sort(Comparator.comparing(event -> targetOf(event, today)));
        if (sorted.isEmpty()) {
            LinearLayout card = Ui.card(root);
            Ui.text(card, "まだ予定がありません。下から追加してください。",
                    15, Ui.MUTED, false);
        }
        for (JSONObject event : sorted) {
            LocalDate target = targetOf(event, today);
            LinearLayout card = Ui.card(root);
            Ui.text(card, (event.optBoolean("yearly") ? "🎂 " : "📅 ")
                    + event.optString("name"), 19, Ui.TEXT, true);
            Ui.text(card, CountdownLogic.describe(target, today),
                    26, ACCENT, true);
            Ui.muted(card, target.toString()
                    + (event.optBoolean("yearly") ? "（毎年）" : ""));
            Button delete = Ui.button(card, "削除", ACCENT, false);
            delete.setTextColor(Ui.DANGER);
            delete.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle("予定を削除しますか？")
                    .setMessage(event.optString("name"))
                    .setPositiveButton("削除", (d, w) -> {
                        events.remove(event);
                        save();
                        buildUi();
                    })
                    .setNegativeButton("やめる", null)
                    .show());
        }

        LinearLayout addCard = Ui.card(root);
        Ui.label(addCard, "＋ 予定を追加");
        EditText name = Ui.input(addCard, "名前（例: 旅行、誕生日、締切）", false);
        EditText date = Ui.input(addCard, "日付 yyyy-MM-dd", false);
        date.setText(today.plusDays(30).toString());
        CheckBox yearly = new CheckBox(this);
        yearly.setText("毎年繰り返す（誕生日・記念日）");
        yearly.setTextColor(Ui.TEXT);
        yearly.setTextSize(15);
        addCard.addView(yearly);
        Ui.spacer(addCard, 8);
        Button add = Ui.button(addCard, "追加する", ACCENT, true);
        add.setOnClickListener(v -> {
            try {
                String eventName = name.getText().toString().trim();
                if (eventName.isEmpty()) {
                    Ui.toast(this, "名前を入力してください");
                    return;
                }
                LocalDate.parse(date.getText().toString().trim());
                JSONObject event = new JSONObject();
                event.put("name", eventName);
                event.put("date", date.getText().toString().trim());
                event.put("yearly", yearly.isChecked());
                events.add(event);
                save();
                buildUi();
            } catch (Exception e) {
                Ui.toast(this, "日付を yyyy-MM-dd 形式で入力してください");
            }
        });
    }
}
