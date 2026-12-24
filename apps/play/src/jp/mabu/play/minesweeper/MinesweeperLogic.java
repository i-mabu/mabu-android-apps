package jp.mabu.play.minesweeper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// 📌 マインスイーパーの盤面と開示
public final class MinesweeperLogic {
    private MinesweeperLogic() {
    }

    // 💡 最初に開けたマスの周りには地雷を置かない
    public static boolean[][] placeMines(int size, int mines, int safeRow,
                                         int safeCol, Random random) {
        List<Integer> cells = new ArrayList<>();
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (Math.abs(r - safeRow) > 1 || Math.abs(c - safeCol) > 1) {
                    cells.add(r * size + c);
                }
            }
        }
        Collections.shuffle(cells, random);
        boolean[][] board = new boolean[size][size];
        for (int i = 0; i < Math.min(mines, cells.size()); i++) {
            int cell = cells.get(i);
            board[cell / size][cell % size] = true;
        }
        return board;
    }

    public static int neighbors(boolean[][] mines, int row, int col) {
        int count = 0;
        for (int r = row - 1; r <= row + 1; r++) {
            for (int c = col - 1; c <= col + 1; c++) {
                if (r >= 0 && c >= 0 && r < mines.length && c < mines.length
                        && mines[r][c]) {
                    count++;
                }
            }
        }
        return count;
    }

    // 💡 数字0のマスから周りをまとめて開く
    public static void floodOpen(boolean[][] mines, boolean[][] open,
                                 int row, int col) {
        if (row < 0 || col < 0 || row >= mines.length || col >= mines.length
                || open[row][col] || mines[row][col]) {
            return;
        }
        open[row][col] = true;
        if (neighbors(mines, row, col) == 0) {
            for (int r = row - 1; r <= row + 1; r++) {
                for (int c = col - 1; c <= col + 1; c++) {
                    floodOpen(mines, open, r, c);
                }
            }
        }
    }
}
