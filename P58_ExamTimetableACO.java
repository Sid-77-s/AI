import java.util.Random;

/*
 * ============================================================================
 * AI Practical 58: Examination Timetable Optimization using ACO
 * ============================================================================
 * Problem Statement:
 *   Schedule 8 subjects across 6 time slots while minimizing conflicts for
 *   subjects having common enrolled students using ACO.
 * ============================================================================
 */

public class P58_ExamTimetableACO {

    static final int SUBJECTS = 8, SLOTS = 6, ANTS = 15, ITERS = 40;
    static Random rand = new Random(58);

    static int[][] conflicts = {
        {0,1}, {0,2}, {1,3}, {2,4}, {3,5}, {4,6}, {5,7}, {6,7}, {1,4}, {2,5}
    };

    static int countConflicts(int[] tt) {
        int c = 0;
        for (int[] p : conflicts) if (tt[p[0]] == tt[p[1]]) c++;
        return c;
    }

    public static void main(String[] args) {
        double[][] pher = new double[SUBJECTS][SLOTS];
        for (int s = 0; s < SUBJECTS; s++) for (int sl = 0; sl < SLOTS; sl++) pher[s][sl] = 1.0;

        int[] best = new int[SUBJECTS];
        int bestConf = 999999;

        for (int it = 1; it <= ITERS && bestConf > 0; it++) {
            int[][] sols = new int[ANTS][SUBJECTS];
            int[] confs = new int[ANTS];

            for (int k = 0; k < ANTS; k++) {
                for (int s = 0; s < SUBJECTS; s++) {
                    double sum = 0;
                    for (int sl = 0; sl < SLOTS; sl++) sum += pher[s][sl];
                    double r = rand.nextDouble() * sum, acc = 0;
                    int chosen = 0;
                    for (int sl = 0; sl < SLOTS; sl++) {
                        acc += pher[s][sl];
                        if (acc >= r) { chosen = sl; break; }
                    }
                    sols[k][s] = chosen;
                }
                confs[k] = countConflicts(sols[k]);
                if (confs[k] < bestConf) { bestConf = confs[k]; best = sols[k].clone(); }
            }
            for (int s = 0; s < SUBJECTS; s++) for (int sl = 0; sl < SLOTS; sl++) pher[s][sl] *= 0.6;
            for (int k = 0; k < ANTS; k++) {
                double dep = 10.0 / (1.0 + confs[k]);
                for (int s = 0; s < SUBJECTS; s++) pher[s][sols[k][s]] += dep;
            }
        }

        System.out.println("=== Examination Timetable Optimization (ACO) ===");
        for (int s = 0; s < SUBJECTS; s++) {
            System.out.println("  Subject " + (s + 1) + " -> Time Slot " + (best[s] + 1));
        }
        System.out.println("Total Conflicts: " + bestConf);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let T = iterations, K = ants, S = 8 subjects, L = 6 slots, C = conflict pairs.
 * 1. Best-case Time Complexity   : O(K * (S * L + C)) (if 0 conflicts in Iter 1)
 * 2. Average/Worst Time Complexity: O(T * K * (S * L + C))
 * 3. Space Complexity            : O(S * L + K * S)
 * ============================================================================
 */
