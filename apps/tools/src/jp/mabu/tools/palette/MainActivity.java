package jp.mabu.tools.palette;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

import jp.mabu.common.Ui;

// 📌 まぶ色見本（配色生成・コントラスト確認・お気に入り）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(192, 132, 252);
    private SharedPreferences prefs;
    private EditText baseInput;
    private LinearLayout paletteHolder;
    private String currentPattern = "analogous";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("palette", MODE_PRIVATE);
        buildUi();
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ色見本",
                "基準色から配色を作り、文字の読みやすさも確認できます。", ACCENT);
        paletteCard(root);
        contrastCard(root);
        favoritesCard(root);
    }

    private void paletteCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "🎨 配色を作る");
        baseInput = Ui.input(card, "基準色（例: #7C6CF0）", false);
        baseInput.setText(prefs.getString("base", "#7C6CF0"));
        LinearLayout row1 = Ui.row(card);
        addPattern(row1, "類似色", "analogous");
        addPattern(row1, "補色", "complementary");
        LinearLayout row2 = Ui.row(card);
        addPattern(row2, "三色配色", "triadic");
        addPattern(row2, "同系色", "mono");
        Button random = Ui.button(card, "🎲 ランダムな基準色", ACCENT, false);
        random.setOnClickListener(v -> {
            SecureRandom secureRandom = new SecureRandom();
            String hex = String.format("#%02X%02X%02X",
                    secureRandom.nextInt(256), secureRandom.nextInt(256),
                    secureRandom.nextInt(256));
            baseInput.setText(hex);
            renderPalette();
        });
        paletteHolder = new LinearLayout(this);
        paletteHolder.setOrientation(LinearLayout.VERTICAL);
        card.addView(paletteHolder);
        Ui.muted(card, "色をタップするとHEXをコピーします。");
        renderPalette();
    }

    private void addPattern(LinearLayout row, String label, String pattern) {
        Button button = Ui.rowButton(row, label, ACCENT,
                pattern.equals(currentPattern));
        button.setOnClickListener(v -> {
            currentPattern = pattern;
            buildUi();
        });
    }

    private void renderPalette() {
        paletteHolder.removeAllViews();
        String base = baseInput.getText().toString().trim();
        String[] colors;
        try {
            colors = PaletteLogic.harmony(base, currentPattern);
            prefs.edit().putString("base", base).apply();
        } catch (Exception e) {
            Ui.muted(paletteHolder, "⚠️ #RRGGBB 形式で入力してください");
            return;
        }
        for (String hex : colors) {
            int[] rgb = PaletteLogic.parseHex(hex);
            Button swatch = new Button(this);
            swatch.setText(hex);
            swatch.setTextSize(16);
            swatch.setAllCaps(false);
            double luminance = PaletteLogic.contrastRatio(hex, "#FFFFFF");
            swatch.setTextColor(luminance > 3 ? Color.WHITE : Color.rgb(20, 24, 34));
            swatch.setBackground(Ui.rounded(
                    Color.rgb(rgb[0], rgb[1], rgb[2]), 14, this));
            swatch.setMinHeight(Ui.dp(this, 56));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = Ui.dp(this, 8);
            paletteHolder.addView(swatch, params);
            swatch.setOnClickListener(v -> Ui.copy(this, "色", hex));
            swatch.setOnLongClickListener(v -> {
                addFavorite(hex);
                return true;
            });
        }
        Ui.muted(paletteHolder, "長押しでお気に入りに保存します。");
    }

    private void contrastCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "👀 コントラスト確認（WCAG）");
        EditText foreground = Ui.input(card, "文字色（例: #1B2334）", false);
        foreground.setText("#F2F4F8");
        EditText background = Ui.input(card, "背景色（例: #0F1420）", false);
        background.setText("#0F1420");
        TextView preview = Ui.output(card, "この文字が読めますか？ Aa あいう 123");
        preview.setTextSize(18);
        TextView output = Ui.output(card, "結果がここに出ます");
        Button check = Ui.button(card, "確認する", ACCENT, true);
        check.setOnClickListener(v -> {
            try {
                double ratio = PaletteLogic.contrastRatio(
                        foreground.getText().toString(),
                        background.getText().toString());
                output.setText(PaletteLogic.contrastVerdict(ratio));
                int[] fg = PaletteLogic.parseHex(foreground.getText().toString());
                int[] bg = PaletteLogic.parseHex(background.getText().toString());
                preview.setTextColor(Color.rgb(fg[0], fg[1], fg[2]));
                preview.setBackground(Ui.rounded(
                        Color.rgb(bg[0], bg[1], bg[2]), 14, this));
            } catch (Exception e) {
                output.setText("⚠️ #RRGGBB 形式で入力してください");
            }
        });
    }

    private List<String> favorites() {
        List<String> list = new ArrayList<>();
        String saved = prefs.getString("favorites", "");
        for (String hex : saved.split(",")) {
            if (!hex.trim().isEmpty()) {
                list.add(hex.trim());
            }
        }
        return list;
    }

    private void addFavorite(String hex) {
        List<String> list = favorites();
        if (!list.contains(hex)) {
            list.add(0, hex);
            while (list.size() > 24) {
                list.remove(list.size() - 1);
            }
            prefs.edit().putString("favorites", String.join(",", list)).apply();
            Ui.toast(this, hex + " をお気に入りに保存しました");
            buildUi();
        } else {
            Ui.toast(this, "すでに保存されています");
        }
    }

    private void favoritesCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "⭐ お気に入り");
        List<String> list = favorites();
        if (list.isEmpty()) {
            Ui.muted(card, "配色の色を長押しすると、ここに保存されます。");
            return;
        }
        for (String hex : list) {
            int[] rgb = PaletteLogic.parseHex(hex);
            LinearLayout row = Ui.row(card);
            View chip = new View(this);
            chip.setBackground(Ui.rounded(Color.rgb(rgb[0], rgb[1], rgb[2]), 10, this));
            LinearLayout.LayoutParams chipParams = new LinearLayout.LayoutParams(
                    Ui.dp(this, 44), Ui.dp(this, 44));
            chipParams.rightMargin = Ui.dp(this, 12);
            chipParams.bottomMargin = Ui.dp(this, 8);
            row.addView(chip, chipParams);
            Button copy = Ui.rowButton(row, hex + " をコピー", ACCENT, false);
            copy.setOnClickListener(v -> Ui.copy(this, "色", hex));
            Button delete = Ui.rowButton(row, "削除", ACCENT, false);
            delete.setTextColor(Ui.DANGER);
            delete.setOnClickListener(v -> {
                List<String> updated = favorites();
                updated.remove(hex);
                prefs.edit().putString("favorites",
                        String.join(",", updated)).apply();
                buildUi();
            });
        }
    }
}
