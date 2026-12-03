import java.util.Scanner;

/*
 * ============================================================================
 * AI Practical 2: Connect-3 Game using Minimax (4x4 Grid)
 * ============================================================================
 * Problem Statement:
 *   Connect-3 is a two-player deterministic, zero-sum, turn-based game played
 *   on a 4x4 vertical grid. Player 1 (MAX, symbol 'X') and Player 2 (MIN,
 *   symbol 'O') take turns dropping their pieces into one of the 4 columns.
 *   A piece falls to the lowest available empty row in the chosen column.
 *   The first player to align 3 of their pieces horizontally, vertically, or
 *   diagonally wins. If all 16 cells are filled with no winner, it is a draw.
 *
 * Step-by-Step Algorithm (Depth-Limited Minimax):
 *   1. Represent the 4x4 board as `char[4][4]` initialized to '.'.
 *   2. `dropPiece(board, col, symbol)` places `symbol` in the lowest empty row
 *      (from row 3 up to row 0) of column `col`.
 *   3. `checkWinner(board, symbol)` checks all horizontal, vertical, and
 *      diagonal lines of length 3 on the 4x4 board.
 *   4. `minimax(board, depth, isMax)`:
 *        - If AI ('X') wins -> return +100 - depth (prefer faster wins).
 *        - If Human ('O') wins -> return -100 + depth (prefer slower losses).
 *        - If board is full or `depth == MAX_DEPTH` -> return heuristic score.
 *        - If `isMax`: maximize score across all valid column drops.
 *        - Else (MIN): minimize score across all valid column drops.
 *   5. Alternate turns between Human ('O') and AI ('X') until win or draw.
 *
 * Sample Input / Output:
 *   Human enters column (0 to 3): 1
 *   AI (MAX 'X') chooses best column using Minimax and updates the 4x4 grid.
 * ============================================================================
 */

public class P02_Connect3Minimax {

    static final int SIZE = 4;
    static final int MAX_DEPTH = 5;
    static final char AI = 'X';
    static final char HUMAN = 'O';
    static final char EMPTY = '.';

    // Prints the 4x4 Connect-3 board with column numbers.
    public static void printBoard(char[][] board) {
        System.out.println("\n  0 1 2 3");
        for (int r = 0; r < SIZE; r++) {
            System.out.print(r + " ");
            for (int c = 0; c < SIZE; c++) {
                System.out.print(board[r][c] + " ");
            }
            System.out.println();
        }
    }

    // Drops a piece into `col` at the lowest empty row. Returns row index, or -1 if full.
    public static int dropPiece(char[][] board, int col, char symbol) {
        if (col < 0 || col >= SIZE) return -1;
        for (int r = SIZE - 1; r >= 0; r--) {
            if (board[r][col] == EMPTY) {
                board[r][col] = symbol;
                return r;
            }
        }
        return -1;
    }

