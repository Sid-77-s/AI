/*
 * ============================================================================
 * AI Practical 20: Delivery Vehicle Assignment using CSP
 * ============================================================================
 * Problem Statement:
 *   A logistics company has 5 delivery vehicles and 10 delivery locations.
 *   Each vehicle has a limited carrying capacity, and certain delivery
 *   locations have time restrictions (Morning or Afternoon).
 *
 * CSP Formulation:
 *   - Variables: 10 delivery locations (`loc[0..9]`).
 *   - Domains  : 5 delivery vehicles (`V0..V4`).
 *   - Constraints:
 *       1. Total package weight assigned to a vehicle <= its capacity.
 *       2. Vehicle must be available for the location's required time window.
 *
 * Sample Output:
 *   Valid Vehicle-to-Delivery Assignment:
 *   Location 1 (Weight 10, Window: Morning) -> Vehicle 1
 *   ...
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


    const int NUM_LOCATIONS = 10;
    const int NUM_VEHICLES = 5;

    // Package weights at the 10 delivery locations.
    vector<int> locWeight = { 10, 15, 12, 8, 20, 14, 9, 16, 11, 13 };
    // Time window required by each location: 0 = Morning, 1 = Afternoon.
    vector<int> locWindow = { 0, 1, 0, 1, 0, 1, 0, 1, 0, 1 };

    // Carrying capacity of the 5 vehicles.
    vector<int> vehicleCapacity = { 35, 30, 40, 25, 35 };
    // Vehicle time-window availability: vehicleAvail[v][window]
    vector<vector<bool>> vehicleAvail = {
        { true,  true  }, // Vehicle 0: Morning & Afternoon
        { true,  false }, // Vehicle 1: Morning only
        { false, true  }, // Vehicle 2: Afternoon only
        { true,  true  }, // Vehicle 3: Morning & Afternoon
        { true,  true  }  // Vehicle 4: Morning & Afternoon
    };

    // Checks capacity and time-window constraints for assigning `v` to `loc`.
    bool isSafe(int loc, int v, vector<int>& assignedVehicle, vector<int>& currentLoad) {
        // Constraint 1: Vehicle must support the location's time window.
        if (!vehicleAvail[v][locWindow[loc]]) {
            return false;
        }
        // Constraint 2: Adding this location's package must not exceed capacity.
        if (currentLoad[v] + locWeight[loc] > vehicleCapacity[v]) {
            return false;
        }
        return true;
    }

    // Backtracking CSP solver for delivery assignment.
    bool solveDeliveryCSP(int loc, vector<int>& assignedVehicle, vector<int>& currentLoad) {
        if (loc == NUM_LOCATIONS) {
            return true;
        }

        for (int v = 0; v < NUM_VEHICLES; v++) {
            if (isSafe(loc, v, assignedVehicle, currentLoad)) {
                assignedVehicle[loc] = v;
                currentLoad[v] += locWeight[loc];

                if (solveDeliveryCSP(loc + 1, assignedVehicle, currentLoad)) {
                    return true;
                }

                // Backtrack
                currentLoad[v] -= locWeight[loc];
                assignedVehicle[loc] = -1;
            }
        }
        return false;
    }

    int main() {
        vector<int> assignedVehicle(NUM_LOCATIONS);
        vector<int> currentLoad(NUM_VEHICLES);
        for (int i = 0; i < NUM_LOCATIONS; i++) {
            assignedVehicle[i] = -1;
        }

        cout << "=== Logistics Delivery Assignment (CSP) ===" << endl;
        if (solveDeliveryCSP(0, assignedVehicle, currentLoad)) {
            cout << "Valid Vehicle-to-Location Assignment:" << endl;
            for (int i = 0; i < NUM_LOCATIONS; i++) {
                string win = (locWindow[i] == 0) ? "Morning" : "Afternoon";
                cout << "  Location " << (i << 1) << " (Weight: " << locWeight[i]
                        << ", " << win << ") -> Vehicle " << (assignedVehicle[i] << 1) << endl;
            }
            cout << "\nVehicle Load Summary:" << endl;
            for (int v = 0; v < NUM_VEHICLES; v++) {
                cout << "  Vehicle " << (v << 1) << ": " << currentLoad[v] << " / " << vehicleCapacity[v] << endl;
            }
        } else {
            cout << "No valid delivery assignment satisfies all constraints." << endl;
        }
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let L = number of locations (10) and V = number of vehicles (5).
 *
 * 1. Best-case Time Complexity: O(L) (constant O(1) for fixed L=10, V=5)
 *    Explanation: If each location fits in the first valid vehicle without
 *    backtracking, each of L locations takes O(1) check time.
 *
 * 2. Average-case Time Complexity: O(V^L) (pruned by capacity & time window)
 *    Explanation: Capacity and time-window checks prune invalid branches early.
 *
 * 3. Worst-case Time Complexity: O(V^L)
 *    Explanation: In the worst case, backtracking explores up to V^L states.
 *
 * 4. Space Complexity: O(L + V)
 *    Explanation: `assignedVehicle[]`, `currentLoad[]`, and recursion stack
 *    use O(L + V) space.
 * ============================================================================
 */
