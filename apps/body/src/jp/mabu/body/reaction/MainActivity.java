package jp.mabu.body.reaction;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import jp.mabu.common.Ui;

// 📌 まぶ反射神経（色が変わったらタップ）
public class MainActivity extends Activity {
    private enum State { IDLE, WAITING, READY, RESULT, TOO_EARLY }

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final SecureRandom random = new SecureRandom();
    private final List<Long> results = new ArrayList<>();
    private SharedPreferences prefs;
    private State state = State.IDLE;
    private long readyAt;
    private FrameLayout overlay;
    private TextView message;
    private Runnable pending;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("reaction", MODE_PRIVATE);
        overlay = new FrameLayout(this);
        message = new TextView(this);
        message.setGravity(Gravity.CENTER);
        message.setTextSize(24);
        message.setPadding(Ui.dp(this, 32), Ui.dp(this, 32),
                Ui.dp(this, 32), Ui.dp(this, 32));
        overlay.addView(message, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        overlay.setOnClickListener(v -> onTap());
        setContentView(overlay);
        showIdle();
    }

    private String stats() {
        long best = prefs.getLong("best", 0);
        StringBuilder out = new StringBuilder();
        if (best > 0) {
            out.append("\n自己ベスト: ").append(best).append(" ms");
        }
        if (!results.isEmpty()) {
            long sum = 0;
            for (long result : results) {
                sum += result;
            }
            out.append("\n今回の平均（").append(results.size()).append("回）: ")
                    .append(sum / results.size()).append(" ms");
        }
        return out.toString();
    }

    private void showIdle() {
        state = State.IDLE;
        overlay.setBackgroundColor(Color.rgb(15, 20, 32));
        message.setTextColor(Ui.TEXT);
        message.setText("まぶ反射神経\n\n画面が緑になったら、できるだけ早くタップ！\n\nタップしてスタート"
                + stats());
    }

    private void startWaiting() {
        state = State.WAITING;
        overlay.setBackgroundColor(Color.rgb(185, 28, 28));
        message.setTextColor(Color.WHITE);
        message.setText("待って…\n緑になったらタップ");
        pending = () -> {
            state = State.READY;
            readyAt = System.currentTimeMillis();
            overlay.setBackgroundColor(Color.rgb(22, 163, 74));
            message.setText("今だ！タップ！");
        };
        handler.postDelayed(pending, 1200 + random.nextInt(3000));
    }

    private void onTap() {
        switch (state) {
            case IDLE:
            case RESULT:
            case TOO_EARLY:
                startWaiting();
                break;
            case WAITING:
                handler.removeCallbacks(pending);
                state = State.TOO_EARLY;
                overlay.setBackgroundColor(Color.rgb(234, 88, 12));
                message.setTextColor(Color.WHITE);
                message.setText("早すぎ！\n緑になるまで待ってね\n\nタップでもう一度" + stats());
                break;
            case READY:
                long reaction = System.currentTimeMillis() - readyAt;
                results.add(reaction);
                long best = prefs.getLong("best", 0);
                boolean newBest = best == 0 || reaction < best;
                if (newBest) {
                    prefs.edit().putLong("best", reaction).apply();
                }
                Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
                if (vibrator != null) {
                    vibrator.vibrate(VibrationEffect.createOneShot(
                            40, VibrationEffect.DEFAULT_AMPLITUDE));
                }
                state = State.RESULT;
                overlay.setBackgroundColor(Color.rgb(15, 20, 32));
                message.setTextColor(Ui.TEXT);
                message.setText(String.format(Locale.JAPAN,
                        "%d ms%s\n%s\n\nタップでもう一度%s",
                        reaction,
                        newBest ? " 🎉 自己ベスト更新！" : "",
                        verdict(reaction), stats()));
                break;
        }
    }

    private String verdict(long millis) {
        if (millis < 200) {
            return "めちゃくちゃ速い！";
        }
        if (millis < 250) {
            return "かなり速い";
        }
        if (millis < 300) {
            return "平均くらい";
        }
        if (millis < 400) {
            return "のんびりめ";
        }
        return "寝てた？";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
