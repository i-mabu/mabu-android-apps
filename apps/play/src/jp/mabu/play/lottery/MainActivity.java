package jp.mabu.play.lottery;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.security.SecureRandom;
import java.util.List;

import jp.mabu.common.Ui;

// 📌 まぶ抽選（ルーレット・順番・チーム分け・サイコロ・おみくじ）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(251, 146, 60);
    private final SecureRandom random = new SecureRandom();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private SharedPreferences prefs;
    private EditText namesInput;
    private TextView result;
    private TextView diceResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("lottery", MODE_PRIVATE);
        buildUi();
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ抽選",
                "誰がやるか、順番、チーム分け。迷ったら抽選で決めましょう。", ACCENT);
        namesCard(root);
        diceCard(root);
        omikujiCard(root);
    }

    private void namesCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "🎡 候補から選ぶ");
        namesInput = Ui.input(card, "候補を1行に1つ（またはカンマ区切り）", true);
        namesInput.setText(prefs.getString("names", ""));
        EditText teamCount = Ui.numberInput(card, "チーム数（チーム分け用）");
        teamCount.setText("2");
        result = Ui.output(card, "結果がここに出ます");
        result.setTextSize(20);

        Button pick = Ui.button(card, "🎯 1人を選ぶ", ACCENT, true);
        pick.setOnClickListener(v -> pickOne());
        LinearLayout row = Ui.row(card);
        Button order = Ui.rowButton(row, "順番を決める", ACCENT, false);
        order.setOnClickListener(v -> {
            List<String> names = readNames();
            if (names != null) {
                showResult(LotteryLogic.formatOrder(
                        LotteryLogic.shuffled(names, random)));
            }
        });
        Button teams = Ui.rowButton(row, "チーム分け", ACCENT, false);
        teams.setOnClickListener(v -> {
            List<String> names = readNames();
            if (names == null) {
                return;
            }
            int count;
            try {
                count = Integer.parseInt(teamCount.getText().toString().trim());
            } catch (Exception e) {
                count = 2;
            }
            showResult(LotteryLogic.formatTeams(
                    LotteryLogic.teams(names, count, random)));
        });
        Button copy = Ui.button(card, "📋 結果をコピー", ACCENT, false);
        copy.setOnClickListener(v -> Ui.copy(this, "抽選結果",
                result.getText().toString()));
    }

    private List<String> readNames() {
        prefs.edit().putString("names", namesInput.getText().toString()).apply();
        List<String> names = LotteryLogic.parseNames(namesInput.getText().toString());
        if (names.isEmpty()) {
            Ui.toast(this, "候補を入力してください");
            return null;
        }
        return names;
    }

    // 💡 名前が高速で切り替わるルーレット演出
    private void pickOne() {
        List<String> names = readNames();
        if (names == null) {
            return;
        }
        String winner = names.get(random.nextInt(names.size()));
        long start = System.currentTimeMillis();
        Runnable spin = new Runnable() {
            @Override
            public void run() {
                long elapsed = System.currentTimeMillis() - start;
                if (elapsed < 1400) {
                    result.setText(names.get(random.nextInt(names.size())));
                    handler.postDelayed(this, 60 + elapsed / 12);
                } else {
                    showResult("🎉 " + winner);
                }
            }
        };
        handler.post(spin);
    }

    private void showResult(String text) {
        result.setText(text);
        Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (vibrator != null) {
            vibrator.vibrate(VibrationEffect.createOneShot(
                    120, VibrationEffect.DEFAULT_AMPLITUDE));
        }
    }

    private void diceCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "🎲 サイコロ・コイン・数字");
        diceResult = Ui.output(card, "結果がここに出ます");
        diceResult.setTextSize(28);
        LinearLayout row1 = Ui.row(card);
        for (int count = 1; count <= 3; count++) {
            final int diceCount = count;
            Button button = Ui.rowButton(row1, "サイコロ×" + count, ACCENT, count == 1);
            button.setOnClickListener(v -> rollDice(diceCount));
        }
        LinearLayout row2 = Ui.row(card);
        Button coin = Ui.rowButton(row2, "🪙 コイン", ACCENT, false);
        coin.setOnClickListener(v -> {
            diceResult.setText(random.nextBoolean() ? "表" : "裏");
            vibrateShort();
        });
        EditText min = Ui.numberInput(card, "最小値");
        min.setText("1");
        EditText max = Ui.numberInput(card, "最大値");
        max.setText("100");
        Button number = Ui.button(card, "🔢 ランダムな数字", ACCENT, false);
        number.setOnClickListener(v -> {
            try {
                long low = Long.parseLong(min.getText().toString().trim());
                long high = Long.parseLong(max.getText().toString().trim());
                if (high < low) {
                    long tmp = low;
                    low = high;
                    high = tmp;
                }
                long value = low + (long) (random.nextDouble() * (high - low + 1));
                diceResult.setText(String.valueOf(value));
                vibrateShort();
            } catch (Exception e) {
                Ui.toast(this, "最小値と最大値を数字で入力してください");
            }
        });
    }

    private void rollDice(int count) {
        String[] faces = {"⚀", "⚁", "⚂", "⚃", "⚄", "⚅"};
        StringBuilder out = new StringBuilder();
        int total = 0;
        for (int i = 0; i < count; i++) {
            int value = random.nextInt(6) + 1;
            total += value;
            out.append(faces[value - 1]).append(' ');
        }
        if (count > 1) {
            out.append(" 合計 ").append(total);
        }
        diceResult.setText(out.toString().trim());
        vibrateShort();
    }

    private void vibrateShort() {
        Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (vibrator != null) {
            vibrator.vibrate(VibrationEffect.createOneShot(
                    60, VibrationEffect.DEFAULT_AMPLITUDE));
        }
    }

    private void omikujiCard(LinearLayout root) {
        LinearLayout card = Ui.card(root);
        Ui.label(card, "⛩️ おみくじ");
        TextView omikuji = Ui.output(card, "今日の運勢は？");
        omikuji.setTextSize(20);
        Button draw = Ui.button(card, "おみくじを引く", ACCENT, true);
        String[] fortunes = {
            "大吉", "大吉", "吉", "吉", "吉", "中吉", "中吉",
            "小吉", "小吉", "末吉", "凶"
        };
        String[] items = {
            "温かい飲み物", "お気に入りの曲", "散歩", "新しいメモ",
            "深呼吸", "甘いもの", "推しの画像", "早めの就寝"
        };
        String[] colors = {
            "紺", "桜色", "若葉色", "山吹色", "藤色", "空色", "白色", "黒色"
        };
        draw.setOnClickListener(v -> {
            omikuji.setText(fortunes[random.nextInt(fortunes.length)]
                    + "\nラッキーアイテム: " + items[random.nextInt(items.length)]
                    + "\nラッキーカラー: " + colors[random.nextInt(colors.length)]);
            vibrateShort();
        });
    }
}
