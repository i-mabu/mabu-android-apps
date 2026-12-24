package jp.mabu.daily.diary;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jp.mabu.common.Ui;

// 📌 まぶ日記（気分と一緒に記録・検索・連続記録）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(250, 204, 21);
    private static final String[] MOODS = {"😄", "🙂", "😐", "😞", "😴"};
    private SharedPreferences prefs;
    private final List<JSONObject> entries = new ArrayList<>();
    private String selectedMood = "🙂";
    private String query = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("diary", MODE_PRIVATE);
        load();
        buildUi();
    }

    private void load() {
        entries.clear();
        try {
            JSONArray array = new JSONArray(prefs.getString("entries", "[]"));
            for (int i = 0; i < array.length(); i++) {
                entries.add(array.getJSONObject(i));
            }
        } catch (Exception ignored) { }
    }

    private void save() {
        JSONArray array = new JSONArray();
        for (JSONObject entry : entries) {
            array.put(entry);
        }
        prefs.edit().putString("entries", array.toString()).apply();
    }

    private int streak() {
        int count = 0;
        LocalDate day = LocalDate.now();
        while (true) {
            String date = day.toString();
            boolean found = entries.stream()
                    .anyMatch(e -> date.equals(e.optString("date")));
            if (!found) {
                if (count == 0) {
                    day = day.minusDays(1);
                    String yesterday = day.toString();
                    if (entries.stream().noneMatch(
                            e -> yesterday.equals(e.optString("date")))) {
                        return 0;
                    }
                    continue;
                }
                return count;
            }
            count++;
            day = day.minusDays(1);
        }
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ日記",
                "全 " + entries.size() + " 日分・連続 " + streak() + " 日", ACCENT);
        todayCard(root);
        searchCard(root);
        listCard(root);
    }

    private JSONObject todayEntry() {
        String today = LocalDate.now().toString();
        for (JSONObject entry : entries) {
            if (today.equals(entry.optString("date"))) {
                return entry;
            }
        }
        return null;
    }

    private void todayCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        JSONObject today = todayEntry();
        Ui.label(card, "📝 今日の日記（" + LocalDate.now() + "）");
        if (today != null) {
            selectedMood = today.optString("mood", selectedMood);
        }
        LinearLayout moodRow = Ui.row(card);
        for (String mood : MOODS) {
            Button button = Ui.rowButton(moodRow, mood, ACCENT,
                    mood.equals(selectedMood));
            button.setTextSize(20);
            button.setOnClickListener(v -> {
                selectedMood = mood;
                buildUi();
            });
        }
        EditText body = Ui.input(card, "今日あったこと、考えたこと", true);
        body.setMinHeight(Ui.dp(this, 140));
        if (today != null) {
            body.setText(today.optString("body"));
        }
        TextView count = Ui.muted(card, body.getText().length() + " 文字");
        body.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                count.setText(s.length() + " 文字");
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
        Button save = Ui.button(card, "保存する", ACCENT, true);
        save.setOnClickListener(v -> {
            try {
                JSONObject entry = today != null ? today : new JSONObject();
                entry.put("date", LocalDate.now().toString());
                entry.put("mood", selectedMood);
                entry.put("body", body.getText().toString());
                if (today == null) {
                    entries.add(0, entry);
                }
                save();
                Ui.toast(this, "保存しました");
                buildUi();
            } catch (Exception ignored) { }
        });
        Ui.muted(card, "日記は端末の中だけに保存されます。");
    }

    private void searchCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        EditText search = Ui.input(card, "過去の日記を検索", false);
        search.setText(query);
        Button button = Ui.button(card, "検索する", ACCENT, false);
        button.setOnClickListener(v -> {
            query = search.getText().toString().trim();
            buildUi();
        });
    }

    private void listCard(LinearLayout root) {
        List<JSONObject> sorted = new ArrayList<>(entries);
        sorted.sort((a, b) -> b.optString("date").compareTo(a.optString("date")));
        int shown = 0;
        for (JSONObject entry : sorted) {
            if (!query.isEmpty()
                    && !entry.optString("body").contains(query)
                    && !entry.optString("date").contains(query)) {
                continue;
            }
            shown++;
            LinearLayout card = Ui.card(root);
            Ui.text(card, entry.optString("mood") + " " + entry.optString("date"),
                    17, Ui.TEXT, true);
            Ui.text(card, entry.optString("body"), 15, Ui.TEXT, false);
            Button delete = Ui.button(card, "削除", ACCENT, false);
            delete.setTextColor(Ui.DANGER);
            delete.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle("この日記を削除しますか？")
                    .setMessage(entry.optString("date"))
                    .setPositiveButton("削除", (d, w) -> {
                        entries.remove(entry);
                        save();
                        buildUi();
                    })
                    .setNegativeButton("やめる", null)
                    .show());
        }
        if (shown == 0) {
            LinearLayout card = Ui.card(root);
            Ui.muted(card, entries.isEmpty()
                    ? "まだ日記がありません。今日の分から書きましょう。"
                    : "検索に合う日記がありません。");
        }
    }
}
