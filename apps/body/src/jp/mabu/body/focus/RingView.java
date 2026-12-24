package jp.mabu.body.focus;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

import jp.mabu.common.Ui;

// 📌 円形プログレス表示
public class RingView extends View {
    private float progress = 1f;
    private String centerText = "25:00";
    private String subText = "集中";
    private final int accent;

    public RingView(Context context, int accent) {
        super(context);
        this.accent = accent;
    }

    public void setState(float progress, String centerText, String subText) {
        this.progress = Math.max(0f, Math.min(1f, progress));
        this.centerText = centerText;
        this.subText = subText;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int size = Ui.dp(getContext(), 280);
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float stroke = Ui.dp(getContext(), 16);
        float pad = stroke;
        RectF rect = new RectF(pad, pad, getWidth() - pad, getHeight() - pad);
        Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(stroke);
        ring.setStrokeCap(Paint.Cap.ROUND);
        ring.setColor(Ui.SURFACE_2);
        canvas.drawArc(rect, 0, 360, false, ring);
        ring.setColor(accent);
        canvas.drawArc(rect, -90, 360 * progress, false, ring);

        Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        text.setColor(Ui.TEXT);
        text.setTextAlign(Paint.Align.CENTER);
        text.setFakeBoldText(true);
        text.setTextSize(Ui.dp(getContext(), 56));
        canvas.drawText(centerText, getWidth() / 2f,
                getHeight() / 2f + Ui.dp(getContext(), 10), text);
        text.setFakeBoldText(false);
        text.setColor(Ui.MUTED);
        text.setTextSize(Ui.dp(getContext(), 17));
        canvas.drawText(subText, getWidth() / 2f,
                getHeight() / 2f + Ui.dp(getContext(), 44), text);
        // 🌙 上部の月マーク
        Paint moon = new Paint(Paint.ANTI_ALIAS_FLAG);
        moon.setColor(Color.rgb(255, 214, 120));
        canvas.drawCircle(getWidth() / 2f, Ui.dp(getContext(), 34),
                Ui.dp(getContext(), 7), moon);
    }
}
