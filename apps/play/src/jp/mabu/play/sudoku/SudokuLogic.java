package jp.mabu.play.sudoku;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// 📌 数独の盤面生成と判定
public final class SudokuLogic {
    private SudokuLogic() {
    }

    // 💡 完成盤を作る（基本パターンの行・列・数字を入れ替える）
    public static int[][] solution(Random random) {
        int[] digits = shuffled(random);
        int[] rows = bandOrder(random);
        int[] cols = bandOrder(random);
        int[][] board = new int[9][9];
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                int base = (rows[r] * 3 + rows[r] / 3 + cols[c]) % 9;
                board[r][c] = digits[base];
            }
        }
        return board;
    }

    // 💡 完成盤から指定数だけ空欄にした問題を作る
    public static int[][] puzzle(int[][] solution, int blanks, Random random) {
        int[][] board = new int[9][9];
        List<Integer> cells = new ArrayList<>();
        for (int i = 0; i < 81; i++) {
            cells.add(i);
            board[i / 9][i % 9] = solution[i / 9][i % 9];
        }
        Collections.shuffle(cells, random);
        for (int i = 0; i < Math.min(blanks, 81); i++) {
            int cell = cells.get(i);
            board[cell / 9][cell % 9] = 0;
        }
        return board;
    }

    // 💡 同じ行・列・ブロックに同じ数字がないか
    public static boolean conflicts(int[][] board, int row, int col, int value) {
        for (int i = 0; i < 9; i++) {
            if (i != col && board[row][i] == value) {
                return true;
            }
            if (i != row && board[i][col] == value) {
                return true;
            }
        }
        int br = row / 3 * 3;
        int bc = col / 3 * 3;
        for (int r = br; r < br + 3; r++) {
            for (int c = bc; c < bc + 3; c++) {
                if ((r != row || c != col) && board[r][c] == value) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isComplete(int[][] board) {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (board[r][c] == 0 || conflicts(board, r, c, board[r][c])) {
                    return false;
                }
            }
        }
        return true;
    }

    private static int[] shuffled(Random random) {
        List<Integer> list = new ArrayList<>();
        for (int i = 1; i <= 9; i++) {
            list.add(i);
        }
        Collections.shuffle(list, random);
        int[] result = new int[9];
        for (int i = 0; i < 9; i++) {
            result[i] = list.get(i);
        }
        return result;
    }

    // 💡 ブロック単位とブロック内の両方を入れ替えた並び
    private static int[] bandOrder(Random random) {
        List<Integer> bands = new ArrayList<>();
        bands.add(0);
        bands.add(1);
        bands.add(2);
        Collections.shuffle(bands, random);
        int[] result = new int[9];
        int index = 0;
        for (int band : bands) {
            List<Integer> inside = new ArrayList<>();
            inside.add(0);
            inside.add(1);
            inside.add(2);
            Collections.shuffle(inside, random);
            for (int offset : inside) {
                result[index++] = band * 3 + offset;
            }
        }
        return result;
    }
}
