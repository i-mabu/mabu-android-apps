package jp.mabu.tools.calc;

import android.app.Activity;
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

import java.time.LocalDate;

import jp.mabu.common.Ui;

// 📌 まぶ計算（税込・割り勘・割引・単位・日数）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(134, 239, 172);

    private interface Action {
        String run() throws Exception;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ計算", "買い物と割り勘の細かい計算を、さっと。", ACCENT);
        taxCard(root);
        splitCard(root);
        discountCard(root);
        unitCard(root);
        daysCard(root);
    }

    // 💡 カード共通の結果表示と実行
    private TextView resultView(LinearLayout card) {
        return Ui.output(card, "結果がここに出ます");
    }

    private void run(TextView output, Action action) {
        try {
            output.setText(action.run());
        } catch (Exception e) {
            output.setText("⚠️ " + (e.getMessage() == null
                    ? "入力を確認してください" : e.getMessage()));
        }
    }

    // 📌 税込・税抜
    private void taxCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "🧾 税込・税抜");
        EditText amount = Ui.numberInput(card, "金額（円）");
        TextView output = resultView(card);
        LinearLayout row1 = Ui.row(card);
        Button in10 = Ui.rowButton(row1, "10% 税込", ACCENT, true);
        in10.setOnClickListener(v -> run(output, () -> CalcLogic.taxIncluded(
                CalcLogic.parseNumber(amount.getText().toString(), "金額"), 0.10)));
        Button in8 = Ui.rowButton(row1, "8% 税込", ACCENT, false);
        in8.setOnClickListener(v -> run(output, () -> CalcLogic.taxIncluded(
                CalcLogic.parseNumber(amount.getText().toString(), "金額"), 0.08)));
        LinearLayout row2 = Ui.row(card);
        Button out10 = Ui.rowButton(row2, "10% 税抜", ACCENT, false);
        out10.setOnClickListener(v -> run(output, () -> CalcLogic.taxExcluded(
                CalcLogic.parseNumber(amount.getText().toString(), "金額"), 0.10)));
        Button out8 = Ui.rowButton(row2, "8% 税抜", ACCENT, false);
        out8.setOnClickListener(v -> run(output, () -> CalcLogic.taxExcluded(
                CalcLogic.parseNumber(amount.getText().toString(), "金額"), 0.08)));
    }

    // 📌 割り勘
    private void splitCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "🍻 割り勘");
        EditText total = Ui.numberInput(card, "合計（円）");
        EditText people = Ui.numberInput(card, "人数");
        TextView output = resultView(card);
        LinearLayout row = Ui.row(card);
        Button exact = Ui.rowButton(row, "そのまま割る", ACCENT, true);
        exact.setOnClickListener(v -> run(output, () -> CalcLogic.split(
                CalcLogic.parseNumber(total.getText().toString(), "合計"),
                (int) CalcLogic.parseNumber(people.getText().toString(), "人数"),
                false)));
        Button round = Ui.rowButton(row, "100円単位で集める", ACCENT, false);
        round.setOnClickListener(v -> run(output, () -> CalcLogic.split(
                CalcLogic.parseNumber(total.getText().toString(), "合計"),
                (int) CalcLogic.parseNumber(people.getText().toString(), "人数"),
                true)));
    }

    // 📌 割引
    private void discountCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "🏷️ 割引");
        EditText price = Ui.numberInput(card, "定価（円）");
        EditText percent = Ui.numberInput(card, "割引率（%）例: 30");
        TextView output = resultView(card);
        LinearLayout row = Ui.row(card);
        int[] presets = {10, 20, 30, 50};
        for (int preset : presets) {
            Button button = Ui.rowButton(row, preset + "%OFF", ACCENT, false);
            button.setOnClickListener(v -> {
                percent.setText(String.valueOf(preset));
                run(output, () -> CalcLogic.discount(
                        CalcLogic.parseNumber(price.getText().toString(), "定価"),
                        preset));
            });
        }
        Button calc = Ui.button(card, "計算する", ACCENT, true);
        calc.setOnClickListener(v -> run(output, () -> CalcLogic.discount(
                CalcLogic.parseNumber(price.getText().toString(), "定価"),
                CalcLogic.parseNumber(percent.getText().toString(), "割引率"))));
    }

    // 📌 単位変換
    private void unitCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "📏 単位変換");
        EditText value = Ui.numberInput(card, "数値");
        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, CalcLogic.UNITS) {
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
        spinner.setAdapter(adapter);
        spinner.setBackground(Ui.rounded(Ui.SURFACE_2, 14, this));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = Ui.dp(this, 14);
        card.addView(spinner, params);
        TextView output = resultView(card);
        Button convert = Ui.button(card, "変換する", ACCENT, true);
        convert.setOnClickListener(v -> run(output, () -> CalcLogic.convert(
                spinner.getSelectedItemPosition(),
                CalcLogic.parseNumber(value.getText().toString(), "数値"))));
    }

    // 📌 日数
    private void daysCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "📅 日数");
        EditText from = Ui.input(card, "開始日 yyyy-MM-dd", false);
        from.setText(LocalDate.now().toString());
        EditText to = Ui.input(card, "終了日・目標日 yyyy-MM-dd", false);
        to.setText(LocalDate.now().plusDays(30).toString());
        TextView output = resultView(card);
        LinearLayout row = Ui.row(card);
        Button between = Ui.rowButton(row, "2つの日の差", ACCENT, true);
        between.setOnClickListener(v -> run(output, () -> CalcLogic.daysBetween(
                from.getText().toString(), to.getText().toString())));
        Button fromToday = Ui.rowButton(row, "今日から数える", ACCENT, false);
        fromToday.setOnClickListener(v -> run(output, () -> CalcLogic.daysFromToday(
                to.getText().toString())));
    }
}
