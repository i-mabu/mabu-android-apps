package jp.mabu.tools.probability;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import jp.mabu.common.Ui;

// 📌 まぶ確率（ガチャ確率・連続の確率）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(139, 92, 246);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ確率",
                "ガチャの排出率と回数から、当たる確率を出します。", ACCENT);
        gachaCard(root);
        streakCard(root);
    }

    private double parse(EditText input) {
        return Double.parseDouble(input.getText().toString().trim());
    }

    private void gachaCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "🎲 ガチャ確率");
        EditText rate = Ui.numberInput(card, "排出率（%）");
        rate.setText("3");
        EditText draws = Ui.numberInput(card, "引く回数");
        draws.setText("100");
        TextView output = Ui.output(card, "結果がここに出ます");
        Button calc = Ui.button(card, "計算する", ACCENT, true);
        calc.setOnClickListener(v -> {
            try {
                output.setText(ProbabilityLogic.gacha(
                        parse(rate), (int) parse(draws)));
            } catch (Exception e) {
                output.setText("⚠️ 排出率と回数を数字で入力してください");
            }
        });
        LinearLayout row = Ui.row(card);
        for (double preset : new double[] {0.5, 1, 3, 5}) {
            Button button = Ui.rowButton(row, preset + "%", ACCENT, false);
            button.setOnClickListener(v -> {
                rate.setText(String.valueOf(preset));
                calc.performClick();
            });
        }
    }

    private void streakCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "🔁 連続の確率");
        EditText label = Ui.input(card, "何が起きる？（例: コインの表）", false);
        label.setText("コインの表");
        EditText rate = Ui.numberInput(card, "1回の確率（%）");
        rate.setText("50");
        EditText times = Ui.numberInput(card, "連続回数");
        times.setText("5");
        TextView output = Ui.output(card, "結果がここに出ます");
        Button calc = Ui.button(card, "計算する", ACCENT, false);
        calc.setOnClickListener(v -> {
            try {
                output.setText(ProbabilityLogic.streak(
                        label.getText().toString().trim(),
                        parse(rate), (int) parse(times)));
            } catch (Exception e) {
                output.setText("⚠️ 確率と回数を数字で入力してください");
            }
        });
    }
}
