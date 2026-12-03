/*
 * ============================================================================
 * AI Practical 23: Delivery Route Optimization using Genetic Algorithm (TSP)
 * ============================================================================
 * Problem Statement:
 *   A logistics company delivers packages to 10 customer locations from a
 *   central warehouse (0) and returns to the warehouse. Minimize total distance.
 *   - Chromosome: Permutation of customer locations 1..10.
 *   - Operators : Tournament Selection, Order Crossover (OX), Swap Mutation.
 * ============================================================================
 */

#include <iostream>
#include <vector>
#include <string>
#include <cmath>
#include <cstdlib>
#include <cstdio>
#include <climits>
#include <algorithm>

using namespace std;


    const int NUM_CUSTOMERS = 10;
    const int POP_SIZE = 40;
    const int GENERATIONS = 100;
    const double MUTATION_RATE = 0.2;
    vector<vector<double>> dist(NUM_CUSTOMERS + 1, vector<double>(NUM_CUSTOMERS + 1));

    // Initializes coordinates for warehouse (0) and 10 customers (1..10) and builds distance matrix.
    void initDistances() {
        vector<double> x = { 50, 10, 25, 40, 80, 90, 70, 30, 15, 60, 85 };
        vector<double> y = { 50, 20, 80, 15, 75, 30, 10, 45, 60, 90, 55 };
        for (int i = 0; i <= NUM_CUSTOMERS; i++) {
            for (int j = 0; j <= NUM_CUSTOMERS; j++) {
                dist[i][j] = hypot(x[i] - x[j], y[i] - y[j]);
            }
        }
    }

    // Computes total round-trip distance: Warehouse(0) -> route -> Warehouse(0).
    double routeDistance(vector<int>& route) {
        double total = dist[0][route[0]];
        for (int i = 0; i < NUM_CUSTOMERS - 1; i++) {
            total += dist[route[i]][route[i + 1]];
        }
        total += dist[route[NUM_CUSTOMERS - 1]][0];
        return total;
    }

    // Creates a random permutation of customers 1..10.
    vector<int> randomRoute() {
        vector<int> r(NUM_CUSTOMERS);
        for (int i = 0; i < NUM_CUSTOMERS; i++) r[i] = i + 1;
        for (int i = NUM_CUSTOMERS - 1; i > 0; i--) {
            int j = (rand() % (i + 1));
            int tmp = r[i]; r[i] = r[j]; r[j] = tmp;
        }
        return r;
    }

    // Order Crossover (OX) preserving permutation validity.
    vector<int> orderCrossover(vector<int>& p1, vector<int>& p2) {
        vector<int> child(NUM_CUSTOMERS);
        vector<bool> used(NUM_CUSTOMERS + 1);
        int start = (rand() % (NUM_CUSTOMERS));
        int end = (rand() % (NUM_CUSTOMERS));
        if (start > end) { int t = start; start = end; end = t; }

        for (int i = start; i <= end; i++) {
            child[i] = p1[i];
            used[p1[i]] = true;
        }
        int idx = 0;
        for (int i = 0; i < NUM_CUSTOMERS; i++) {
            if (!used[p2[i]]) {
                while (idx >= start && idx <= end) idx++;
                child[idx++] = p2[i];
            }
        }
        return child;
    }

    // Swap mutation exchanges two random customer positions.
    void mutate(vector<int>& route) {
        if (((double)rand() / RAND_MAX) < MUTATION_RATE) {
            int a = (rand() % (NUM_CUSTOMERS));
            int b = (rand() % (NUM_CUSTOMERS));
            int tmp = route[a]; route[a] = route[b]; route[b] = tmp;
        }
    }

    vector<int> tournamentSelect(vector<vector<int>>& pop, vector<double>& fit) {
        int a = (rand() % (POP_SIZE));
        int b = (rand() % (POP_SIZE));
        return (fit[a] > fit[b]) ? pop[a] : pop[b];
    }

    int main() {
        initDistances();
        vector<vector<int>> pop(POP_SIZE, vector<int>(NUM_CUSTOMERS));
        vector<double> fit(POP_SIZE);
        for (int i = 0; i < POP_SIZE; i++) pop[i] = randomRoute();

        vector<int> bestRoute = pop[0];
        double bestDist = routeDistance(bestRoute);

        cout << "=== Delivery Route Optimization (Genetic Algorithm) ===" << endl;
        for (int gen = 1; gen <= GENERATIONS; gen++) {
            for (int i = 0; i < POP_SIZE; i++) {
                double d = routeDistance(pop[i]);
                fit[i] = 1.0 / d;
                if (d < bestDist) {
                    bestDist = d;
                    bestRoute = pop[i];
                }
            }
            if (gen == 1 || gen % 25 == 0) {
                printf("Generation %3d -> Best Distance: %.2f\n", gen, bestDist);
            }

            vector<vector<int>> nextPop(POP_SIZE, vector<int>(NUM_CUSTOMERS));
            nextPop[0] = bestRoute; // Elitism
            for (int i = 1; i < POP_SIZE; i++) {
                vector<int> p1 = tournamentSelect(pop, fit);
                vector<int> p2 = tournamentSelect(pop, fit);
                vector<int> child = orderCrossover(p1, p2);
                mutate(child);
                nextPop[i] = child;
            }
            pop = nextPop;
        }

        cout << "\nOptimal Route: Warehouse(0)";
        for (int c : bestRoute) cout << " -> " << c;
        printf(" -> Warehouse(0)\nMinimum Total Distance: %.2f\n", bestDist);
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G = generations, P = population size, N = number of customers (10).
 * 1. Best-case Time Complexity   : O(G * P * N)
 * 2. Average-case Time Complexity: O(G * P * N)
 * 3. Worst-case Time Complexity  : O(G * P * N)
 *    Explanation: Each generation evaluates P routes of length N and performs
 *    Order Crossover and mutation in O(N) per individual.
 * 4. Space Complexity            : O(P * N)
 *    Explanation: Storing the population of P chromosomes of length N plus
 *    distance matrix O(N^2).
 * ============================================================================
 */
