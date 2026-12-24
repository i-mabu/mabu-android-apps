package jp.mabu.tools.morse;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import jp.mabu.common.Ui;

// 📌 まぶモールス信号
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(245, 158, 11);
    private EditText input;
    private TextView output;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶモールス信号",
                "英数字とカタカナを符号に、符号を文字に変換します。", ACCENT);
        LinearLayout card = Ui.card(root);
        input = Ui.input(card, "例: SOS / ソス / ... --- ...", true);
        LinearLayout row = Ui.row(card);
        Button encode = Ui.rowButton(row, "符号にする", ACCENT, true);
        encode.setOnClickListener(v -> output.setText(
                MorseLogic.encode(input.getText().toString())));
        Button decode = Ui.rowButton(row, "文字に戻す", ACCENT, false);
        decode.setOnClickListener(v -> output.setText(
                MorseLogic.decode(input.getText().toString())));
        output = Ui.output(card, "ここに結果が出ます。");
        LinearLayout actions = Ui.row(card);
        Button vibrate = Ui.rowButton(actions, "振動で再生", ACCENT, false);
        vibrate.setOnClickListener(v -> vibrate());
        Button copy = Ui.rowButton(actions, "結果をコピー", ACCENT, false);
        copy.setOnClickListener(v -> Ui.copy(this, "モールス信号",
                output.getText().toString()));
        Ui.muted(card, "SOSは「... --- ...」です。単語の区切りは / で表します。");
    }

    // 💡 短点120ms・長点360msで振動する
    private void vibrate() {
        String morse = MorseLogic.encode(input.getText().toString());
        if (morse.isEmpty()) {
            morse = input.getText().toString();
        }
        java.util.List<Long> pattern = new java.util.ArrayList<>();
        pattern.add(0L);
        for (char ch : morse.toCharArray()) {
            if (ch == '.') {
                pattern.add(120L);
                pattern.add(120L);
            } else if (ch == '-') {
                pattern.add(360L);
                pattern.add(120L);
            } else if (ch == ' ') {
                pattern.add(240L);
            } else if (ch == '/') {
                pattern.add(480L);
            }
        }
        long[] timings = new long[pattern.size()];
        for (int i = 0; i < pattern.size(); i++) {
            timings[i] = pattern.get(i);
        }
        Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null) {
            vibrator.vibrate(VibrationEffect.createWaveform(timings, -1));
        }
    }
}
