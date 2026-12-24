package jp.mabu.tools;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

import jp.mabu.common.Ui;

// 📌 まぶ道具箱（まとめ版の入口）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(56, 189, 248);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ道具箱",
                "9本のアプリを1つにまとめました。使いたいものを選んでください。",
                ACCENT);
        LinearLayout card = Ui.card(root);
        Button devtoolsButton = Ui.button(card, "まぶ開発ツール", ACCENT, false);
        devtoolsButton.setTextSize(18);
        devtoolsButton.setMinHeight(Ui.dp(this, 60));
        devtoolsButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.tools.devtools.MainActivity.class)));
        Button calcButton = Ui.button(card, "まぶ計算", ACCENT, false);
        calcButton.setTextSize(18);
        calcButton.setMinHeight(Ui.dp(this, 60));
        calcButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.tools.calc.MainActivity.class)));
        Button textButton = Ui.button(card, "まぶ文章整形", ACCENT, false);
        textButton.setTextSize(18);
        textButton.setMinHeight(Ui.dp(this, 60));
        textButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.tools.text.MainActivity.class)));
        Button paletteButton = Ui.button(card, "まぶ色見本", ACCENT, false);
        paletteButton.setTextSize(18);
        paletteButton.setMinHeight(Ui.dp(this, 60));
        paletteButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.tools.palette.MainActivity.class)));
        Button cookingButton = Ui.button(card, "まぶ料理換算", ACCENT, false);
        cookingButton.setTextSize(18);
        cookingButton.setMinHeight(Ui.dp(this, 60));
        cookingButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.tools.cooking.MainActivity.class)));
        Button probabilityButton = Ui.button(card, "まぶ確率", ACCENT, false);
        probabilityButton.setTextSize(18);
        probabilityButton.setMinHeight(Ui.dp(this, 60));
        probabilityButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.tools.probability.MainActivity.class)));
        Button loanButton = Ui.button(card, "まぶローン計算", ACCENT, false);
        loanButton.setTextSize(18);
        loanButton.setMinHeight(Ui.dp(this, 60));
        loanButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.tools.loan.MainActivity.class)));
        Button barcodeButton = Ui.button(card, "まぶバーコード", ACCENT, false);
        barcodeButton.setTextSize(18);
        barcodeButton.setMinHeight(Ui.dp(this, 60));
        barcodeButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.tools.barcode.MainActivity.class)));
        Button morseButton = Ui.button(card, "まぶモールス信号", ACCENT, false);
        morseButton.setTextSize(18);
        morseButton.setMinHeight(Ui.dp(this, 60));
        morseButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.tools.morse.MainActivity.class)));
    }
}
