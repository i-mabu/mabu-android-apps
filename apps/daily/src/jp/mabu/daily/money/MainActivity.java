package jp.mabu.daily.money;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import jp.mabu.common.Ui;

// 📌 まぶお小遣い帳（収入・支出・今月の残り・CSV共有）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(250, 204, 21);
    private SharedPreferences prefs;
    private final List<JSONObject> records = new ArrayList<>();
    private boolean incomeMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("money", MODE_PRIVATE);
        load();
        buildUi();
    }

    private void load() {
        records.clear();
        try {
            JSONArray array = new JSONArray(prefs.getString("records", "[]"));
            for (int i = 0; i < array.length(); i++) {
                records.add(array.getJSONObject(i));
            }
        } catch (Exception ignored) {
            // 💡 壊れた保存データは空として扱う
        }
        sortRecords();
    }

    private void save() {
        sortRecords();
        JSONArray array = new JSONArray();
        for (JSONObject record : records) {
            array.put(record);
        }
        prefs.edit().putString("records", array.toString()).apply();
    }

    private void sortRecords() {
        records.sort(Comparator
                .comparing((JSONObject r) -> r.optString("date"))
                .thenComparingLong(r -> r.optLong("id"))
                .reversed());
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶお小遣い帳",
                "収入と支出を記録して、今月あといくら使えるか見ます。", ACCENT);
        summaryCard(root);
        addCard(root);
        listCard(root);
    }

    // 📌 今月のまとめ
    private void summaryCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        String month = YearMonth.now().toString();
        long income = 0;
        long expense = 0;
        long balanceAll = 0;
        for (JSONObject record : records) {
            long amount = record.optLong("amount");
            balanceAll += amount;
            if (record.optString("date").startsWith(month)) {
                if (amount >= 0) {
                    income += amount;
                } else {
                    expense += -amount;
                }
            }
        }
        Ui.label(card, "📅 " + YearMonth.now().getMonthValue() + "月のまとめ");
        Ui.text(card, "収入 " + MoneyLogic.yen(income)
                + "　支出 " + MoneyLogic.yen(expense)
                + "\n今月の収支 " + MoneyLogic.signedYen(income - expense)
                + "\n通算残高 " + MoneyLogic.signedYen(balanceAll),
                16, Ui.TEXT, false);
        Ui.spacer(card, 8);
        long budget = prefs.getLong("budget", 0);
        if (budget > 0) {
            long remaining = budget - expense;
            Ui.text(card, "今月の予算 " + MoneyLogic.yen(budget)
                    + "・残り " + MoneyLogic.signedYen(remaining) + "\n"
                    + MoneyLogic.dailyBudget(remaining,
                            LocalDate.now().getDayOfMonth(),
                            YearMonth.now().lengthOfMonth()),
                    15, remaining >= 0 ? ACCENT : Ui.DANGER, true);
        }
        LinearLayout row = Ui.row(card);
        EditText budgetInput = new EditText(this);
        budgetInput.setHint("今月の予算（円）");
        budgetInput.setHintTextColor(Ui.MUTED);
        budgetInput.setTextColor(Ui.TEXT);
        budgetInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        if (budget > 0) {
            budgetInput.setText(String.valueOf(budget));
        }
        budgetInput.setPadding(Ui.dp(this, 14), Ui.dp(this, 14),
                Ui.dp(this, 14), Ui.dp(this, 14));
        budgetInput.setBackground(Ui.rounded(Ui.SURFACE_2, 14, this));
        row.addView(budgetInput, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button setBudget = Ui.rowButton(row, "予算を設定", ACCENT, false);
        setBudget.setOnClickListener(v -> {
            try {
                long value = Long.parseLong(budgetInput.getText().toString().trim());
                prefs.edit().putLong("budget", value).apply();
                buildUi();
            } catch (Exception e) {
                Ui.toast(this, "予算を数字で入力してください");
            }
        });
    }

    // 📌 記録の追加
    private void addCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "✏️ 記録する");
        LinearLayout modeRow = Ui.row(card);
        Button expenseButton = Ui.rowButton(modeRow, "支出", ACCENT, !incomeMode);
        Button incomeButton = Ui.rowButton(modeRow, "収入", ACCENT, incomeMode);
        expenseButton.setOnClickListener(v -> {
            incomeMode = false;
            buildUi();
        });
        incomeButton.setOnClickListener(v -> {
            incomeMode = true;
            buildUi();
        });
        EditText amount = Ui.numberInput(card, "金額（円）");
        EditText memo = Ui.input(card, "メモ（例: コンビニ、サーバー代）", false);
        EditText date = Ui.input(card, "日付 yyyy-MM-dd", false);
        date.setText(LocalDate.now().toString());

        Spinner category = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, MoneyLogic.CATEGORIES) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView view = (TextView) super.getView(position, convertView, parent);
                view.setTextColor(Ui.TEXT);
                view.setTextSize(16);
                view.setPadding(Ui.dp(MainActivity.this, 14), Ui.dp(MainActivity.this, 14),
                        Ui.dp(MainActivity.this, 14), Ui.dp(MainActivity.this, 14));
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView view = (TextView) super.getDropDownView(
                        position, convertView, parent);
                view.setTextColor(Color.rgb(20, 24, 34));
                view.setTextSize(16);
                view.setPadding(Ui.dp(MainActivity.this, 16), Ui.dp(MainActivity.this, 16),
                        Ui.dp(MainActivity.this, 16), Ui.dp(MainActivity.this, 16));
                return view;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        category.setAdapter(adapter);
        category.setSelection(incomeMode ? MoneyLogic.CATEGORIES.length - 1 : 0);
        category.setBackground(Ui.rounded(Ui.SURFACE_2, 14, this));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = Ui.dp(this, 14);
        card.addView(category, params);

        Button add = Ui.button(card, incomeMode ? "＋ 収入を記録" : "＋ 支出を記録",
                ACCENT, true);
        add.setOnClickListener(v -> {
            try {
                long value = Math.abs(Long.parseLong(
                        amount.getText().toString().trim().replace(",", "")));
                LocalDate.parse(date.getText().toString().trim());
                JSONObject record = new JSONObject();
                record.put("id", System.currentTimeMillis());
                record.put("date", date.getText().toString().trim());
                record.put("category", category.getSelectedItem().toString());
                record.put("amount", incomeMode ? value : -value);
                record.put("memo", memo.getText().toString().trim());
                records.add(record);
                save();
                Ui.toast(this, "記録しました");
                buildUi();
            } catch (Exception e) {
                Ui.toast(this, "金額と日付を確認してください");
            }
        });
    }

    // 📌 履歴とカテゴリ別集計
    private void listCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "🧾 履歴");
        if (records.isEmpty()) {
            Ui.muted(card, "まだ記録がありません。");
            return;
        }
        String month = YearMonth.now().toString();
        StringBuilder totals = new StringBuilder();
        for (String category : MoneyLogic.CATEGORIES) {
            long sum = 0;
            for (JSONObject record : records) {
                if (record.optString("date").startsWith(month)
                        && category.equals(record.optString("category"))) {
                    sum += record.optLong("amount");
                }
            }
            if (sum != 0) {
                totals.append(category).append(' ')
                        .append(MoneyLogic.signedYen(sum)).append("　");
            }
        }
        if (totals.length() > 0) {
            Ui.muted(card, "今月のカテゴリ別: " + totals);
        }
        int shown = 0;
        for (JSONObject record : records) {
            if (++shown > 50) {
                Ui.muted(card, "ほか " + (records.size() - 50) + " 件（CSVには全部入ります）");
                break;
            }
            LinearLayout row = Ui.row(card);
            long amount = record.optLong("amount");
            TextView text = new TextView(this);
            text.setText(record.optString("date").substring(5) + "　"
                    + record.optString("category")
                    + (record.optString("memo").isEmpty()
                            ? "" : "・" + record.optString("memo"))
                    + "\n" + MoneyLogic.signedYen(amount));
            text.setTextColor(amount >= 0 ? ACCENT : Ui.TEXT);
            text.setTextSize(15);
            text.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 6));
            row.addView(text, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            Button delete = Ui.rowButton(row, "削除", ACCENT, false);
            delete.setTextColor(Ui.DANGER);
            delete.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle("この記録を削除しますか？")
                    .setMessage(text.getText())
                    .setPositiveButton("削除", (d, w) -> {
                        records.remove(record);
                        save();
                        buildUi();
                    })
                    .setNegativeButton("やめる", null)
                    .show());
        }
        LinearLayout row = Ui.row(card);
        Button copyCsv = Ui.rowButton(row, "CSVをコピー", ACCENT, false);
        copyCsv.setOnClickListener(v -> Ui.copy(this, "お小遣い帳CSV", buildCsv()));
        Button shareCsv = Ui.rowButton(row, "CSVを共有", ACCENT, true);
        shareCsv.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_SUBJECT, "まぶお小遣い帳 CSV");
            intent.putExtra(Intent.EXTRA_TEXT, buildCsv());
            startActivity(Intent.createChooser(intent, "CSVを共有"));
        });
    }

    private String buildCsv() {
        StringBuilder out = new StringBuilder("日付,カテゴリ,金額,メモ\n");
        List<JSONObject> sorted = new ArrayList<>(records);
        sorted.sort(Comparator.comparing((JSONObject r) -> r.optString("date")));
        for (JSONObject record : sorted) {
            out.append(MoneyLogic.csvRow(
                    record.optString("date"),
                    record.optString("category"),
                    record.optLong("amount"),
                    record.optString("memo"))).append('\n');
        }
        return out.toString();
    }
}
