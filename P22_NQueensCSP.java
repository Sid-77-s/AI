import java.util.Scanner;

/*
 * ============================================================================
 * AI Practical 22: N-Queens Problem using CSP
 * ============================================================================
 * Problem Statement:
 *   Implement the N-Queens problem using Constraint Satisfaction Problem (CSP)
 *   formulation: place N queens on an N x N chessboard so no two attack.
 *
 * CSP Formulation:
 *   - Variables: `colOfRow[0..N-1]`, where `colOfRow[r]` is the column of the
 *                queen placed in row `r` (one queen per row by design).
 *   - Domain   : Columns `{ 0, 1, ..., N - 1 }`.
 *   - Constraints (for every `prev < r`):
 *       1. Column constraint  : `colOfRow[prev] != colOfRow[r]`
 *       2. Diagonal constraint: `|colOfRow[prev] - colOfRow[r]| != |prev - r|`
 *
 * Sample Input:
 *   Enter N (number of queens): 4
 *
 * Sample Output:
 *   Valid N-Queens CSP Solution:
 *   . Q . .
 *   . . . Q
 *   Q . . .
 *   . . Q .
 * ============================================================================
 */

public class P22_NQueensCSP {

    // Checks CSP constraints (no same column, no same diagonal) against previous rows.
    public static boolean isConsistent(int row, int col, int[] colOfRow) {
        for (int prev = 0; prev < row; prev++) {
            // Same column conflict
            if (colOfRow[prev] == col) {
                return false;
            }
            // Diagonal conflict: row difference equals column difference
            if (Math.abs(colOfRow[prev] - col) == Math.abs(prev - row)) {
                return false;
            }
        }
        return true;
    }

    // Backtracking CSP solver for N-Queens.
    public static boolean solveNQueensCSP(int row, int n, int[] colOfRow) {
        if (row == n) {
            return true;
        }

        for (int col = 0; col < n; col++) {
            if (isConsistent(row, col, colOfRow)) {
                colOfRow[row] = col;
                if (solveNQueensCSP(row + 1, n, colOfRow)) {
                    return true;
                }
                colOfRow[row] = -1; // Backtrack
            }
        }
        return false;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter N (number of queens): ");
        int n = sc.nextInt();

        if (n <= 0) {
            System.out.println("N must be a positive integer.");
            sc.close();
            return;
        }

        int[] colOfRow = new int[n];
        for (int i = 0; i < n; i++) {
            colOfRow[i] = -1;
        }

        if (solveNQueensCSP(0, n, colOfRow)) {
            System.out.println("\nValid N-Queens CSP Solution:");
            for (int r = 0; r < n; r++) {
                for (int c = 0; c < n; c++) {
                    if (colOfRow[r] == c) {
                        System.out.print("Q ");
                    } else {
                        System.out.print(". ");
                    }
                }
                System.out.println();
            }
        } else {
            System.out.println("No solution exists for N = " + n + ".");
        }

        sc.close();
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let N be the number of queens (variables) and also the domain size.
 *
 * 1. Best-case Time Complexity: O(N!) (or O(N^2) for trivial N = 1)
 *    Explanation: Finding the first valid placement explores pruned branches
 *    of the permutation tree.
 *
 * 2. Average-case Time Complexity: O(N!) (much smaller in practice via pruning)
 *    Explanation: Column and diagonal constraints prune invalid columns early.
 *
 * 3. Worst-case Time Complexity: O(N! * N)
 *    Explanation: Up to N! placements are checked, with `isConsistent` taking
 *    O(N) time per placement.
 *
 * 4. Space Complexity: O(N)
 *    Explanation: Using the 1D CSP variable array `colOfRow[N]` instead of a
 *    2D board reduces space to O(N) (plus O(N) recursion stack).
 * ============================================================================
 */
