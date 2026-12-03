/*
 * ============================================================================
 * AI Practical 19: Manufacturing Job Scheduling using CSP
 * ============================================================================
 * Problem Statement:
 *   A manufacturing company has multiple machines and several jobs. Each job
 *   consists of a sequence of operations, and each operation requires a
 *   specific machine and processing time.
 *
 * CSP Formulation:
 *   - Variables: Job operations `op[0..5]` (3 jobs x 2 operations each = 6 ops).
 *   - Domains  : Possible starting times `0..MAX_TIME`.
 *   - Constraints:
 *       1. No two operations can use the same machine simultaneously.
 *       2. Precedence order: Operation 2 of a job cannot start before
 *          Operation 1 of that same job finishes.
 *
 * Sample Output:
 *   Valid Job Schedule (CSP):
 *   Job1-Op1 (Machine 1, Dur 2) -> Start: 0, End: 2
 *   ...
 * ============================================================================
 */

public class P19_JobSchedulingCSP {

    static final int NUM_OPS = 6;
    static final int MAX_START_TIME = 10;

    // 6 operations: Job 1 (0,1), Job 2 (2,3), Job 3 (4,5)
    static String[] opName   = { "Job1-Op1", "Job1-Op2", "Job2-Op1", "Job2-Op2", "Job3-Op1", "Job3-Op2" };
    static int[] machine     = { 1, 2, 2, 1, 1, 2 }; // Machine required
    static int[] duration    = { 2, 3, 2, 2, 3, 1 }; // Processing time
    static int[] prevOpInJob = { -1, 0, -1, 2, -1, 4 }; // Precedence dependency (-1 if first op)

    // Checks precedence and machine-non-overlap constraints for `opIdx` starting at `start`.
    public static boolean isValid(int opIdx, int start, int[] startTime) {
        int end = start + duration[opIdx];

        // Constraint 1: Precedence order within the same job.
        int prevJobOp = prevOpInJob[opIdx];
        if (prevJobOp != -1) {
            int prevEnd = startTime[prevJobOp] + duration[prevJobOp];
            if (start < prevEnd) {
                return false;
            }
        }

        // Constraint 2: No two operations on the same machine may overlap in time.
        for (int i = 0; i < opIdx; i++) {
            if (machine[i] == machine[opIdx]) {
                int iStart = startTime[i];
                int iEnd = startTime[i] + duration[i];
                if (start < iEnd && iStart < end) {
                    return false;
                }
            }
        }
        return true;
    }

    // Backtracking CSP solver for job shop scheduling.
    public static boolean solveSchedule(int opIdx, int[] startTime) {
        if (opIdx == NUM_OPS) {
            return true;
        }

        for (int t = 0; t <= MAX_START_TIME; t++) {
            if (isValid(opIdx, t, startTime)) {
                startTime[opIdx] = t;
                if (solveSchedule(opIdx + 1, startTime)) {
                    return true;
                }
                startTime[opIdx] = -1; // Backtrack
            }
        }
        return false;
    }

    public static void main(String[] args) {
        int[] startTime = new int[NUM_OPS];
        for (int i = 0; i < NUM_OPS; i++) {
            startTime[i] = -1;
        }

        System.out.println("=== Manufacturing Job Scheduling (CSP) ===");
        if (solveSchedule(0, startTime)) {
            System.out.println("Valid Production Schedule:");
            for (int i = 0; i < NUM_OPS; i++) {
                int end = startTime[i] + duration[i];
                System.out.println("  " + opName[i] + " (Machine " + machine[i]
                        + ", Dur " + duration[i] + ") -> Start: " + startTime[i] + ", End: " + end);
            }
        } else {
            System.out.println("No valid schedule found within time horizon.");
        }
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let N = number of operations (6) and T = domain of start times (MAX_START_TIME + 1).
 *
 * 1. Best-case Time Complexity: O(N^2) (constant O(1) for fixed N=6)
 *    Explanation: When the earliest valid start time works for every operation,
 *    N operations each check up to N previous operations.
 *
 * 2. Average-case Time Complexity: O(T^N) (pruned by precedence & machine checks)
 *    Explanation: Invalid start times violating precedence or machine overlap
 *    are skipped immediately.
 *
 * 3. Worst-case Time Complexity: O(N * T^N)
 *    Explanation: Backtracking explores up to T^N assignments with O(N) checks.
 *
 * 4. Space Complexity: O(N)
 *    Explanation: `startTime[]` and recursion stack depth are O(N).
 * ============================================================================
 */
