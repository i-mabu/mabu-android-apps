package jp.mabu.tools.text;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import jp.mabu.common.Ui;

// 📌 まぶ文章整形（かな変換・行整理・Discord装飾・置換）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(163, 230, 53);
    private EditText input;
    private TextView output;

    private interface Transform {
        String run(String input);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ文章整形",
                "貼り付けて、ボタンを押すだけ。Discord投稿の整形にも。", ACCENT);

        LinearLayout card = Ui.card(root);
        Ui.label(card, "入力");
        input = Ui.input(card, "整形したい文章", true);
        input.setMinHeight(Ui.dp(this, 160));
        LinearLayout pasteRow = Ui.row(card);
        Button paste = Ui.rowButton(pasteRow, "📋 貼り付け", ACCENT, false);
        paste.setOnClickListener(v -> input.setText(Ui.paste(this)));
        Button clear = Ui.rowButton(pasteRow, "クリア", ACCENT, false);
        clear.setOnClickListener(v -> {
            input.setText("");
            output.setText("結果がここに出ます");
        });

        Ui.label(card, "変換");
        LinearLayout row1 = Ui.row(card);
        addTransform(row1, "カタカナへ", TextLogic::toKatakana);
        addTransform(row1, "ひらがなへ", TextLogic::toHiragana);
        LinearLayout row2 = Ui.row(card);
        addTransform(row2, "半角へ", TextLogic::toHalfWidth);
        addTransform(row2, "全角へ", TextLogic::toFullWidth);
        LinearLayout row3 = Ui.row(card);
        addTransform(row3, "重複行を削除", TextLogic::dedupeLines);
        addTransform(row3, "空白を整理", TextLogic::trimLines);
        LinearLayout row4 = Ui.row(card);
        addTransform(row4, "行を並び替え", s -> TextLogic.sortLines(s, false));
        addTransform(row4, "逆順に並び替え", s -> TextLogic.sortLines(s, true));
        LinearLayout row5 = Ui.row(card);
        addTransform(row5, "番号リスト化", TextLogic::numberedList);
        addTransform(row5, "Discord引用", TextLogic::discordQuote);
        LinearLayout row6 = Ui.row(card);
        addTransform(row6, "コードブロック", TextLogic::discordCodeBlock);
        addTransform(row6, "スポイラー", TextLogic::discordSpoiler);

        Ui.label(card, "置換");
        EditText from = Ui.input(card, "置換前", false);
        EditText to = Ui.input(card, "置換後", false);
        Button replace = Ui.button(card, "置換する", ACCENT, false);
        replace.setOnClickListener(v -> {
            String target = from.getText().toString();
            if (target.isEmpty()) {
                Ui.toast(this, "置換前を入力してください");
                return;
            }
            output.setText(input.getText().toString()
                    .replace(target, to.getText().toString()));
        });

        Ui.label(card, "結果");
        output = Ui.output(card, "結果がここに出ます");
        LinearLayout resultRow = Ui.row(card);
        Button copy = Ui.rowButton(resultRow, "📋 コピー", ACCENT, true);
        copy.setOnClickListener(v -> Ui.copy(this, "整形結果",
                output.getText().toString()));
        Button swap = Ui.rowButton(resultRow, "結果を入力へ", ACCENT, false);
        swap.setOnClickListener(v -> input.setText(output.getText().toString()));
    }

    private void addTransform(LinearLayout row, String label, Transform transform) {
        Button button = Ui.rowButton(row, label, ACCENT, false);
        button.setOnClickListener(v -> {
            String value = input.getText().toString();
            if (value.isEmpty()) {
                Ui.toast(this, "文章を入力してください");
                return;
            }
            output.setText(transform.run(value));
        });
    }
}
