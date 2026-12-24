package jp.mabu.tools.barcode;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import jp.mabu.common.Ui;

// 📌 まぶバーコード（Code 39生成）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(20, 184, 166);
    private EditText input;
    private TextView output;
    private BarcodeView barcodeView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶバーコード",
                "英数字と - . 空白 $ / + % をCode 39バーコードにします。", ACCENT);
        LinearLayout card = Ui.card(root);
        input = Ui.input(card, "例: MABU-2026", false);
        Button make = Ui.button(card, "バーコードを作る", ACCENT, true);
        make.setOnClickListener(v -> make());
        barcodeView = new BarcodeView(this);
        barcodeView.setMinimumHeight(Ui.dp(this, 150));
        card.addView(barcodeView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 150)));
        output = Ui.output(card, "文字を入れてください。チェック文字も自動で付きます。");
    }

    private void make() {
        String text = input.getText().toString().trim().toUpperCase();
        if (!BarcodeLogic.isValid(text)) {
            output.setText("使える文字は英数字と - . 空白 $ / + % です。");
            barcodeView.setPattern("");
            return;
        }
        barcodeView.setPattern(BarcodeLogic.encode(text));
        output.setText(text + "（チェック文字: " + BarcodeLogic.checkChar(text) + "）");
    }

    // 📌 バーコードを描くビュー
    static class BarcodeView extends View {
        private final Paint paint = new Paint();
        private String pattern = "";

        BarcodeView(Context context) {
            super(context);
            paint.setColor(Color.BLACK);
        }

        void setPattern(String value) {
            pattern = value;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(Color.WHITE);
            if (pattern.isEmpty()) {
                return;
            }
            int total = 0;
            for (char ch : pattern.toCharArray()) {
                total += ch - '0';
            }
            float unit = (float) getWidth() / (total + 20);
            float x = unit * 10;
            boolean bar = true;
            for (char ch : pattern.toCharArray()) {
                float width = unit * (ch - '0');
                if (bar) {
                    canvas.drawRect(x, getHeight() * 0.1f, x + width,
                            getHeight() * 0.9f, paint);
                }
                x += width;
                bar = !bar;
            }
        }
    }
}
