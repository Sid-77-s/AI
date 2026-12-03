import java.util.Random;

/*
 * ============================================================================
 * AI Practical 24: Employee-Task Assignment using Genetic Algorithm
 * ============================================================================
 * Problem Statement:
 *   An IT company has 8 employees and 8 software development tasks. Assign
 *   exactly one task to each employee to maximize total productivity.
 * ============================================================================
 */

public class P24_EmployeeTaskGA {

    static final int N = 8;
    static final int POP_SIZE = 30;
    static final int GENERATIONS = 80;
    static Random rand = new Random(7);

    // Compatibility/productivity score: score[emp][task]
    static int[][] score = {
        { 9, 4, 6, 3, 7, 5, 8, 2 },
        { 5, 8, 4, 7, 6, 9, 3, 5 },
        { 6, 5, 9, 4, 8, 3, 7, 6 },
        { 4, 7, 5, 9, 3, 6, 8, 4 },
        { 8, 3, 7, 5, 9, 4, 6, 7 },
        { 3, 9, 6, 8, 4, 7, 5, 8 },
        { 7, 6, 8, 4, 5, 8, 9, 3 },
        { 5, 4, 3, 6, 7, 5, 4, 9 }
    };

    static int fitness(int[] chrom) {
        int total = 0;
        for (int emp = 0; emp < N; emp++) total += score[emp][chrom[emp]];
        return total;
    }

    static int[] randomPerm() {
        int[] p = new int[N];
        for (int i = 0; i < N; i++) p[i] = i;
        for (int i = N - 1; i > 0; i--) {
            int j = rand.nextInt(i + 1);
            int t = p[i]; p[i] = p[j]; p[j] = t;
        }
        return p;
    }

    static int[] orderCrossover(int[] p1, int[] p2) {
        int[] child = new int[N];
        boolean[] used = new boolean[N];
        int s = rand.nextInt(N), e = rand.nextInt(N);
        if (s > e) { int t = s; s = e; e = t; }
        for (int i = s; i <= e; i++) { child[i] = p1[i]; used[p1[i]] = true; }
        int idx = 0;
        for (int i = 0; i < N; i++) {
            if (!used[p2[i]]) {
                while (idx >= s && idx <= e) idx++;
                child[idx++] = p2[i];
            }
        }
        return child;
    }

    static void mutate(int[] c) {
        if (rand.nextDouble() < 0.25) {
            int a = rand.nextInt(N), b = rand.nextInt(N);
            int t = c[a]; c[a] = c[b]; c[b] = t;
        }
    }

    public static void main(String[] args) {
        int[][] pop = new int[POP_SIZE][N];
        for (int i = 0; i < POP_SIZE; i++) pop[i] = randomPerm();

        int[] best = pop[0].clone();
        int bestFit = fitness(best);

        for (int g = 1; g <= GENERATIONS; g++) {
            int[] fit = new int[POP_SIZE];
            for (int i = 0; i < POP_SIZE; i++) {
                fit[i] = fitness(pop[i]);
                if (fit[i] > bestFit) { bestFit = fit[i]; best = pop[i].clone(); }
            }
            int[][] next = new int[POP_SIZE][N];
            next[0] = best.clone();
            for (int i = 1; i < POP_SIZE; i++) {
                int a = rand.nextInt(POP_SIZE), b = rand.nextInt(POP_SIZE);
                int[] p1 = (fit[a] > fit[b]) ? pop[a] : pop[b];
                a = rand.nextInt(POP_SIZE); b = rand.nextInt(POP_SIZE);
                int[] p2 = (fit[a] > fit[b]) ? pop[a] : pop[b];
                int[] child = orderCrossover(p1, p2);
                mutate(child);
                next[i] = child;
            }
            pop = next;
        }

        System.out.println("=== Employee-Task Assignment (Genetic Algorithm) ===");
        for (int emp = 0; emp < N; emp++) {
            System.out.println("  Employee " + (emp + 1) + " -> Task " + (best[emp] + 1)
                    + " (Score: " + score[emp][best[emp]] + ")");
        }
        System.out.println("Maximum Total Productivity Score: " + bestFit);
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, N = 8 employees/tasks.
 * 1. Best-case Time Complexity   : O(G * P * N)
 * 2. Average-case Time Complexity: O(G * P * N)
 * 3. Worst-case Time Complexity  : O(G * P * N)
 * 4. Space Complexity            : O(P * N)
 * ============================================================================
 */
