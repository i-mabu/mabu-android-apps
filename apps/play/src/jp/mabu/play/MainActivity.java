package jp.mabu.play;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

import jp.mabu.common.Ui;

// 📌 まぶ学びと遊び（まとめ版の入口）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(244, 114, 182);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ学びと遊び",
                "10本のアプリを1つにまとめました。使いたいものを選んでください。",
                ACCENT);
        LinearLayout card = Ui.card(root);
        Button flashcardButton = Ui.button(card, "まぶ単語帳", ACCENT, false);
        flashcardButton.setTextSize(18);
        flashcardButton.setMinHeight(Ui.dp(this, 60));
        flashcardButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.play.flashcard.MainActivity.class)));
        Button kanjiButton = Ui.button(card, "まぶ漢字クイズ", ACCENT, false);
        kanjiButton.setTextSize(18);
        kanjiButton.setMinHeight(Ui.dp(this, 60));
        kanjiButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.play.kanji.MainActivity.class)));
        Button lotteryButton = Ui.button(card, "まぶ抽選", ACCENT, false);
        lotteryButton.setTextSize(18);
        lotteryButton.setMinHeight(Ui.dp(this, 60));
        lotteryButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.play.lottery.MainActivity.class)));
        Button counterButton = Ui.button(card, "まぶカウンター", ACCENT, false);
        counterButton.setTextSize(18);
        counterButton.setMinHeight(Ui.dp(this, 60));
        counterButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.play.counter.MainActivity.class)));
        Button reversiButton = Ui.button(card, "まぶリバーシ", ACCENT, false);
        reversiButton.setTextSize(18);
        reversiButton.setMinHeight(Ui.dp(this, 60));
        reversiButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.play.reversi.MainActivity.class)));
        Button moonButton = Ui.button(card, "まぶ月齢", ACCENT, false);
        moonButton.setTextSize(18);
        moonButton.setMinHeight(Ui.dp(this, 60));
        moonButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.play.moon.MainActivity.class)));
        Button sudokuButton = Ui.button(card, "まぶ数独", ACCENT, false);
        sudokuButton.setTextSize(18);
        sudokuButton.setMinHeight(Ui.dp(this, 60));
        sudokuButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.play.sudoku.MainActivity.class)));
        Button minesweeperButton = Ui.button(card, "まぶマインスイーパー", ACCENT, false);
        minesweeperButton.setTextSize(18);
        minesweeperButton.setMinHeight(Ui.dp(this, 60));
        minesweeperButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.play.minesweeper.MainActivity.class)));
        Button shiritoriButton = Ui.button(card, "まぶしりとり", ACCENT, false);
        shiritoriButton.setTextSize(18);
        shiritoriButton.setMinHeight(Ui.dp(this, 60));
        shiritoriButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.play.shiritori.MainActivity.class)));
        Button constellationButton = Ui.button(card, "まぶ星座", ACCENT, false);
        constellationButton.setTextSize(18);
        constellationButton.setMinHeight(Ui.dp(this, 60));
        constellationButton.setOnClickListener(v -> startActivity(
                new Intent(this, jp.mabu.play.constellation.MainActivity.class)));
    }
}
