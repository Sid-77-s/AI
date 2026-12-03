import java.util.Random;

/*
 * ============================================================================
 * AI Practical 25: Examination Timetable Optimization using Genetic Algorithm
 * ============================================================================
 * Problem Statement:
 *   Schedule 10 subjects across 5 days with 3 time slots per day (15 slots).
 *   Minimize examination conflicts for subjects sharing common students.
 * ============================================================================
 */

public class P25_ExamTimetableGA {

    static final int SUBJECTS = 10;
    static final int SLOTS = 15; // 5 days x 3 slots/day
    static final int POP_SIZE = 40;
    static final int GENERATIONS = 100;
    static Random rand = new Random(11);

    // Pairs of subjects sharing common students.
    static int[][] conflicts = {
        {0,1}, {0,2}, {1,3}, {2,4}, {3,5}, {4,6}, {5,7}, {6,8}, {7,9}, {8,9}, {1,4}, {2,5}
    };

    static int countConflicts(int[] chrom) {
        int c = 0;
        for (int[] pair : conflicts) {
            if (chrom[pair[0]] == chrom[pair[1]]) c++;
        }
        return c;
    }

    public static void main(String[] args) {
        int[][] pop = new int[POP_SIZE][SUBJECTS];
        for (int i = 0; i < POP_SIZE; i++) {
            for (int j = 0; j < SUBJECTS; j++) pop[i][j] = rand.nextInt(SLOTS);
        }

        int[] best = pop[0].clone();
        int bestConf = countConflicts(best);

        for (int g = 1; g <= GENERATIONS && bestConf > 0; g++) {
            int[][] next = new int[POP_SIZE][SUBJECTS];
            next[0] = best.clone();
            for (int i = 1; i < POP_SIZE; i++) {
                int a = rand.nextInt(POP_SIZE), b = rand.nextInt(POP_SIZE);
                int[] p1 = (countConflicts(pop[a]) <= countConflicts(pop[b])) ? pop[a] : pop[b];
                a = rand.nextInt(POP_SIZE); b = rand.nextInt(POP_SIZE);
                int[] p2 = (countConflicts(pop[a]) <= countConflicts(pop[b])) ? pop[a] : pop[b];

                int point = rand.nextInt(SUBJECTS);
                int[] child = new int[SUBJECTS];
                for (int j = 0; j < SUBJECTS; j++) {
                    child[j] = (j < point) ? p1[j] : p2[j];
                    if (rand.nextDouble() < 0.15) child[j] = rand.nextInt(SLOTS);
                }
                next[i] = child;
                int c = countConflicts(child);
                if (c < bestConf) { bestConf = c; best = child.clone(); }
            }
            pop = next;
        }

        System.out.println("=== Examination Timetable Optimization (Genetic Algorithm) ===");
        for (int s = 0; s < SUBJECTS; s++) {
            int day = (best[s] / 3) + 1;
            int slot = (best[s] % 3) + 1;
            System.out.println("  Subject " + (s + 1) + " -> Day " + day + ", Slot " + slot);
        }
        System.out.println("Total Conflicts: " + bestConf);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, S = 10 subjects, C = conflict pairs.
 * 1. Best-case Time Complexity   : O(P * (S + C)) (if conflict-free in Gen 1)
 * 2. Average-case Time Complexity: O(G * P * (S + C))
 * 3. Worst-case Time Complexity  : O(G * P * (S + C))
 * 4. Space Complexity            : O(P * S)
 * ============================================================================
 */
