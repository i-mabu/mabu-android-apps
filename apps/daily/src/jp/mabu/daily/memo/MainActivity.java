package jp.mabu.daily.memo;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import jp.mabu.common.Ui;

// 📌 まぶメモ（クイックメモ＋チェックリスト・完全オフライン）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(255, 196, 86);
    private SharedPreferences prefs;
    private final List<JSONObject> memos = new ArrayList<>();
    private boolean atList = true;
    private Runnable currentPersist;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("memos", MODE_PRIVATE);
        load();
        showList("");
    }

    // 💾 保存と読み込み
    private void load() {
        memos.clear();
        try {
            JSONArray array = new JSONArray(prefs.getString("items", "[]"));
            for (int i = 0; i < array.length(); i++) {
                memos.add(array.getJSONObject(i));
            }
        } catch (Exception ignored) {
            // 💡 壊れた保存データは空として扱う
        }
        sortMemos();
    }

    private void save() {
        sortMemos();
        JSONArray array = new JSONArray();
        for (JSONObject memo : memos) {
            array.put(memo);
        }
        prefs.edit().putString("items", array.toString()).apply();
    }

    private void sortMemos() {
        memos.sort(Comparator
                .comparing((JSONObject m) -> !m.optBoolean("pinned"))
                .thenComparing(m -> -m.optLong("updated")));
    }

    private JSONObject create(String title, String body) {
        JSONObject memo = new JSONObject();
        try {
            memo.put("id", System.currentTimeMillis());
            memo.put("title", title);
            memo.put("body", body);
            memo.put("pinned", false);
            memo.put("updated", System.currentTimeMillis());
        } catch (Exception ignored) {
            // 💡 JSON生成の失敗は起きない想定
        }
        memos.add(memo);
        save();
        return memo;
    }

    // 📌 一覧画面
    private void showList(String filter) {
        atList = true;
        currentPersist = null;
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶメモ", "メモも買い物リストも、端末の中だけに保存します。", ACCENT);

        EditText search = Ui.input(root, "🔍 検索", false);
        search.setText(filter);
        search.setSelection(search.getText().length());
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                renderCards(root, s.toString());
            }
        });

        Button newButton = Ui.button(root, "＋ 新しいメモ", ACCENT, true);
        newButton.setOnClickListener(v -> showEditor(create("", "")));

        LinearLayout templates = Ui.row(root);
        addTemplate(templates, "🛒 買い物", "買い物リスト",
                "☐ \n☐ \n☐ \n☐ \n☐ ");
        addTemplate(templates, "🎒 持ち物", "持ち物チェック",
                "☐ スマホ\n☐ 財布\n☐ 鍵\n☐ 充電器\n☐ イヤホン\n☐ ");
        addTemplate(templates, "✅ やること", "やること",
                "☐ \n☐ \n☐ ");

        renderCards(root, filter);
    }

    private void addTemplate(LinearLayout row, String label, String title, String body) {
        Button button = Ui.rowButton(row, label, ACCENT, false);
        button.setOnClickListener(v -> showEditor(create(title, body)));
    }

    // 💡 カード一覧だけを描き直す（検索用）
    private LinearLayout cardsHolder;

    private void renderCards(LinearLayout root, String filter) {
        if (cardsHolder != null && cardsHolder.getParent() == root) {
            root.removeView(cardsHolder);
        }
        cardsHolder = new LinearLayout(this);
        cardsHolder.setOrientation(LinearLayout.VERTICAL);
        root.addView(cardsHolder);

        String query = filter.trim().toLowerCase(Locale.ROOT);
        int shown = 0;
        SimpleDateFormat format = new SimpleDateFormat("M/d HH:mm", Locale.JAPAN);
        for (JSONObject memo : memos) {
            String title = memo.optString("title");
            String body = memo.optString("body");
            if (!query.isEmpty()
                    && !(title + "\n" + body).toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }
            shown++;
            LinearLayout card = Ui.card(cardsHolder);
            String heading = (memo.optBoolean("pinned") ? "📌 " : "")
                    + (title.isEmpty() ? "（無題）" : title);
            Ui.text(card, heading, 17, Ui.TEXT, true);
            int[] progress = MemoLogic.checklistProgress(body);
            String meta = format.format(new Date(memo.optLong("updated")));
            if (progress[1] > 0) {
                meta += "　チェック " + progress[0] + "/" + progress[1]
                        + (progress[0] == progress[1] ? " 🎉" : "");
            }
            Ui.muted(card, meta);
            String preview = MemoLogic.preview(body, 90);
            if (!preview.isEmpty()) {
                Ui.text(card, preview, 14, Ui.MUTED, false);
            }
            card.setOnClickListener(v -> showEditor(memo));
            LinearLayout actions = Ui.row(card);
            Button pin = Ui.rowButton(actions,
                    memo.optBoolean("pinned") ? "ピン解除" : "ピン留め", ACCENT, false);
            pin.setOnClickListener(v -> {
                try {
                    memo.put("pinned", !memo.optBoolean("pinned"));
                } catch (Exception ignored) { }
                save();
                showList(filter);
            });
            Button copy = Ui.rowButton(actions, "コピー", ACCENT, false);
            copy.setOnClickListener(v -> Ui.copy(this, "メモ",
                    (title.isEmpty() ? "" : title + "\n") + body));
            Button delete = Ui.rowButton(actions, "削除", ACCENT, false);
            delete.setTextColor(Ui.DANGER);
            delete.setOnClickListener(v -> confirmDelete(memo, filter));
        }
        if (shown == 0) {
            LinearLayout card = Ui.card(cardsHolder);
            Ui.text(card, memos.isEmpty()
                    ? "まだメモがありません。\n「＋ 新しいメモ」かテンプレートからどうぞ。"
                    : "見つかりませんでした。", 15, Ui.MUTED, false);
        }
    }

    private void confirmDelete(JSONObject memo, String filter) {
        new AlertDialog.Builder(this)
                .setTitle("削除しますか？")
                .setMessage("「" + (memo.optString("title").isEmpty()
                        ? "無題" : memo.optString("title")) + "」を削除します。")
                .setPositiveButton("削除", (d, w) -> {
                    memos.remove(memo);
                    save();
                    Ui.toast(this, "削除しました");
                    showList(filter);
                })
                .setNegativeButton("やめる", null)
                .show();
    }

    // 📌 編集画面
    private void showEditor(JSONObject memo) {
        atList = false;
        LinearLayout root = Ui.setup(this, ACCENT);
        Button back = Ui.button(root, "← 一覧へ（自動保存）", ACCENT, false);
        EditText titleInput = Ui.input(root, "タイトル", false);
        titleInput.setText(memo.optString("title"));
        titleInput.setTextSize(20);
        EditText bodyInput = Ui.input(root, "本文…\n☐ でチェックリストになります", true);
        bodyInput.setText(memo.optString("body"));
        bodyInput.setMinHeight(Ui.dp(this, 320));
        TextView count = Ui.muted(root, "");
        Runnable updateCount = () -> count.setText(
                bodyInput.getText().length() + " 文字");
        updateCount.run();
        bodyInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { updateCount.run(); }
        });

        Runnable persist = () -> {
            try {
                memo.put("title", titleInput.getText().toString());
                memo.put("body", bodyInput.getText().toString());
                memo.put("updated", System.currentTimeMillis());
            } catch (Exception ignored) { }
            save();
        };
        currentPersist = persist;
        back.setOnClickListener(v -> {
            persist.run();
            // 💡 空メモは残さない
            if (memo.optString("title").trim().isEmpty()
                    && memo.optString("body").trim().isEmpty()) {
                memos.remove(memo);
                save();
            }
            showList("");
        });

        LinearLayout row1 = Ui.row(root);
        Button addCheck = Ui.rowButton(row1, "☐ 行を追加", ACCENT, false);
        addCheck.setOnClickListener(v -> {
            String text = bodyInput.getText().toString();
            bodyInput.setText(text + (text.isEmpty() || text.endsWith("\n") ? "" : "\n") + "☐ ");
            bodyInput.setSelection(bodyInput.getText().length());
        });
        Button checkView = Ui.rowButton(row1, "☑ チェック表示", ACCENT, true);
        checkView.setOnClickListener(v -> {
            persist.run();
            showChecklist(memo);
        });

        LinearLayout row2 = Ui.row(root);
        Button copy = Ui.rowButton(row2, "コピー", ACCENT, false);
        copy.setOnClickListener(v -> Ui.copy(this, "メモ",
                titleInput.getText() + "\n" + bodyInput.getText()));
        Button share = Ui.rowButton(row2, "共有", ACCENT, false);
        share.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_SUBJECT, titleInput.getText().toString());
            intent.putExtra(Intent.EXTRA_TEXT, bodyInput.getText().toString());
            startActivity(Intent.createChooser(intent, "メモを共有"));
        });
        Button delete = Ui.rowButton(row2, "削除", ACCENT, false);
        delete.setTextColor(Ui.DANGER);
        delete.setOnClickListener(v -> confirmDelete(memo, ""));
    }

    // 📌 チェックリスト表示（タップで切り替え）
    private void showChecklist(JSONObject memo) {
        atList = false;
        currentPersist = null;
        LinearLayout root = Ui.setup(this, ACCENT);
        String title = memo.optString("title");
        Ui.title(root, title.isEmpty() ? "チェックリスト" : title,
                "項目をタップするとチェックが切り替わります。", ACCENT);
        int[] progress = MemoLogic.checklistProgress(memo.optString("body"));
        if (progress[1] > 0) {
            Ui.muted(root, "進み具合：" + progress[0] + " / " + progress[1]
                    + (progress[0] == progress[1] ? "　全部完了 🎉" : ""));
        }
        String[] lines = memo.optString("body").split("\n", -1);
        LinearLayout card = Ui.card(root);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (line.trim().isEmpty()) {
                continue;
            }
            final int index = i;
            if (MemoLogic.isCheckLine(line)) {
                Button item = Ui.button(card, line.trim(), ACCENT,
                        MemoLogic.isChecked(line));
                item.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
                item.setOnClickListener(v -> {
                    try {
                        memo.put("body", MemoLogic.toggleLine(
                                memo.optString("body"), index));
                        memo.put("updated", System.currentTimeMillis());
                    } catch (Exception ignored) { }
                    save();
                    showChecklist(memo);
                });
            } else {
                Ui.text(card, line, 15, Ui.TEXT, false);
            }
        }
        Button edit = Ui.button(root, "✏️ 編集に戻る", ACCENT, false);
        edit.setOnClickListener(v -> showEditor(memo));
        Button back = Ui.button(root, "← 一覧へ", ACCENT, true);
        back.setOnClickListener(v -> showList(""));
    }

    @Override
    public void onBackPressed() {
        if (atList) {
            super.onBackPressed();
        } else {
            if (currentPersist != null) {
                currentPersist.run();
            }
            showList("");
        }
    }
}
