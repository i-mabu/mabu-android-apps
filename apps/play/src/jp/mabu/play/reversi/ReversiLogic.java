package jp.mabu.play.reversi;

import java.util.ArrayList;
import java.util.List;

// 📌 リバーシのルール（Android非依存・テスト可能）
public final class ReversiLogic {
    public static final int EMPTY = 0;
    public static final int BLACK = 1;
    public static final int WHITE = 2;
    private static final int[][] DIRECTIONS = {
        {-1, -1}, {-1, 0}, {-1, 1}, {0, -1},
        {0, 1}, {1, -1}, {1, 0}, {1, 1}
    };

    private ReversiLogic() {
    }

    public static int[][] newBoard() {
        int[][] board = new int[8][8];
        board[3][3] = WHITE;
        board[3][4] = BLACK;
        board[4][3] = BLACK;
        board[4][4] = WHITE;
        return board;
    }

    public static int opponent(int player) {
        return player == BLACK ? WHITE : BLACK;
    }

    // 💡 置いたときに裏返る石の座標一覧（置けない場合は空）
    public static List<int[]> flips(int[][] board, int row, int col, int player) {
        List<int[]> result = new ArrayList<>();
        if (board[row][col] != EMPTY) {
            return result;
        }
        for (int[] direction : DIRECTIONS) {
            List<int[]> line = new ArrayList<>();
            int r = row + direction[0];
            int c = col + direction[1];
            while (r >= 0 && r < 8 && c >= 0 && c < 8
                    && board[r][c] == opponent(player)) {
                line.add(new int[] {r, c});
                r += direction[0];
                c += direction[1];
            }
            if (!line.isEmpty() && r >= 0 && r < 8 && c >= 0 && c < 8
                    && board[r][c] == player) {
                result.addAll(line);
            }
        }
        return result;
    }

    public static boolean canPlace(int[][] board, int row, int col, int player) {
        return !flips(board, row, col, player).isEmpty();
    }

    public static List<int[]> legalMoves(int[][] board, int player) {
        List<int[]> moves = new ArrayList<>();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                if (canPlace(board, r, c, player)) {
                    moves.add(new int[] {r, c});
                }
            }
        }
        return moves;
    }

    public static void place(int[][] board, int row, int col, int player) {
        for (int[] flip : flips(board, row, col, player)) {
            board[flip[0]][flip[1]] = player;
        }
        board[row][col] = player;
    }

    public static int count(int[][] board, int player) {
        int total = 0;
        for (int[] row : board) {
            for (int cell : row) {
                if (cell == player) {
                    total++;
                }
            }
        }
        return total;
    }

    // 💡 簡単なAI: 角を優先し、次に多く裏返せる手
    public static int[] bestMove(int[][] board, int player) {
        List<int[]> moves = legalMoves(board, player);
        if (moves.isEmpty()) {
            return null;
        }
        int[] best = null;
        int bestScore = Integer.MIN_VALUE;
        for (int[] move : moves) {
            int score = flips(board, move[0], move[1], player).size();
            boolean corner = (move[0] == 0 || move[0] == 7)
                    && (move[1] == 0 || move[1] == 7);
            boolean edge = move[0] == 0 || move[0] == 7
                    || move[1] == 0 || move[1] == 7;
            if (corner) {
                score += 100;
            } else if (edge) {
                score += 10;
            }
            if (score > bestScore) {
                bestScore = score;
                best = move;
            }
        }
        return best;
    }
}
