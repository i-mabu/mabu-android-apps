package jp.mabu.play.minesweeper;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Random;

import jp.mabu.common.Ui;

// 📌 まぶマインスイーパー（9×9・地雷10個）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(239, 68, 68);
    private static final int SIZE = 9;
    private static final int MINES = 10;
    private final Button[][] cells = new Button[SIZE][SIZE];
    private boolean[][] mines;
    private boolean[][] open;
    private boolean[][] flagged;
    private boolean started;
    private boolean finished;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶマインスイーパー",
                "タップで開く、長押しで旗です。数字は周りの地雷の数です。", ACCENT);
        LinearLayout card = Ui.card(root);
        status = Ui.output(card, "");
        for (int r = 0; r < SIZE; r++) {
            LinearLayout row = Ui.row(card);
            for (int c = 0; c < SIZE; c++) {
                Button cell = Ui.rowButton(row, "", ACCENT, false);
                cell.setTextSize(15);
                cell.setMinHeight(Ui.dp(this, 40));
                final int fr = r;
                final int fc = c;
                cell.setOnClickListener(v -> tap(fr, fc));
                cell.setOnLongClickListener(v -> {
                    flag(fr, fc);
                    return true;
                });
                cells[r][c] = cell;
            }
        }
        Button restart = Ui.button(card, "最初から", ACCENT, true);
        restart.setOnClickListener(v -> newGame());
        newGame();
    }

    private void newGame() {
        mines = new boolean[SIZE][SIZE];
        open = new boolean[SIZE][SIZE];
        flagged = new boolean[SIZE][SIZE];
        started = false;
        finished = false;
        status.setText("地雷は" + MINES + "個です。最初の一手は安全です。");
        refresh();
    }

    private void tap(int row, int col) {
        if (finished || open[row][col] || flagged[row][col]) {
            return;
        }
        if (!started) {
            mines = MinesweeperLogic.placeMines(SIZE, MINES, row, col, new Random());
            started = true;
        }
        if (mines[row][col]) {
            finished = true;
            status.setText("地雷を踏みました。最初からどうぞ。");
            refresh();
            return;
        }
        MinesweeperLogic.floodOpen(mines, open, row, col);
        int opened = 0;
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (open[r][c]) {
                    opened++;
                }
            }
        }
        if (opened == SIZE * SIZE - MINES) {
            finished = true;
            status.setText("クリアです。おめでとうございます。");
        } else {
            status.setText("開いたマス " + opened + " / " + (SIZE * SIZE - MINES));
        }
        refresh();
    }

    private void flag(int row, int col) {
        if (finished || open[row][col]) {
            return;
        }
        flagged[row][col] = !flagged[row][col];
        refresh();
    }

    private void refresh() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                Button cell = cells[r][c];
                cell.setGravity(Gravity.CENTER);
                if (finished && mines[r][c]) {
                    cell.setText("●");
                    cell.setTextColor(ACCENT);
                    cell.setBackground(Ui.rounded(Ui.SURFACE, 6, this));
                } else if (open[r][c]) {
                    int count = MinesweeperLogic.neighbors(mines, r, c);
                    cell.setText(count == 0 ? "" : String.valueOf(count));
                    cell.setTextColor(ACCENT);
                    cell.setBackground(Ui.rounded(Ui.SURFACE, 6, this));
                } else if (flagged[r][c]) {
                    cell.setText("⚑");
                    cell.setTextColor(Color.rgb(250, 204, 21));
                    cell.setBackground(Ui.rounded(Ui.SURFACE_2, 6, this));
                } else {
                    cell.setText("");
                    cell.setBackground(Ui.rounded(Ui.SURFACE_2, 6, this));
                }
            }
        }
    }
}
