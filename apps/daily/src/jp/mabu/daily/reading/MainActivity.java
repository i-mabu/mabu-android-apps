package jp.mabu.daily.reading;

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

import java.util.ArrayList;
import java.util.List;

import jp.mabu.common.Ui;

// 📌 まぶ読書（本の記録・進捗・評価）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(245, 158, 11);
    private static final String[] STATUSES = {"読みたい", "読書中", "読了"};
    private SharedPreferences prefs;
    private final List<JSONObject> books = new ArrayList<>();
    private String filter = "全部";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("reading", MODE_PRIVATE);
        load();
        buildUi();
    }

    private void load() {
        books.clear();
        try {
            JSONArray array = new JSONArray(prefs.getString("books", "[]"));
            for (int i = 0; i < array.length(); i++) {
                books.add(array.getJSONObject(i));
            }
        } catch (Exception ignored) { }
    }

    private void save() {
        JSONArray array = new JSONArray();
        for (JSONObject book : books) {
            array.put(book);
        }
        prefs.edit().putString("books", array.toString()).apply();
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        long finished = books.stream()
                .filter(b -> "読了".equals(b.optString("status"))).count();
        Ui.title(root, "まぶ読書",
                "全 " + books.size() + " 冊・読了 " + finished + " 冊", ACCENT);
        LinearLayout filterCard = Ui.card(root);
        LinearLayout row = Ui.row(filterCard);
        for (String option : new String[] {"全部", "読みたい", "読書中", "読了"}) {
            Button button = Ui.rowButton(row, option, ACCENT, option.equals(filter));
            button.setOnClickListener(v -> {
                filter = option;
                buildUi();
            });
        }
        for (JSONObject book : books) {
            if (!"全部".equals(filter)
                    && !filter.equals(book.optString("status"))) {
                continue;
            }
            bookCard(root, book);
        }
        addCard(root);
    }

    private void bookCard(LinearLayout root, JSONObject book) {
        LinearLayout card = Ui.card(root);
        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            stars.append(i < book.optInt("rating") ? "★" : "☆");
        }
        Ui.text(card, "📖 " + book.optString("title"), 18, Ui.TEXT, true);
        Ui.muted(card, book.optString("status") + "　" + stars
                + (book.optString("author").isEmpty()
                        ? "" : "　" + book.optString("author")));
        int total = book.optInt("totalPages");
        int current = book.optInt("currentPage");
        if (total > 0) {
            Ui.text(card, ReadingLogic.progressBar(current, total)
                    + "（" + current + " / " + total + " ページ）",
                    15, Ui.TEXT, false);
        }
        if (!book.optString("memo").isEmpty()) {
            Ui.muted(card, book.optString("memo"));
        }
        LinearLayout row = Ui.row(card);
        for (String status : STATUSES) {
            Button button = Ui.rowButton(row, status, ACCENT,
                    status.equals(book.optString("status")));
            button.setOnClickListener(v -> {
                try {
                    book.put("status", status);
                    if ("読了".equals(status) && total > 0) {
                        book.put("currentPage", total);
                    }
                } catch (Exception ignored) { }
                save();
                buildUi();
            });
        }
        LinearLayout row2 = Ui.row(card);
        Button page = Ui.rowButton(row2, "ページ更新", ACCENT, false);
        page.setOnClickListener(v -> editPages(book));
        Button rating = Ui.rowButton(row2, "評価", ACCENT, false);
        rating.setOnClickListener(v -> {
            String[] options = {"☆☆☆☆☆", "★☆☆☆☆", "★★☆☆☆",
                    "★★★☆☆", "★★★★☆", "★★★★★"};
            new AlertDialog.Builder(this)
                    .setTitle("評価")
                    .setItems(options, (d, which) -> {
                        try {
                            book.put("rating", which);
                        } catch (Exception ignored) { }
                        save();
                        buildUi();
                    })
                    .show();
        });
        Button delete = Ui.rowButton(row2, "削除", ACCENT, false);
        delete.setTextColor(Ui.DANGER);
        delete.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("本を削除しますか？")
                .setMessage(book.optString("title"))
                .setPositiveButton("削除", (d, w) -> {
                    books.remove(book);
                    save();
                    buildUi();
                })
                .setNegativeButton("やめる", null)
                .show());
    }

    private void editPages(JSONObject book) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(Ui.dp(this, 20), Ui.dp(this, 8),
                Ui.dp(this, 20), Ui.dp(this, 8));
        EditText current = Ui.numberInput(layout, "今のページ");
        current.setText(String.valueOf(book.optInt("currentPage")));
        EditText total = Ui.numberInput(layout, "総ページ数");
        total.setText(String.valueOf(book.optInt("totalPages")));
        new AlertDialog.Builder(this)
                .setTitle("ページを更新")
                .setView(layout)
                .setPositiveButton("保存", (d, w) -> {
                    try {
                        book.put("currentPage", Integer.parseInt(
                                current.getText().toString().trim()));
                        book.put("totalPages", Integer.parseInt(
                                total.getText().toString().trim()));
                    } catch (Exception e) {
                        Ui.toast(this, "ページを数字で入力してください");
                        return;
                    }
                    save();
                    buildUi();
                })
                .setNegativeButton("やめる", null)
                .show();
    }

    private void addCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "＋ 本を追加");
        EditText title = Ui.input(card, "タイトル", false);
        EditText author = Ui.input(card, "著者（任意）", false);
        EditText total = Ui.numberInput(card, "総ページ数（任意）");
        EditText memo = Ui.input(card, "メモ（任意）", false);
        Button add = Ui.button(card, "読みたいに追加", ACCENT, true);
        add.setOnClickListener(v -> {
            if (title.getText().toString().trim().isEmpty()) {
                Ui.toast(this, "タイトルを入力してください");
                return;
            }
            try {
                JSONObject book = new JSONObject();
                book.put("title", title.getText().toString().trim());
                book.put("author", author.getText().toString().trim());
                book.put("status", "読みたい");
                book.put("rating", 0);
                book.put("currentPage", 0);
                String totalText = total.getText().toString().trim();
                book.put("totalPages",
                        totalText.isEmpty() ? 0 : Integer.parseInt(totalText));
                book.put("memo", memo.getText().toString().trim());
                books.add(0, book);
                save();
                buildUi();
            } catch (Exception e) {
                Ui.toast(this, "総ページ数を数字で入力してください");
            }
        });
    }
}
