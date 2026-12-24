package jp.mabu.play.reversi;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import jp.mabu.common.Ui;

// 📌 まぶリバーシ（CPU対戦・あなたは黒）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(22, 163, 74);
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int[][] board = ReversiLogic.newBoard();
    private boolean gameOver = false;
    private String message = "あなたの番です（黒）";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶリバーシ",
                "あなたは黒、CPUは白です。置ける場所に点が付きます。", ACCENT);
        LinearLayout card = Ui.card(root);
        int black = ReversiLogic.count(board, ReversiLogic.BLACK);
        int white = ReversiLogic.count(board, ReversiLogic.WHITE);
        TextView status = Ui.text(card,
                "⚫ " + black + "　⚪ " + white + "\n" + message,
                18, Ui.TEXT, true);
        status.setGravity(Gravity.CENTER);
        Ui.spacer(card, 8);
        for (int row = 0; row < 8; row++) {
            LinearLayout line = new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            card.addView(line);
            for (int col = 0; col < 8; col++) {
                Button cell = new Button(this);
                cell.setPadding(0, 0, 0, 0);
                cell.setTextSize(20);
                int value = board[row][col];
                if (value == ReversiLogic.BLACK) {
                    cell.setText("⚫");
                } else if (value == ReversiLogic.WHITE) {
                    cell.setText("⚪");
                } else if (!gameOver && ReversiLogic.canPlace(
                        board, row, col, ReversiLogic.BLACK)) {
                    cell.setText("・");
                    cell.setTextColor(Color.rgb(187, 247, 208));
                } else {
                    cell.setText("");
                }
                cell.setBackground(Ui.rounded(Color.rgb(21, 101, 52), 4, this));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        0, Ui.dp(this, 44), 1f);
                params.setMargins(2, 2, 2, 2);
                line.addView(cell, params);
                final int r = row;
                final int c = col;
                cell.setOnClickListener(v -> onCell(r, c));
            }
        }
        Button restart = Ui.button(card, "最初から", ACCENT, true);
        restart.setOnClickListener(v -> {
            board = ReversiLogic.newBoard();
            gameOver = false;
            message = "あなたの番です（黒）";
            buildUi();
        });
    }

    private void onCell(int row, int col) {
        if (gameOver
                || !ReversiLogic.canPlace(board, row, col, ReversiLogic.BLACK)) {
            return;
        }
        ReversiLogic.place(board, row, col, ReversiLogic.BLACK);
        message = "CPUが考えています…";
        buildUi();
        handler.postDelayed(this::cpuTurn, 500);
    }

    private void cpuTurn() {
        int[] move = ReversiLogic.bestMove(board, ReversiLogic.WHITE);
        if (move != null) {
            ReversiLogic.place(board, move[0], move[1], ReversiLogic.WHITE);
        }
        boolean playerCan = !ReversiLogic.legalMoves(
                board, ReversiLogic.BLACK).isEmpty();
        boolean cpuCan = !ReversiLogic.legalMoves(
                board, ReversiLogic.WHITE).isEmpty();
        if (!playerCan && !cpuCan) {
            finishGame();
            return;
        }
        if (!playerCan) {
            message = "置ける場所がないのでパス。CPUの番が続きます";
            buildUi();
            handler.postDelayed(this::cpuTurn, 700);
            return;
        }
        message = move == null
                ? "CPUはパスしました。あなたの番です（黒）"
                : "あなたの番です（黒）";
        buildUi();
    }

    private void finishGame() {
        gameOver = true;
        int black = ReversiLogic.count(board, ReversiLogic.BLACK);
        int white = ReversiLogic.count(board, ReversiLogic.WHITE);
        if (black > white) {
            message = "🎉 あなたの勝ち！ " + black + " 対 " + white;
        } else if (white > black) {
            message = "CPUの勝ち " + black + " 対 " + white;
        } else {
            message = "引き分け " + black + " 対 " + white;
        }
        buildUi();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
