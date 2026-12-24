package jp.mabu.body.sensors;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import jp.mabu.common.Ui;

// 📌 コンパス表示
class CompassView extends View {
    private float azimuth = 0f;
    private final int accent;

    CompassView(Context context, int accent) {
        super(context);
        this.accent = accent;
    }

    void setAzimuth(float azimuth) {
        this.azimuth = azimuth;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int size = Ui.dp(getContext(), 240);
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float radius = Math.min(cx, cy) - Ui.dp(getContext(), 12);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Ui.dp(getContext(), 3));
        paint.setColor(Ui.SURFACE_2);
        canvas.drawCircle(cx, cy, radius, paint);

        // 💡 方位の目盛りと文字（端末の向きに合わせて回す）
        String[] labels = {"北", "東", "南", "西"};
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setFakeBoldText(true);
        for (int i = 0; i < 36; i++) {
            double angle = Math.toRadians(i * 10 - azimuth);
            float inner = radius - Ui.dp(getContext(), i % 9 == 0 ? 18 : 10);
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(i == 0 ? Ui.DANGER : Ui.MUTED);
            canvas.drawLine(
                    cx + (float) Math.sin(angle) * inner,
                    cy - (float) Math.cos(angle) * inner,
                    cx + (float) Math.sin(angle) * radius,
                    cy - (float) Math.cos(angle) * radius, paint);
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setTextSize(Ui.dp(getContext(), 20));
        for (int i = 0; i < 4; i++) {
            double angle = Math.toRadians(i * 90 - azimuth);
            float distance = radius - Ui.dp(getContext(), 42);
            paint.setColor(i == 0 ? Ui.DANGER : Ui.TEXT);
            canvas.drawText(labels[i],
                    cx + (float) Math.sin(angle) * distance,
                    cy - (float) Math.cos(angle) * distance
                            + Ui.dp(getContext(), 7), paint);
        }
        // 💡 正面を示す針
        paint.setColor(accent);
        float needle = radius - Ui.dp(getContext(), 64);
        canvas.drawLine(cx, cy, cx, cy - needle, paint);
        canvas.drawCircle(cx, cy, Ui.dp(getContext(), 8), paint);
        canvas.drawCircle(cx, cy - needle, Ui.dp(getContext(), 6), paint);
    }
}

// 📌 水準器表示
class LevelView extends View {
    private float pitch = 0f;
    private float roll = 0f;
    private final int accent;

    LevelView(Context context, int accent) {
        super(context);
        this.accent = accent;
    }

    void setTilt(float pitch, float roll) {
        this.pitch = pitch;
        this.roll = roll;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int size = Ui.dp(getContext(), 220);
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float radius = Math.min(cx, cy) - Ui.dp(getContext(), 12);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Ui.dp(getContext(), 3));
        paint.setColor(Ui.SURFACE_2);
        canvas.drawCircle(cx, cy, radius, paint);
        canvas.drawCircle(cx, cy, radius * 0.45f, paint);
        canvas.drawLine(cx - radius, cy, cx + radius, cy, paint);
        canvas.drawLine(cx, cy - radius, cx, cy + radius, paint);

        // 💡 気泡（傾きに比例して動く・±30度で端まで）
        float maxOffset = radius - Ui.dp(getContext(), 26);
        float x = cx + clamp(roll / 30f) * maxOffset;
        float y = cy + clamp(pitch / 30f) * maxOffset;
        boolean level = Math.abs(pitch) < 1.0f && Math.abs(roll) < 1.0f;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(level ? accent : Ui.MUTED);
        canvas.drawCircle(x, y, Ui.dp(getContext(), 22), paint);
        paint.setColor(Ui.BG);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setFakeBoldText(true);
        paint.setTextSize(Ui.dp(getContext(), 13));
        canvas.drawText(level ? "水平" : "○", x, y + Ui.dp(getContext(), 5), paint);
    }

    private float clamp(float value) {
        return Math.max(-1f, Math.min(1f, value));
    }
}
