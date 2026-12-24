package jp.mabu.play.sudoku;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Random;

import jp.mabu.common.Ui;

// 📌 まぶ数独
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(99, 102, 241);
    private final Button[][] cells = new Button[9][9];
    private int[][] board;
    private boolean[][] given;
    private int selectedRow = -1;
    private int selectedCol = -1;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ数独", "空欄を選んで数字を入れてください。行・列・3×3に1〜9を1回ずつです。", ACCENT);
        LinearLayout card = Ui.card(root);
        status = Ui.output(card, "");
        for (int r = 0; r < 9; r++) {
            LinearLayout row = Ui.row(card);
            for (int c = 0; c < 9; c++) {
                Button cell = Ui.rowButton(row, "", ACCENT, false);
                cell.setTextSize(16);
                cell.setMinHeight(Ui.dp(this, 40));
                final int fr = r;
                final int fc = c;
                cell.setOnClickListener(v -> select(fr, fc));
                cells[r][c] = cell;
            }
        }
        LinearLayout pad = Ui.row(card);
        for (int n = 1; n <= 9; n++) {
            Button number = Ui.rowButton(pad, String.valueOf(n), ACCENT, true);
            final int value = n;
            number.setOnClickListener(v -> put(value));
        }
        LinearLayout actions = Ui.row(card);
        Button erase = Ui.rowButton(actions, "消す", ACCENT, false);
        erase.setOnClickListener(v -> put(0));
        Button check = Ui.rowButton(actions, "答え合わせ", ACCENT, false);
        check.setOnClickListener(v -> check());
        LinearLayout levels = Ui.row(card);
        Button easy = Ui.rowButton(levels, "やさしい", ACCENT, false);
        easy.setOnClickListener(v -> newGame(36));
        Button normal = Ui.rowButton(levels, "ふつう", ACCENT, false);
        normal.setOnClickListener(v -> newGame(46));
        Button hard = Ui.rowButton(levels, "むずかしい", ACCENT, false);
        hard.setOnClickListener(v -> newGame(54));
        newGame(46);
    }

    private void newGame(int blanks) {
        Random random = new Random();
        board = SudokuLogic.puzzle(SudokuLogic.solution(random), blanks, random);
        given = new boolean[9][9];
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                given[r][c] = board[r][c] != 0;
            }
        }
        selectedRow = -1;
        selectedCol = -1;
        status.setText("空欄は" + blanks + "マスです。");
        refresh();
    }

    private void select(int row, int col) {
        selectedRow = row;
        selectedCol = col;
        refresh();
    }

    private void put(int value) {
        if (selectedRow < 0 || given[selectedRow][selectedCol]) {
            Ui.toast(this, "空欄を選んでください");
            return;
        }
        board[selectedRow][selectedCol] = value;
        refresh();
        if (SudokuLogic.isComplete(board)) {
            status.setText("完成です。おめでとうございます。");
        }
    }

    private void check() {
        int wrong = 0;
        int empty = 0;
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (board[r][c] == 0) {
                    empty++;
                } else if (SudokuLogic.conflicts(board, r, c, board[r][c])) {
                    wrong++;
                }
            }
        }
        status.setText(empty == 0 && wrong == 0
                ? "完成です。おめでとうございます。"
                : "空欄" + empty + "マス、ぶつかっている数字" + wrong + "マスです。");
    }

    private void refresh() {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                Button cell = cells[r][c];
                cell.setText(board[r][c] == 0 ? "" : String.valueOf(board[r][c]));
                cell.setGravity(Gravity.CENTER);
                boolean selected = r == selectedRow && c == selectedCol;
                int background = selected ? ACCENT
                        : (r / 3 + c / 3) % 2 == 0 ? Ui.SURFACE_2 : Ui.SURFACE;
                cell.setBackground(Ui.rounded(background, 6, this));
                cell.setTextColor(selected ? Color.rgb(10, 14, 22)
                        : given[r][c] ? Ui.TEXT : ACCENT);
            }
        }
    }
}
