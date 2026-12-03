import java.util.Scanner;

/*
 * ============================================================================
 * AI Practical 13: Tic-Tac-Toe Game using Minimax Algorithm
 * ============================================================================
 * Problem Statement:
 *   Develop an intelligent Tic-Tac-Toe game in which a human player competes
 *   against an AI agent. The AI agent must use the Minimax algorithm to
 *   select the best possible move.
 *
 * Step-by-Step Algorithm (Minimax):
 *   1. Represent the 3x3 board as `char[3][3]` initialized with '.' (empty).
 *   2. Assign scores to terminal states in `evaluate(board)`:
 *        - AI ('X') wins   -> +10
 *        - Human ('O') wins -> -10
 *        - No winner yet   -> 0
 *   3. `minimax(board, depth, isMax)`:
 *        - Base cases: if AI wins return `10 - depth`; if Human wins return
 *          `-10 + depth`; if no moves left return `0`.
 *        - If `isMax` (AI's turn): try all empty cells, place 'X', recurse as
 *          MIN, undo move, and return the maximum score.
 *        - If `!isMax` (Human's turn): try all empty cells, place 'O', recurse
 *          as MAX, undo move, and return the minimum score.
 *   4. `findBestMove(board)` tries every empty cell for AI, runs `minimax`,
 *      and picks the cell with the highest score.
 *
 * Sample Input / Output:
 *   Human enters row and col (0-2): 1 1
 *   AI uses Minimax to counter optimally and never loses.
 * ============================================================================
 */

public class P13_TicTacToeMinimax {

    static final char AI = 'X';
    static final char HUMAN = 'O';
    static final char EMPTY = '.';

    // Prints the 3x3 Tic-Tac-Toe board.
    public static void printBoard(char[][] board) {
        System.out.println("\n  0 1 2");
        for (int r = 0; r < 3; r++) {
            System.out.print(r + " ");
            for (int c = 0; c < 3; c++) {
                System.out.print(board[r][c] + " ");
            }
            System.out.println();
        }
    }

    // Checks if any empty cells remain on the board.
    public static boolean isMovesLeft(char[][] board) {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[r][c] == EMPTY) return true;
            }
        }
        return false;
    }

    // Evaluates the board: +10 if AI wins, -10 if Human wins, 0 otherwise.
    public static int evaluate(char[][] board) {
        // Check rows for a win.
        for (int r = 0; r < 3; r++) {
            if (board[r][0] != EMPTY && board[r][0] == board[r][1] && board[r][1] == board[r][2]) {
                return (board[r][0] == AI) ? 10 : -10;
            }
        }
        // Check columns for a win.
        for (int c = 0; c < 3; c++) {
            if (board[0][c] != EMPTY && board[0][c] == board[1][c] && board[1][c] == board[2][c]) {
                return (board[0][c] == AI) ? 10 : -10;
            }
        }
        // Check main diagonal.
        if (board[0][0] != EMPTY && board[0][0] == board[1][1] && board[1][1] == board[2][2]) {
            return (board[0][0] == AI) ? 10 : -10;
        }
        // Check anti-diagonal.
        if (board[0][2] != EMPTY && board[0][2] == board[1][1] && board[1][1] == board[2][0]) {
            return (board[0][2] == AI) ? 10 : -10;
        }
        return 0;
    }

    // Minimax recursive function to evaluate all possible future game states.
    public static int minimax(char[][] board, int depth, boolean isMax) {
        int score = evaluate(board);

        // Terminal states: prefer faster wins (10 - depth) and slower losses (-10 + depth).
        if (score == 10) return score - depth;
        if (score == -10) return score + depth;
        if (!isMovesLeft(board)) return 0;

        if (isMax) {
            int best = -1000;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (board[r][c] == EMPTY) {
                        board[r][c] = AI;
                        int val = minimax(board, depth + 1, false);
                        board[r][c] = EMPTY; // Undo move
                        if (val > best) best = val;
                    }
                }
            }
            return best;
        } else {
            int best = 1000;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (board[r][c] == EMPTY) {
                        board[r][c] = HUMAN;
                        int val = minimax(board, depth + 1, true);
                        board[r][c] = EMPTY; // Undo move
                        if (val < best) best = val;
                    }
                }
            }
            return best;
        }
    }

    // Finds the optimal (row, col) move for the AI agent using Minimax.
    public static int[] findBestMove(char[][] board) {
        int bestVal = -1000;
        int bestRow = -1, bestCol = -1;

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[r][c] == EMPTY) {
                    board[r][c] = AI;
                    int moveVal = minimax(board, 0, false);
                    board[r][c] = EMPTY;

                    if (moveVal > bestVal) {
                        bestRow = r;
                        bestCol = c;
                        bestVal = moveVal;
                    }
                }
            }
        }
        return new int[] { bestRow, bestCol };
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        char[][] board = {
            { EMPTY, EMPTY, EMPTY },
            { EMPTY, EMPTY, EMPTY },
            { EMPTY, EMPTY, EMPTY }
        };

        System.out.println("=== Tic-Tac-Toe: Human (O) vs AI (X - Minimax) ===");
        printBoard(board);

        while (true) {
            // Human turn
            int hr, hc;
            while (true) {
                System.out.println("Enter your move (row col, each 0 to 2): ");
                if (!sc.hasNextInt()) {
                    sc.close();
                    return;
                }
                hr = sc.nextInt();
                hc = sc.nextInt();
                if (hr >= 0 && hr < 3 && hc >= 0 && hc < 3 && board[hr][hc] == EMPTY) {
                    board[hr][hc] = HUMAN;
                    break;
                }
                System.out.println("Invalid cell. Try again.");
            }
            printBoard(board);

            if (evaluate(board) == -10) {
                System.out.println("Human (O) WINS!");
                break;
            }
            if (!isMovesLeft(board)) {
                System.out.println("Game Draw!");
                break;
            }

            // AI turn using Minimax
            int[] aiMove = findBestMove(board);
            board[aiMove[0]][aiMove[1]] = AI;
            System.out.println("\nAI (X) plays at (" + aiMove[0] + ", " + aiMove[1] + "):");
            printBoard(board);

            if (evaluate(board) == 10) {
                System.out.println("AI (X) WINS!");
                break;
            }
            if (!isMovesLeft(board)) {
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
 * Let b be the number of empty cells (at most 9 on a 3x3 board).
 *
 * 1. Best-case Time Complexity: O(b!) (O(1) for fixed 3x3 board)
 *    Explanation: Late in the game when few cells remain, the search tree is
 *    small; early in the game, Minimax explores the game tree of permutations.
 *
 * 2. Average-case Time Complexity: O(b!) (bounded by 9! = 362,880 states)
 *    Explanation: Plain Minimax without alpha-beta pruning explores all valid
 *    move sequences until terminal win/loss/draw states.
 *
 * 3. Worst-case Time Complexity: O(b!) (at most 9! states, constant O(1) for 3x3)
 *    Explanation: On an empty 3x3 board, there are at most 9! = 362,880 leaf
 *    nodes, each evaluated in O(1) time.
 *
 * 4. Space Complexity: O(b) (at most depth 9 -> O(1) for fixed 3x3 board)
 *    Explanation: The 3x3 board is modified in-place and the recursion stack
 *    depth is at most 9.
 * ============================================================================
 */
