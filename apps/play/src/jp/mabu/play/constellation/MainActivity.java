package jp.mabu.play.constellation;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.time.LocalDate;

import jp.mabu.common.Ui;

// 📌 まぶ星座（星座判定と今日の占い）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(129, 140, 248);
    private static final String[] FORTUNES = {
        "新しいことを始めるのに向いた日です。",
        "身近な人との会話からヒントが見つかりそうです。",
        "少し休むと、後半に調子が戻ってきます。",
        "片付けをすると気持ちもすっきりしそうです。",
        "思い切った一歩が良い流れを作ります。",
        "好きなものに触れる時間を作ってください。",
        "予定を詰め込みすぎないのが吉です。",
        "探し物は意外な場所にありそうです。",
        "温かい飲み物でひと息つきましょう。",
        "メモを取ると忘れ物を防げます。",
        "小さな成功を積み重ねる日です。",
        "外の空気を吸うと頭が冴えます。",
    };
    private static final String[] COLORS = {
        "水色", "桃色", "若草色", "山吹色", "藤色", "空色",
        "桜色", "萌黄色", "杏色", "浅葱色", "薄紫", "生成り色",
    };
    private EditText monthInput;
    private EditText dayInput;
    private TextView output;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ星座", "誕生日から星座と今日の占いを表示します。", ACCENT);
        LinearLayout card = Ui.card(root);
        SharedPreferences prefs = getSharedPreferences("constellation", MODE_PRIVATE);
        Ui.label(card, "誕生月");
        monthInput = Ui.numberInput(card, "例: 12");
        monthInput.setText(prefs.getString("month", ""));
        Ui.label(card, "誕生日（日）");
        dayInput = Ui.numberInput(card, "例: 24");
        dayInput.setText(prefs.getString("day", ""));
        Button show = Ui.button(card, "占う", ACCENT, true);
        show.setOnClickListener(v -> show());
        output = Ui.output(card, "誕生日を入れてください。");
        Ui.muted(card, "占いは日付と星座から決まる、ささやかな楽しみです。");
        if (!monthInput.getText().toString().isEmpty()) {
            show();
        }
    }

    private void show() {
        try {
            int month = Integer.parseInt(monthInput.getText().toString().trim());
            int day = Integer.parseInt(dayInput.getText().toString().trim());
            if (!ConstellationLogic.isValidDate(month, day)) {
                output.setText("日付を正しく入れてください。");
                return;
            }
            getSharedPreferences("constellation", MODE_PRIVATE).edit()
                    .putString("month", String.valueOf(month))
                    .putString("day", String.valueOf(day)).apply();
            String sign = ConstellationLogic.sign(month, day);
            LocalDate today = LocalDate.now();
            int seed = Math.abs((today.toString() + sign).hashCode());
            output.setText(sign + "\n\n今日の占い: " + FORTUNES[seed % FORTUNES.length]
                    + "\nラッキーカラー: " + COLORS[(seed / 12) % COLORS.length]
                    + "\nラッキーナンバー: " + (seed % 9 + 1));
        } catch (NumberFormatException e) {
            output.setText("月と日を数字で入れてください。");
        }
    }
}
