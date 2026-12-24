package jp.mabu.tools.loan;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

import jp.mabu.common.Ui;

// 📌 まぶローン計算（元利均等返済）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(14, 165, 233);
    private EditText principalInput;
    private EditText rateInput;
    private EditText yearsInput;
    private TextView output;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶローン計算", "元利均等返済の目安を計算します。", ACCENT);
        LinearLayout card = Ui.card(root);
        Ui.label(card, "借入額（万円）");
        principalInput = Ui.numberInput(card, "例: 3000");
        Ui.label(card, "年利（%）");
        rateInput = Ui.numberInput(card, "例: 1.5");
        Ui.label(card, "返済期間（年）");
        yearsInput = Ui.numberInput(card, "例: 35");
        Button calculate = Ui.button(card, "計算する", ACCENT, true);
        calculate.setOnClickListener(v -> calculate());
        output = Ui.output(card, "金額・金利・年数を入れてください。");
        Ui.muted(card, "手数料やボーナス返済は含みません。実際の契約条件で確認してください。");
    }

    private void calculate() {
        try {
            double principal = Double.parseDouble(
                    principalInput.getText().toString().trim()) * 10000;
            double rate = Double.parseDouble(rateInput.getText().toString().trim());
            int years = Integer.parseInt(yearsInput.getText().toString().trim());
            double monthly = LoanLogic.monthlyPayment(principal, rate, years);
            double total = monthly * years * 12;
            StringBuilder text = new StringBuilder();
            text.append(String.format(Locale.JAPAN, "毎月の返済額: %,d円%n",
                    Math.round(monthly)));
            text.append(String.format(Locale.JAPAN, "返済総額: %,d円%n",
                    Math.round(total)));
            text.append(String.format(Locale.JAPAN, "利息の合計: %,d円%n%n",
                    Math.round(total - principal)));
            for (int year : new int[]{1, 5, 10, 20, years}) {
                if (year > 0 && year <= years) {
                    text.append(String.format(Locale.JAPAN, "%d年後の残高: %,d円%n",
                            year, Math.round(LoanLogic.balanceAfter(
                                    principal, rate, years, year * 12))));
                }
            }
            output.setText(text.toString().trim());
        } catch (NumberFormatException e) {
            output.setText("数字を正しく入れてください。");
        }
    }
}