    // Checks if `symbol` has 3 in a row horizontally, vertically, or diagonally.
    public static boolean checkWinner(char[][] board, char symbol) {
        // Horizontal 3-in-a-row
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c <= SIZE - 3; c++) {
                if (board[r][c] == symbol && board[r][c + 1] == symbol && board[r][c + 2] == symbol) {
                    return true;
                }
            }
        }
        // Vertical 3-in-a-row
        for (int r = 0; r <= SIZE - 3; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (board[r][c] == symbol && board[r + 1][c] == symbol && board[r + 2][c] == symbol) {
                    return true;
                }
            }
        }
        // Down-right diagonal 3-in-a-row
        for (int r = 0; r <= SIZE - 3; r++) {
            for (int c = 0; c <= SIZE - 3; c++) {
                if (board[r][c] == symbol && board[r + 1][c + 1] == symbol && board[r + 2][c + 2] == symbol) {
                    return true;
                }
            }
        }
        // Down-left diagonal 3-in-a-row
        for (int r = 0; r <= SIZE - 3; r++) {
            for (int c = 2; c < SIZE; c++) {
                if (board[r][c] == symbol && board[r + 1][c - 1] == symbol && board[r + 2][c - 2] == symbol) {
                    return true;
                }
            }
        }
        return false;
    }

    // Returns true if all 16 cells are filled.
    public static boolean isBoardFull(char[][] board) {
        for (int c = 0; c < SIZE; c++) {
            if (board[0][c] == EMPTY) return false;
        }
        return true;
    }

    // Minimax algorithm with depth limit for 4x4 Connect-3.
    public static int minimax(char[][] board, int depth, boolean isMax) {
        if (checkWinner(board, AI)) return 100 - depth;
        if (checkWinner(board, HUMAN)) return -100 + depth;
        if (isBoardFull(board) || depth == MAX_DEPTH) return 0;

        if (isMax) {
            int best = -1000;
            for (int c = 0; c < SIZE; c++) {
                int r = dropPiece(board, c, AI);
                if (r != -1) {
                    int score = minimax(board, depth + 1, false);
                    board[r][c] = EMPTY; // Undo move
                    if (score > best) best = score;
                }
            }
            return best;
        } else {
            int best = 1000;
            for (int c = 0; c < SIZE; c++) {
                int r = dropPiece(board, c, HUMAN);
                if (r != -1) {
                    int score = minimax(board, depth + 1, true);
                    board[r][c] = EMPTY; // Undo move
                    if (score < best) best = score;
                }
            }
            return best;
        }
    }

    // Finds the best column for AI (MAX) using Minimax.
    public static int findBestColumn(char[][] board) {
        int bestCol = -1;
        int bestScore = -1000;

        for (int c = 0; c < SIZE; c++) {
            int r = dropPiece(board, c, AI);
            if (r != -1) {
                int score = minimax(board, 0, false);
                board[r][c] = EMPTY;
                if (score > bestScore) {
                    bestScore = score;
                    bestCol = c;
                }
            }
        }
        return bestCol;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        char[][] board = new char[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                board[r][c] = EMPTY;
            }
        }

        System.out.println("=== Connect-3 (4x4 Grid) : AI (X, MAX) vs Human (O, MIN) ===");
        printBoard(board);

        // AI plays first as Player 1 (MAX 'X'), followed by Human as Player 2 (MIN 'O').
        while (true) {
            // AI Turn
            int aiCol = findBestColumn(board);
            dropPiece(board, aiCol, AI);
            System.out.println("\nAI (X) drops in column " + aiCol + ":");
            printBoard(board);

            if (checkWinner(board, AI)) {
                System.out.println("AI (Player 1 - X) WINS!");
                break;
            }
            if (isBoardFull(board)) {
                System.out.println("Game Draw!");
                break;
            }

            // Human Turn
            int humanCol = -1;
            while (true) {
                System.out.println("Enter your column (0 to 3): ");
                if (!sc.hasNextInt()) {
                    sc.close();
                    return;
                }
                humanCol = sc.nextInt();
                if (dropPiece(board, humanCol, HUMAN) != -1) {
                    break;
                }
                System.out.println("Invalid or full column. Try again.");
            }
            printBoard(board);

            if (checkWinner(board, HUMAN)) {
                System.out.println("Human (Player 2 - O) WINS!");
                break;
            }
            if (isBoardFull(board)) {
                System.out.println("Game Draw!");
                break;
            }
        }

        sc.close();
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let b = 4 be the branching factor (4 columns) and d = MAX_DEPTH (5) be the
 * search depth (at most 16 total moves in Connect-3).
 *
 * 1. Best-case Time Complexity: O(b^d)
 *    Explanation: Even when a winning move exists early, plain Minimax
 *    explores all valid column drops up to depth d (or terminal win/draw).
 *
 * 2. Average-case Time Complexity: O(b^d)
 *    Explanation: Each move explores up to 4^d = 4^5 = 1024 game states.
 *
 * 3. Worst-case Time Complexity: O(b^m) (bounded by O(b^d) with depth limit)
 *    Explanation: Without a depth limit, full game tree search is O(4^16);
 *    with MAX_DEPTH = d, it is bounded by O(4^d).
 *
 * 4. Space Complexity: O(d) (plus O(16) = O(1) for the 4x4 board)
 *    Explanation: Recursion stack depth is at most `d` (or 16 for full game),
 *    and the 4x4 board is modified in-place.
 * ============================================================================
 */
