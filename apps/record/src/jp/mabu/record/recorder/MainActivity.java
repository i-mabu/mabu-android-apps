package jp.mabu.record.recorder;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import jp.mabu.common.Ui;

// 📌 まぶ録音（ボイスメモ・再生・共有）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(185, 28, 28);
    private final Handler handler = new Handler(Looper.getMainLooper());
    private MediaRecorder recorder;
    private MediaPlayer player;
    private File currentFile;
    private long startedAt;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
    }

    private File recordingsDir() {
        File dir = new File(getFilesDir(), "recordings");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    private List<File> recordings() {
        File[] files = recordingsDir().listFiles(
                (dir, name) -> name.endsWith(".m4a"));
        List<File> list = files == null
                ? new ArrayList<>() : new ArrayList<>(Arrays.asList(files));
        list.sort(Comparator.comparingLong(File::lastModified).reversed());
        return list;
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ録音",
                "ボイスメモを端末の中だけに保存します。", ACCENT);
        LinearLayout card = Ui.card(root);
        status = Ui.text(card, recorder != null ? "🔴 録音中…" : "録音できます",
                20, recorder != null ? Ui.DANGER : Ui.TEXT, true);
        Button toggle = Ui.button(card,
                recorder != null ? "⏹ 録音を止める" : "🔴 録音を始める",
                ACCENT, true);
        toggle.setMinHeight(Ui.dp(this, 64));
        toggle.setOnClickListener(v -> {
            if (recorder != null) {
                stopRecording();
            } else if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED) {
                startRecording();
            } else {
                requestPermissions(
                        new String[] {Manifest.permission.RECORD_AUDIO}, 1);
            }
        });
        Ui.muted(card, "録音にはマイクの許可が必要です。");
        listCard(root);
    }

    private void startRecording() {
        try {
            String name = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.JAPAN)
                    .format(new Date()) + ".m4a";
            currentFile = new File(recordingsDir(), name);
            recorder = new MediaRecorder(this);
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            recorder.setAudioEncodingBitRate(128000);
            recorder.setAudioSamplingRate(44100);
            recorder.setOutputFile(currentFile.getAbsolutePath());
            recorder.prepare();
            recorder.start();
            startedAt = System.currentTimeMillis();
            buildUi();
            tick();
        } catch (Exception e) {
            recorder = null;
            Ui.toast(this, "録音を始められませんでした");
        }
    }

    private void tick() {
        handler.postDelayed(() -> {
            if (recorder == null) {
                return;
            }
            long seconds = (System.currentTimeMillis() - startedAt) / 1000;
            if (status != null) {
                status.setText(String.format(Locale.JAPAN,
                        "🔴 録音中… %d:%02d", seconds / 60, seconds % 60));
            }
            tick();
        }, 500);
    }

    private void stopRecording() {
        try {
            recorder.stop();
        } catch (Exception ignored) {
            if (currentFile != null) {
                currentFile.delete();
            }
        }
        recorder.release();
        recorder = null;
        Ui.toast(this, "保存しました");
        buildUi();
    }

    private void listCard(LinearLayout root) {
        List<File> files = recordings();
        LinearLayout card = Ui.card(root);
        Ui.label(card, "🎙 録音一覧（" + files.size() + "件）");
        if (files.isEmpty()) {
            Ui.muted(card, "まだ録音がありません。");
            return;
        }
        for (File file : files) {
            LinearLayout item = Ui.card(root);
            String date = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.JAPAN)
                    .format(new Date(file.lastModified()));
            Ui.text(item, date, 16, Ui.TEXT, true);
            Ui.muted(item, String.format(Locale.JAPAN, "%.0f KB",
                    file.length() / 1024.0));
            LinearLayout row = Ui.row(item);
            Button play = Ui.rowButton(row, "▶ 再生", ACCENT, true);
            play.setOnClickListener(v -> play(file));
            Button share = Ui.rowButton(row, "共有", ACCENT, false);
            share.setOnClickListener(v -> share(file));
            Button delete = Ui.rowButton(row, "削除", ACCENT, false);
            delete.setTextColor(Ui.DANGER);
            delete.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle("録音を削除しますか？")
                    .setMessage(date)
                    .setPositiveButton("削除", (d, w) -> {
                        stopPlayer();
                        file.delete();
                        buildUi();
                    })
                    .setNegativeButton("やめる", null)
                    .show());
        }
    }

    private void play(File file) {
        try {
            stopPlayer();
            player = new MediaPlayer();
            player.setDataSource(file.getAbsolutePath());
            player.prepare();
            player.start();
            Ui.toast(this, "再生中です");
        } catch (Exception e) {
            Ui.toast(this, "再生できませんでした");
        }
    }

    private void stopPlayer() {
        if (player != null) {
            try {
                player.stop();
            } catch (Exception ignored) { }
            player.release();
            player = null;
        }
    }

    private void share(File file) {
        try {
            Uri uri = Uri.parse("content://" + getPackageName()
                    + ".files/" + file.getName());
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("audio/mp4");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "録音を共有"));
        } catch (Exception e) {
            Ui.toast(this, "共有できませんでした");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopPlayer();
        if (recorder != null) {
            try {
                recorder.stop();
            } catch (Exception ignored) { }
            recorder.release();
            recorder = null;
        }
    }
}
