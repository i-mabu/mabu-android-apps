package jp.mabu.body.focus;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import jp.mabu.common.Ui;

// 📌 まぶ集中タイマー（ポモドーロ・休憩・寝落ち）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(167, 139, 250);
    private final Handler handler = new Handler(Looper.getMainLooper());
    private SharedPreferences prefs;
    private RingView ring;
    private TextView status;
    private TextView stats;
    private Button startButton;

    private String mode = "集中";
    private long totalMillis = 25 * 60_000L;
    private long remainingMillis = totalMillis;
    private long endAtMillis = 0;
    private boolean running = false;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            if (!running) {
                return;
            }
            remainingMillis = endAtMillis - System.currentTimeMillis();
            if (remainingMillis <= 0) {
                finishTimer();
                return;
            }
            render();
            handler.postDelayed(this, 200);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("focus", MODE_PRIVATE);
        restore();
        buildUi();
        if (running) {
            handler.post(ticker);
        }
    }

    // 💾 状態の復元（アプリを閉じても終了時刻で正確に再開）
    private void restore() {
        mode = prefs.getString("mode", "集中");
        totalMillis = prefs.getLong("total", 25 * 60_000L);
        endAtMillis = prefs.getLong("endAt", 0);
        running = prefs.getBoolean("running", false);
        if (running && endAtMillis > System.currentTimeMillis()) {
            remainingMillis = endAtMillis - System.currentTimeMillis();
        } else if (running) {
            // 💡 離れている間に終わっていた
            running = false;
            remainingMillis = 0;
            prefs.edit().putBoolean("running", false).apply();
        } else {
            remainingMillis = prefs.getLong("remaining", totalMillis);
        }
    }

    private void persist() {
        prefs.edit()
                .putString("mode", mode)
                .putLong("total", totalMillis)
                .putLong("remaining", remainingMillis)
                .putLong("endAt", endAtMillis)
                .putBoolean("running", running)
                .apply();
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ集中タイマー",
                "集中・休憩・寝落ちに。終わったら音と振動でお知らせします。", ACCENT);

        LinearLayout card = Ui.card(root);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        ring = new RingView(this, ACCENT);
        LinearLayout.LayoutParams ringParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ringParams.gravity = Gravity.CENTER_HORIZONTAL;
        card.addView(ring, ringParams);
        status = Ui.muted(card, "");
        status.setGravity(Gravity.CENTER);
        startButton = Ui.button(card, "▶ スタート", ACCENT, true);
        startButton.setOnClickListener(v -> toggle());
        Button reset = Ui.button(card, "リセット", ACCENT, false);
        reset.setOnClickListener(v -> resetTimer());
        CheckBox keepOn = new CheckBox(this);
        keepOn.setText("画面を消さない");
        keepOn.setTextColor(Ui.TEXT);
        keepOn.setTextSize(15);
        keepOn.setOnCheckedChangeListener((button, checked) -> {
            if (checked) {
                getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
        });
        card.addView(keepOn);

        LinearLayout presetCard = Ui.card(root);
        Ui.label(presetCard, "プリセット");
        LinearLayout row1 = Ui.row(presetCard);
        addPreset(row1, "休憩 5分", "休憩", 5);
        addPreset(row1, "集中 15分", "集中", 15);
        addPreset(row1, "集中 25分", "集中", 25);
        LinearLayout row2 = Ui.row(presetCard);
        addPreset(row2, "集中 45分", "集中", 45);
        addPreset(row2, "集中 60分", "集中", 60);
        addPreset(row2, "寝落ち 30分", "寝落ち", 30);
        Ui.label(presetCard, "時間の調整");
        LinearLayout row3 = Ui.row(presetCard);
        addAdjust(row3, "−5分", -5);
        addAdjust(row3, "−1分", -1);
        addAdjust(row3, "＋1分", 1);
        addAdjust(row3, "＋5分", 5);

        LinearLayout statsCard = Ui.card(root);
        Ui.label(statsCard, "📊 記録");
        stats = Ui.text(statsCard, "", 15, Ui.MUTED, false);
        render();
    }

    private void addPreset(LinearLayout row, String label, String presetMode, int minutes) {
        Button button = Ui.rowButton(row, label, ACCENT, false);
        button.setOnClickListener(v -> {
            stopTicker();
            mode = presetMode;
            totalMillis = minutes * 60_000L;
            remainingMillis = totalMillis;
            running = false;
            persist();
            render();
        });
    }

    private void addAdjust(LinearLayout row, String label, int deltaMinutes) {
        Button button = Ui.rowButton(row, label, ACCENT, false);
        button.setOnClickListener(v -> {
            if (running) {
                Ui.toast(this, "動いている間は調整できません");
                return;
            }
            long next = totalMillis + deltaMinutes * 60_000L;
            next = Math.max(60_000L, Math.min(12 * 60 * 60_000L, next));
            totalMillis = next;
            remainingMillis = next;
            persist();
            render();
        });
    }

    private void toggle() {
        if (running) {
            running = false;
            remainingMillis = Math.max(0, endAtMillis - System.currentTimeMillis());
            stopTicker();
        } else {
            if (remainingMillis <= 0) {
                remainingMillis = totalMillis;
            }
            requestNotificationPermission();
            running = true;
            endAtMillis = System.currentTimeMillis() + remainingMillis;
            handler.post(ticker);
        }
        persist();
        render();
    }

    private void resetTimer() {
        stopTicker();
        running = false;
        remainingMillis = totalMillis;
        persist();
        render();
    }

    private void stopTicker() {
        handler.removeCallbacks(ticker);
    }

    // 🔔 終了時の音・振動・通知・記録
    private void finishTimer() {
        running = false;
        remainingMillis = 0;
        stopTicker();
        recordCompletion();
        persist();
        render();
        Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (vibrator != null) {
            vibrator.vibrate(VibrationEffect.createWaveform(
                    new long[] {0, 300, 150, 300, 150, 500}, -1));
        }
        try {
            ToneGenerator tone = new ToneGenerator(AudioManager.STREAM_ALARM, 80);
            tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 900);
            handler.postDelayed(tone::release, 1200);
        } catch (Exception ignored) {
            // 💡 音が出せなくても振動と通知で伝える
        }
        notifyFinished();
        Ui.toast(this, mode + "タイマーが終わりました 🎉");
    }

    private void recordCompletion() {
        String today = LocalDate.now().toString();
        int count = prefs.getInt("count", 0) + 1;
        long todayMinutes = today.equals(prefs.getString("statsDate", ""))
                ? prefs.getLong("todayMinutes", 0) : 0;
        todayMinutes += totalMillis / 60_000L;
        prefs.edit()
                .putInt("count", count)
                .putString("statsDate", today)
                .putLong("todayMinutes", todayMinutes)
                .apply();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[] {Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    private void notifyFinished() {
        NotificationManager manager =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager == null) {
            return;
        }
        manager.createNotificationChannel(new NotificationChannel(
                "timer", "タイマー終了", NotificationManager.IMPORTANCE_HIGH));
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pending = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        android.app.Notification notification =
                new android.app.Notification.Builder(this, "timer")
                        .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                        .setContentTitle(mode + "タイマーが終わりました")
                        .setContentText(totalMillis / 60_000L + "分おつかれさまでした 🎉")
                        .setContentIntent(pending)
                        .setAutoCancel(true)
                        .build();
        try {
            manager.notify(1, notification);
        } catch (SecurityException ignored) {
            // 💡 通知が許可されていない場合は画面と振動で伝える
        }
    }

    private void render() {
        long seconds = (remainingMillis + 999) / 1000;
        String time = String.format(Locale.JAPAN, "%02d:%02d",
                seconds / 60, seconds % 60);
        float progress = totalMillis == 0 ? 0 : (float) remainingMillis / totalMillis;
        ring.setState(progress, time, mode + (running ? "中" : ""));
        startButton.setText(running ? "⏸ 一時停止"
                : remainingMillis < totalMillis && remainingMillis > 0
                ? "▶ 再開" : "▶ スタート");
        if (running) {
            LocalTime end = LocalTime.now().plusSeconds(seconds);
            status.setText("終了予定 " + end.format(
                    DateTimeFormatter.ofPattern("HH:mm", Locale.JAPAN)));
        } else if (remainingMillis == 0) {
            status.setText("終わりました 🎉");
        } else {
            status.setText((totalMillis / 60_000L) + "分タイマー");
        }
        String today = LocalDate.now().toString();
        long todayMinutes = today.equals(prefs.getString("statsDate", ""))
                ? prefs.getLong("todayMinutes", 0) : 0;
        stats.setText("今日の合計: " + todayMinutes + " 分\n"
                + "完了した回数（通算）: " + prefs.getInt("count", 0) + " 回");
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (running) {
            remainingMillis = Math.max(0, endAtMillis - System.currentTimeMillis());
        }
        persist();
    }
}
