package jp.mabu.play.flashcard;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jp.mabu.common.Ui;

// 📌 まぶ単語帳（めくって覚える・シャッフル・覚えた管理）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(129, 140, 248);
    private SharedPreferences prefs;
    private final List<JSONObject> cards = new ArrayList<>();
    private final List<Integer> order = new ArrayList<>();
    private int position = 0;
    private boolean showingBack = false;
    private boolean unknownOnly = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("flashcard", MODE_PRIVATE);
        load();
        rebuildOrder(false);
        buildUi();
    }

    private void load() {
        cards.clear();
        try {
            JSONArray array = new JSONArray(prefs.getString("cards", "[]"));
            for (int i = 0; i < array.length(); i++) {
                cards.add(array.getJSONObject(i));
            }
        } catch (Exception ignored) { }
    }

    private void save() {
        JSONArray array = new JSONArray();
        for (JSONObject card : cards) {
            array.put(card);
        }
        prefs.edit().putString("cards", array.toString()).apply();
    }

    private void rebuildOrder(boolean shuffle) {
        order.clear();
        for (int i = 0; i < cards.size(); i++) {
            if (unknownOnly && cards.get(i).optBoolean("known")) {
                continue;
            }
            order.add(i);
        }
        if (shuffle) {
            Collections.shuffle(order, new SecureRandom());
        }
        position = 0;
        showingBack = false;
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        long known = cards.stream().filter(c -> c.optBoolean("known")).count();
        Ui.title(root, "まぶ単語帳",
                cards.isEmpty()
                        ? "カードを追加して、めくりながら覚えましょう。"
                        : "全 " + cards.size() + " 枚・覚えた " + known + " 枚",
                ACCENT);
        studyCard(root);
        addCard(root);
        listCard(root);
    }

    // 📌 学習カード
    private void studyCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        if (order.isEmpty()) {
            Ui.text(card, cards.isEmpty()
                    ? "まだカードがありません。下から追加してください。"
                    : "表示できるカードがありません。\n「覚えていないものだけ」を切るか、覚えた印を外してください。",
                    15, Ui.MUTED, false);
        } else {
            JSONObject current = cards.get(order.get(position));
            Ui.muted(card, (position + 1) + " / " + order.size()
                    + (current.optBoolean("known") ? "　✅ 覚えた" : ""));
            TextView face = Ui.text(card,
                    showingBack ? current.optString("back")
                            : current.optString("front"),
                    30, Ui.TEXT, true);
            face.setGravity(Gravity.CENTER);
            face.setPadding(0, Ui.dp(this, 36), 0, Ui.dp(this, 36));
            face.setBackground(Ui.rounded(Ui.SURFACE_2, 16, this));
            face.setOnClickListener(v -> {
                showingBack = !showingBack;
                buildUi();
            });
            Ui.muted(card, showingBack ? "裏面（タップで表面へ）" : "表面（タップで裏面へ）");
            LinearLayout row = Ui.row(card);
            Button prev = Ui.rowButton(row, "← 前へ", ACCENT, false);
            prev.setOnClickListener(v -> {
                position = (position - 1 + order.size()) % order.size();
                showingBack = false;
                buildUi();
            });
            Button next = Ui.rowButton(row, "次へ →", ACCENT, true);
            next.setOnClickListener(v -> {
                position = (position + 1) % order.size();
                showingBack = false;
                buildUi();
            });
            LinearLayout row2 = Ui.row(card);
            Button knownButton = Ui.rowButton(row2,
                    current.optBoolean("known") ? "覚えた印を外す" : "✅ 覚えた",
                    ACCENT, false);
            knownButton.setOnClickListener(v -> {
                try {
                    current.put("known", !current.optBoolean("known"));
                } catch (Exception ignored) { }
                save();
                if (unknownOnly) {
                    rebuildOrder(false);
                }
                buildUi();
            });
            Button shuffle = Ui.rowButton(row2, "🔀 シャッフル", ACCENT, false);
            shuffle.setOnClickListener(v -> {
                rebuildOrder(true);
                buildUi();
            });
        }
        Button filter = Ui.button(card,
                unknownOnly ? "全部を表示する" : "覚えていないものだけ表示",
                ACCENT, false);
        filter.setOnClickListener(v -> {
            unknownOnly = !unknownOnly;
            rebuildOrder(false);
            buildUi();
        });
    }

    // 📌 カード追加
    private void addCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "＋ カードを追加");
        EditText front = Ui.input(card, "表面（例: apple）", false);
        EditText back = Ui.input(card, "裏面（例: りんご）", false);
        Button add = Ui.button(card, "追加する", ACCENT, true);
        add.setOnClickListener(v -> {
            if (front.getText().toString().trim().isEmpty()
                    || back.getText().toString().trim().isEmpty()) {
                Ui.toast(this, "表面と裏面を入力してください");
                return;
            }
            addOne(front.getText().toString().trim(),
                    back.getText().toString().trim());
            rebuildOrder(false);
            buildUi();
        });
        Ui.label(card, "まとめて追加");
        EditText bulk = Ui.input(card, "1行に1枚「表面,裏面」の形式", true);
        Button bulkAdd = Ui.button(card, "まとめて追加する", ACCENT, false);
        bulkAdd.setOnClickListener(v -> {
            List<String[]> parsed = FlashcardLogic.parseCards(
                    bulk.getText().toString());
            if (parsed.isEmpty()) {
                Ui.toast(this, "「表面,裏面」の形式で入力してください");
                return;
            }
            for (String[] pair : parsed) {
                addOne(pair[0], pair[1]);
            }
            rebuildOrder(false);
            Ui.toast(this, parsed.size() + " 枚追加しました");
            buildUi();
        });
        Button sample = Ui.button(card, "サンプル（英単語10枚）を入れる", ACCENT, false);
        sample.setOnClickListener(v -> {
            String[][] samples = {
                {"apple", "りんご"}, {"book", "本"}, {"cat", "ねこ"},
                {"dog", "いぬ"}, {"egg", "たまご"}, {"fish", "さかな"},
                {"good", "よい"}, {"house", "家"}, {"ice", "氷"},
                {"juice", "ジュース"}
            };
            for (String[] pair : samples) {
                addOne(pair[0], pair[1]);
            }
            rebuildOrder(false);
            buildUi();
        });
    }

    private void addOne(String front, String back) {
        try {
            JSONObject card = new JSONObject();
            card.put("front", front);
            card.put("back", back);
            card.put("known", false);
            cards.add(card);
            save();
        } catch (Exception ignored) { }
    }

    // 📌 カード一覧
    private void listCard(LinearLayout root) {
        if (cards.isEmpty()) {
            return;
        }
        LinearLayout card = Ui.card(root);
        Ui.label(card, "🧾 カード一覧（" + cards.size() + "枚）");
        for (JSONObject item : new ArrayList<>(cards)) {
            LinearLayout row = Ui.row(card);
            TextView text = new TextView(this);
            text.setText((item.optBoolean("known") ? "✅ " : "")
                    + item.optString("front") + " → " + item.optString("back"));
            text.setTextColor(Ui.TEXT);
            text.setTextSize(15);
            text.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 6));
            row.addView(text, new LinearLayout.LayoutParams(
                    0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            Button delete = Ui.rowButton(row, "削除", ACCENT, false);
            delete.setTextColor(Ui.DANGER);
            delete.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle("このカードを削除しますか？")
                    .setMessage(text.getText())
                    .setPositiveButton("削除", (d, w) -> {
                        cards.remove(item);
                        save();
                        rebuildOrder(false);
                        buildUi();
                    })
                    .setNegativeButton("やめる", null)
                    .show());
        }
    }
}
