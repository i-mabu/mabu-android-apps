package jp.mabu.body.sound;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import jp.mabu.common.Ui;

// 📌 まぶサウンド（メトロノーム・基準音・環境ノイズ）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(96, 165, 250);
    private static final int SAMPLE_RATE = 44100;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private PowerManager.WakeLock wakeLock;

    // 💡 メトロノーム状態
    private int bpm = 80;
    private int beatsPerBar = 4;
    private volatile boolean metronomeOn = false;
    private Thread metronomeThread;
    private TextView bpmText;
    private TextView beatText;
    private Button metronomeButton;
    private final List<Long> tapTimes = new ArrayList<>();

    // 💡 ノイズ状態
    private volatile boolean noiseOn = false;
    private volatile String noiseType = "pink";
    private volatile float noiseVolume = 0.5f;
    private Thread noiseThread;
    private Button noiseButton;
    private TextView noiseStatus;
    private final Runnable noiseSleepStop = this::stopNoise;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        PowerManager power = (PowerManager) getSystemService(Context.POWER_SERVICE);
        if (power != null) {
            wakeLock = power.newWakeLock(
                    PowerManager.PARTIAL_WAKE_LOCK, "mabu-sound:playing");
            wakeLock.setReferenceCounted(false);
        }
        buildUi();
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶサウンド",
                "メトロノーム、基準音、寝落ち用の環境ノイズ。", ACCENT);
        metronomeCard(root);
        toneCard(root);
        noiseCard(root);
    }

    // 📌 メトロノーム
    private void metronomeCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "🎵 メトロノーム");
        bpmText = Ui.text(card, "", 34, Ui.TEXT, true);
        beatText = Ui.muted(card, "○ ○ ○ ○");
        beatText.setTextSize(24);
        SeekBar seek = new SeekBar(this);
        seek.setMin(40);
        seek.setMax(208);
        seek.setProgress(bpm);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                bpm = progress;
                renderBpm();
            }

            @Override public void onStartTrackingTouch(SeekBar bar) { }
            @Override public void onStopTrackingTouch(SeekBar bar) { }
        });
        card.addView(seek);
        LinearLayout row = Ui.row(card);
        Button minus = Ui.rowButton(row, "−1", ACCENT, false);
        minus.setOnClickListener(v -> setBpm(bpm - 1, seek));
        Button plus = Ui.rowButton(row, "＋1", ACCENT, false);
        plus.setOnClickListener(v -> setBpm(bpm + 1, seek));
        Button tap = Ui.rowButton(row, "👆 タップで測る", ACCENT, false);
        tap.setOnClickListener(v -> tapTempo(seek));
        LinearLayout beatsRow = Ui.row(card);
        for (int beats : new int[] {2, 3, 4, 6}) {
            Button button = Ui.rowButton(beatsRow, beats + "拍子", ACCENT, beats == 4);
            button.setOnClickListener(v -> {
                beatsPerBar = beats;
                Ui.toast(this, beats + "拍子にしました");
            });
        }
        metronomeButton = Ui.button(card, "▶ スタート", ACCENT, true);
        metronomeButton.setOnClickListener(v -> {
            if (metronomeOn) {
                stopMetronome();
            } else {
                startMetronome();
            }
        });
        renderBpm();
    }

    private void setBpm(int value, SeekBar seek) {
        bpm = Math.max(40, Math.min(208, value));
        seek.setProgress(bpm);
        renderBpm();
    }

    private void renderBpm() {
        bpmText.setText(bpm + " BPM");
    }

    private void tapTempo(SeekBar seek) {
        long now = System.currentTimeMillis();
        if (!tapTimes.isEmpty() && now - tapTimes.get(tapTimes.size() - 1) > 2000) {
            tapTimes.clear();
        }
        tapTimes.add(now);
        if (tapTimes.size() > 8) {
            tapTimes.remove(0);
        }
        if (tapTimes.size() >= 2) {
            long span = tapTimes.get(tapTimes.size() - 1) - tapTimes.get(0);
            int measured = (int) Math.round(60000.0 * (tapTimes.size() - 1) / span);
            setBpm(measured, seek);
        }
    }

    private void startMetronome() {
        metronomeOn = true;
        metronomeButton.setText("⏸ 止める");
        acquireWakeLock();
        metronomeThread = new Thread(() -> {
            int beat = 0;
            long next = System.nanoTime();
            while (metronomeOn) {
                final int currentBeat = beat % beatsPerBar;
                handler.post(() -> renderBeat(currentBeat));
                playClick(currentBeat == 0);
                beat++;
                next += (long) (60_000_000_000L / bpm);
                long sleepNanos = next - System.nanoTime();
                if (sleepNanos > 0) {
                    try {
                        Thread.sleep(sleepNanos / 1_000_000,
                                (int) (sleepNanos % 1_000_000));
                    } catch (InterruptedException e) {
                        return;
                    }
                } else {
                    next = System.nanoTime();
                }
            }
        });
        metronomeThread.start();
    }

    private void renderBeat(int currentBeat) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < beatsPerBar; i++) {
            out.append(i == currentBeat ? "●" : "○");
            if (i < beatsPerBar - 1) {
                out.append(' ');
            }
        }
        beatText.setText(out.toString());
    }

    private void stopMetronome() {
        metronomeOn = false;
        if (metronomeThread != null) {
            metronomeThread.interrupt();
        }
        metronomeButton.setText("▶ スタート");
        maybeReleaseWakeLock();
    }

    // 💡 クリック音を合成して鳴らす
    private void playClick(boolean accent) {
        playTone(accent ? 1568 : 1046, 0.045, 0.7);
    }

    // 📌 基準音
    private void toneCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "🎹 基準音（チューニング用）");
        String[] names = {"ド C4", "レ D4", "ミ E4", "ファ F4",
                "ソ G4", "ラ A4", "シ B4", "ド C5"};
        double[] freqs = {261.63, 293.66, 329.63, 349.23,
                392.00, 440.00, 493.88, 523.25};
        for (int rowIndex = 0; rowIndex < 2; rowIndex++) {
            LinearLayout row = Ui.row(card);
            for (int i = 0; i < 4; i++) {
                int index = rowIndex * 4 + i;
                Button button = Ui.rowButton(row, names[index], ACCENT,
                        index == 5);
                button.setOnClickListener(v -> new Thread(
                        () -> playTone(freqs[index], 1.6, 0.55)).start());
            }
        }
        Ui.muted(card, "ラ A4 = 440Hz が標準の基準音です。");
    }

    // 💡 正弦波を合成して再生する
    private void playTone(double frequency, double seconds, double volume) {
        int samples = (int) (SAMPLE_RATE * seconds);
        short[] buffer = new short[samples];
        for (int i = 0; i < samples; i++) {
            double envelope = Math.min(1.0, i / (SAMPLE_RATE * 0.01))
                    * Math.min(1.0, (samples - i) / (SAMPLE_RATE * 0.05));
            double value = Math.sin(2 * Math.PI * frequency * i / SAMPLE_RATE)
                    * volume * envelope;
            buffer[i] = (short) (value * Short.MAX_VALUE);
        }
        AudioTrack track = buildTrack(buffer.length);
        if (track == null) {
            return;
        }
        track.write(buffer, 0, buffer.length);
        track.play();
        try {
            Thread.sleep((long) (seconds * 1000) + 80);
        } catch (InterruptedException ignored) { }
        track.stop();
        track.release();
    }

    private AudioTrack buildTrack(int bufferSamples) {
        try {
            return new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setSampleRate(SAMPLE_RATE)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build())
                    .setBufferSizeInBytes(Math.max(bufferSamples * 2,
                            AudioTrack.getMinBufferSize(SAMPLE_RATE,
                                    AudioFormat.CHANNEL_OUT_MONO,
                                    AudioFormat.ENCODING_PCM_16BIT)))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build();
        } catch (Exception e) {
            return null;
        }
    }

    // 📌 環境ノイズ
    private void noiseCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "🌧️ 環境ノイズ（寝落ち・集中用）");
        noiseStatus = Ui.muted(card, "止まっています");
        LinearLayout typeRow = Ui.row(card);
        addNoiseType(typeRow, "ホワイト", "white");
        addNoiseType(typeRow, "ピンク", "pink");
        addNoiseType(typeRow, "ブラウン", "brown");
        addNoiseType(typeRow, "雨っぽい", "rain");
        Ui.muted(card, "音量");
        SeekBar volume = new SeekBar(this);
        volume.setMax(100);
        volume.setProgress(50);
        volume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                noiseVolume = progress / 100f;
            }

            @Override public void onStartTrackingTouch(SeekBar bar) { }
            @Override public void onStopTrackingTouch(SeekBar bar) { }
        });
        card.addView(volume);
        LinearLayout timerRow = Ui.row(card);
        for (int minutes : new int[] {10, 30, 60}) {
            Button button = Ui.rowButton(timerRow, minutes + "分で止める",
                    ACCENT, false);
            button.setOnClickListener(v -> {
                handler.removeCallbacks(noiseSleepStop);
                handler.postDelayed(noiseSleepStop, minutes * 60_000L);
                Ui.toast(this, minutes + "分後に止まります");
            });
        }
        noiseButton = Ui.button(card, "▶ ノイズを流す", ACCENT, true);
        noiseButton.setOnClickListener(v -> {
            if (noiseOn) {
                stopNoise();
            } else {
                startNoise();
            }
        });
    }

    private void addNoiseType(LinearLayout row, String label, String type) {
        Button button = Ui.rowButton(row, label, ACCENT, "pink".equals(type));
        button.setOnClickListener(v -> {
            noiseType = type;
            noiseStatus.setText(noiseOn
                    ? label + "ノイズを再生中" : label + "ノイズを選択中");
        });
    }

    private void startNoise() {
        noiseOn = true;
        noiseButton.setText("⏸ 止める");
        noiseStatus.setText("再生中（" + noiseType + "）");
        acquireWakeLock();
        noiseThread = new Thread(this::noiseLoop);
        noiseThread.start();
    }

    private void stopNoise() {
        noiseOn = false;
        handler.removeCallbacks(noiseSleepStop);
        if (noiseButton != null) {
            noiseButton.setText("▶ ノイズを流す");
            noiseStatus.setText("止まっています");
        }
        maybeReleaseWakeLock();
    }

    // 💡 ノイズを生成し続ける（ピンクはPaul Kellet法・ブラウンは積分）
    private void noiseLoop() {
        AudioTrack track = buildTrack(8192);
        if (track == null) {
            return;
        }
        track.play();
        Random random = new Random();
        short[] buffer = new short[4096];
        double b0 = 0;
        double b1 = 0;
        double b2 = 0;
        double brown = 0;
        long sampleIndex = 0;
        while (noiseOn) {
            for (int i = 0; i < buffer.length; i++) {
                double white = random.nextDouble() * 2 - 1;
                b0 = 0.99765 * b0 + white * 0.0990460;
                b1 = 0.96300 * b1 + white * 0.2965164;
                b2 = 0.57000 * b2 + white * 1.0526913;
                double pink = (b0 + b1 + b2 + white * 0.1848) * 0.25;
                brown = (brown + 0.02 * white) / 1.02;
                double value;
                switch (noiseType) {
                    case "white":
                        value = white * 0.5;
                        break;
                    case "brown":
                        value = brown * 3.5;
                        break;
                    case "rain": {
                        double swell = 0.75 + 0.25 * Math.sin(
                                2 * Math.PI * sampleIndex / (SAMPLE_RATE * 7.0));
                        value = (pink * 0.8 + brown * 1.6) * swell;
                        break;
                    }
                    default:
                        value = pink;
                        break;
                }
                sampleIndex++;
                double scaled = Math.max(-1, Math.min(1, value * noiseVolume));
                buffer[i] = (short) (scaled * Short.MAX_VALUE);
            }
            track.write(buffer, 0, buffer.length);
        }
        track.stop();
        track.release();
    }

    private void acquireWakeLock() {
        if (wakeLock != null && !wakeLock.isHeld()) {
            wakeLock.acquire(4 * 60 * 60 * 1000L);
        }
    }

    private void maybeReleaseWakeLock() {
        if (!metronomeOn && !noiseOn && wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
        }
    }

    @Override
    protected void onDestroy() {
        stopMetronome();
        stopNoise();
        super.onDestroy();
    }
}
