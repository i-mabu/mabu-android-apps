package jp.mabu.daily.habit;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jp.mabu.common.Ui;

// 📌 まぶ習慣（今日のチェック・連続記録・直近7日）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(249, 168, 212);
    private SharedPreferences prefs;
    private final List<JSONObject> habits = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("habit", MODE_PRIVATE);
        load();
        buildUi();
    }

    private void load() {
        habits.clear();
        try {
            JSONArray array = new JSONArray(prefs.getString("habits", "[]"));
            for (int i = 0; i < array.length(); i++) {
                habits.add(array.getJSONObject(i));
            }
        } catch (Exception ignored) {
            // 💡 壊れた保存データは空として扱う
        }
    }

    private void save() {
        JSONArray array = new JSONArray();
        for (JSONObject habit : habits) {
            array.put(habit);
        }
        prefs.edit().putString("habits", array.toString()).apply();
    }

    private Set<String> doneDates(JSONObject habit) {
        Set<String> dates = new HashSet<>();
        JSONArray array = habit.optJSONArray("done");
        if (array != null) {
            for (int i = 0; i < array.length(); i++) {
                dates.add(array.optString(i));
            }
        }
        return dates;
    }

    private void setDoneDates(JSONObject habit, Set<String> dates) {
        try {
            JSONArray array = new JSONArray();
            List<String> sorted = new ArrayList<>(dates);
            sorted.sort(String::compareTo);
            for (String date : sorted) {
                array.put(date);
            }
            habit.put("done", array);
        } catch (Exception ignored) { }
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        LocalDate today = LocalDate.now();
        int doneToday = 0;
        for (JSONObject habit : habits) {
            if (doneDates(habit).contains(today.toString())) {
                doneToday++;
            }
        }
        Ui.title(root, "まぶ習慣",
                habits.isEmpty()
                        ? "小さな習慣を、毎日チェックしていきましょう。"
                        : "今日は " + doneToday + " / " + habits.size() + " 達成"
                                + (doneToday == habits.size() ? " 🎉 全部できました！" : ""),
                ACCENT);

        for (JSONObject habit : habits) {
            habitCard(root, habit, today);
        }

        LinearLayout addCard = Ui.card(root);
        Ui.label(addCard, "＋ 習慣を追加");
        EditText name = Ui.input(addCard, "例: ストレッチ、コードを書く、水を飲む", false);
        Button add = Ui.button(addCard, "追加する", ACCENT, true);
        add.setOnClickListener(v -> {
            String value = name.getText().toString().trim();
            if (value.isEmpty()) {
                Ui.toast(this, "習慣の名前を入力してください");
                return;
            }
            addHabit(value);
        });
        LinearLayout presets = Ui.row(addCard);
        addPreset(presets, "🚶 散歩");
        addPreset(presets, "💧 水を飲む");
        addPreset(presets, "📚 読書");
        LinearLayout presets2 = Ui.row(addCard);
        addPreset(presets2, "🧘 ストレッチ");
        addPreset(presets2, "💻 開発");
        addPreset(presets2, "🌙 早寝");
    }

    private void addPreset(LinearLayout row, String name) {
        Button button = Ui.rowButton(row, name, ACCENT, false);
        button.setOnClickListener(v -> addHabit(name));
    }

    private void addHabit(String name) {
        try {
            JSONObject habit = new JSONObject();
            habit.put("id", System.currentTimeMillis());
            habit.put("name", name);
            habit.put("done", new JSONArray());
            habits.add(habit);
            save();
            buildUi();
        } catch (Exception ignored) { }
    }

    private void habitCard(LinearLayout root, JSONObject habit, LocalDate today) {
        LinearLayout card = Ui.card(root);
        Set<String> dates = doneDates(habit);
        boolean doneToday = dates.contains(today.toString());
        int streak = HabitLogic.streak(dates, today);
        Ui.text(card, habit.optString("name"), 19, Ui.TEXT, true);
        Ui.muted(card, "🔥 連続 " + streak + " 日　直近7日 "
                + HabitLogic.last7Days(dates, today) + "/7　通算 "
                + dates.size() + " 回\n"
                + HabitLogic.weekDots(dates, today) + "（左が6日前・右が今日）");
        LinearLayout row = Ui.row(card);
        Button toggle = Ui.rowButton(row,
                doneToday ? "✅ 今日は達成済み（取り消す）" : "今日できた！",
                ACCENT, !doneToday);
        toggle.setOnClickListener(v -> {
            if (doneToday) {
                dates.remove(today.toString());
            } else {
                dates.add(today.toString());
                Ui.toast(this, "おつかれさま 🎉 連続 "
                        + HabitLogic.streak(dates, today) + " 日目");
            }
            setDoneDates(habit, dates);
            save();
            buildUi();
        });
        Button delete = Ui.rowButton(row, "削除", ACCENT, false);
        delete.setTextColor(Ui.DANGER);
        delete.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("習慣を削除しますか？")
                .setMessage("「" + habit.optString("name") + "」の記録も消えます。")
                .setPositiveButton("削除", (d, w) -> {
                    habits.remove(habit);
                    save();
                    buildUi();
                })
                .setNegativeButton("やめる", null)
                .show());
    }
}
