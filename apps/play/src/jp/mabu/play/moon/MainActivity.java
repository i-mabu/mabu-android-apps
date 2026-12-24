package jp.mabu.play.moon;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.time.LocalDate;

import jp.mabu.common.Ui;

// 📌 まぶ月齢（今日の月・満ち欠け・次の満月）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(148, 163, 184);
    private LocalDate shownDate = LocalDate.now();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ月齢",
                "月齢と満ち欠けを、計算だけで出します。", ACCENT);
        LinearLayout card = Ui.card(root);
        MoonView moonView = new MoonView(this, MoonLogic.moonAge(shownDate));
        LinearLayout.LayoutParams moonParams = new LinearLayout.LayoutParams(
                Ui.dp(this, 220), Ui.dp(this, 220));
        moonParams.gravity = Gravity.CENTER_HORIZONTAL;
        card.addView(moonView, moonParams);
        TextView output = Ui.text(card, MoonLogic.describe(shownDate),
                18, Ui.TEXT, true);
        output.setGravity(Gravity.CENTER);
        LinearLayout row = Ui.row(card);
        Button prev = Ui.rowButton(row, "← 前日", ACCENT, false);
        prev.setOnClickListener(v -> {
            shownDate = shownDate.minusDays(1);
            buildUi();
        });
        Button today = Ui.rowButton(row, "今日", ACCENT, true);
        today.setOnClickListener(v -> {
            shownDate = LocalDate.now();
            buildUi();
        });
        Button next = Ui.rowButton(row, "翌日 →", ACCENT, false);
        next.setOnClickListener(v -> {
            shownDate = shownDate.plusDays(1);
            buildUi();
        });
        LinearLayout jumpCard = Ui.card(root);
        Ui.label(jumpCard, "📅 日付を指定");
        EditText date = Ui.input(jumpCard, "yyyy-MM-dd", false);
        date.setText(shownDate.toString());
        Button jump = Ui.button(jumpCard, "その日の月を見る", ACCENT, false);
        jump.setOnClickListener(v -> {
            try {
                shownDate = LocalDate.parse(date.getText().toString().trim());
                buildUi();
            } catch (Exception e) {
                Ui.toast(this, "日付を yyyy-MM-dd 形式で入力してください");
            }
        });
        Ui.muted(root, "月齢は平均的な朔望月からの近似です。実際の満月・新月の日と1日ずれることがあります。");
    }

    // 📌 月の満ち欠けを描くビュー
    private static class MoonView extends View {
        private final double age;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        MoonView(Activity activity, double age) {
            super(activity);
            this.age = age;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float radius = Math.min(cx, cy) - 8;
            // 💡 暗い部分
            paint.setColor(Color.rgb(51, 65, 85));
            canvas.drawCircle(cx, cy, radius, paint);
            // 💡 明るい部分（月齢に応じて楕円で近似）
            double phase = age / MoonLogic.SYNODIC;
            paint.setColor(Color.rgb(254, 249, 195));
            float terminator = (float) (Math.cos(2 * Math.PI * phase) * radius);
            if (phase < 0.5) {
                // 💡 満ちていく月: 右側が明るい
                canvas.drawArc(cx - radius, cy - radius, cx + radius, cy + radius,
                        -90, 180, true, paint);
                paint.setColor(terminator > 0
                        ? Color.rgb(51, 65, 85) : Color.rgb(254, 249, 195));
                canvas.drawOval(cx - Math.abs(terminator), cy - radius,
                        cx + Math.abs(terminator), cy + radius, paint);
            } else {
                // 💡 欠けていく月: 左側が明るい
                canvas.drawArc(cx - radius, cy - radius, cx + radius, cy + radius,
                        90, 180, true, paint);
                paint.setColor(terminator < 0
                        ? Color.rgb(51, 65, 85) : Color.rgb(254, 249, 195));
                canvas.drawOval(cx - Math.abs(terminator), cy - radius,
                        cx + Math.abs(terminator), cy + radius, paint);
            }
        }
    }
}
