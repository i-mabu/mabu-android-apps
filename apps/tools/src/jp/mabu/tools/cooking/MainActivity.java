package jp.mabu.tools.cooking;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import jp.mabu.common.Ui;

// 📌 まぶ料理換算（さじ・カップ・材料の重さ・人数倍率）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(234, 88, 12);
    private static final String[] INGREDIENTS = {
        "砂糖", "塩", "小麦粉", "片栗粉", "パン粉", "味噌", "バター", "水・液体"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ料理換算",
                "大さじ1=15ml、小さじ1=5ml、カップ1=200mlです。", ACCENT);
        spoonCard(root);
        ingredientCard(root);
        scaleCard(root);
        ovenCard(root);
    }

    private double parse(EditText input) {
        String text = input.getText().toString().trim();
        return text.isEmpty() ? 0 : Double.parseDouble(text);
    }

    private void spoonCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "🥄 さじ・カップ ⇄ ml");
        EditText tablespoons = Ui.numberInput(card, "大さじ（杯）");
        EditText teaspoons = Ui.numberInput(card, "小さじ（杯）");
        EditText cups = Ui.numberInput(card, "カップ（杯）");
        EditText ml = Ui.numberInput(card, "ml");
        TextView output = Ui.output(card, "結果がここに出ます");
        LinearLayout row = Ui.row(card);
        Button toMl = Ui.rowButton(row, "mlにする", ACCENT, true);
        toMl.setOnClickListener(v -> {
            try {
                output.setText(CookingLogic.spoonToMl(
                        parse(tablespoons), parse(teaspoons), parse(cups)));
            } catch (Exception e) {
                output.setText("⚠️ 数字で入力してください");
            }
        });
        Button toSpoons = Ui.rowButton(row, "さじにする", ACCENT, false);
        toSpoons.setOnClickListener(v -> {
            try {
                output.setText(CookingLogic.mlToSpoons(parse(ml)));
            } catch (Exception e) {
                output.setText("⚠️ 数字で入力してください");
            }
        });
    }

    private void ingredientCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "⚖️ 材料の重さ（大さじから）");
        EditText tablespoons = Ui.numberInput(card, "大さじ（杯）");
        tablespoons.setText("1");
        TextView output = Ui.output(card, "材料を選んでください");
        for (int i = 0; i < INGREDIENTS.length; i += 4) {
            LinearLayout row = Ui.row(card);
            for (int j = i; j < Math.min(i + 4, INGREDIENTS.length); j++) {
                String ingredient = INGREDIENTS[j];
                Button button = Ui.rowButton(row, ingredient, ACCENT, false);
                button.setOnClickListener(v -> {
                    try {
                        output.setText(CookingLogic.ingredientGrams(
                                ingredient, parse(tablespoons)));
                    } catch (Exception e) {
                        output.setText("⚠️ 数字で入力してください");
                    }
                });
            }
        }
        Ui.muted(card, "重さは目安です。すり切り方で変わります。");
    }

    private void scaleCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "👥 人数に合わせる");
        EditText base = Ui.numberInput(card, "レシピの人数");
        base.setText("2");
        EditText target = Ui.numberInput(card, "作りたい人数");
        target.setText("4");
        TextView output = Ui.output(card, "結果がここに出ます");
        Button calc = Ui.button(card, "倍率を出す", ACCENT, true);
        calc.setOnClickListener(v -> {
            try {
                output.setText(CookingLogic.scaleRecipe(parse(base), parse(target)));
            } catch (Exception e) {
                output.setText("⚠️ 人数を数字で入力してください");
            }
        });
    }

    private void ovenCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "🔥 オーブン温度");
        EditText celsius = Ui.numberInput(card, "摂氏（℃）");
        celsius.setText("180");
        TextView output = Ui.output(card, "結果がここに出ます");
        Button calc = Ui.button(card, "華氏にする", ACCENT, false);
        calc.setOnClickListener(v -> {
            try {
                output.setText(CookingLogic.ovenTemp(parse(celsius)));
            } catch (Exception e) {
                output.setText("⚠️ 数字で入力してください");
            }
        });
    }
}
