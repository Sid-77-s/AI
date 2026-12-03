/*
 * ============================================================================
 * AI Practical 9: Warehouse Robot using Goal Stack Planning (GSP)
 * ============================================================================
 * Problem Statement:
 *   An automated warehouse robot must collect a package from Storage Area A,
 *   move it to the Loading Area, and place it on a Delivery Vehicle.
 *   Develop an AI planning system using Goal Stack Planning (GSP) to
 *   determine the sequence of actions required to achieve the goal.
 *
 * Step-by-Step Algorithm (Goal Stack Planning):
 *   1. Define initial world state (robot at Dock, package at StorageAreaA,
 *      robot hands empty, package not on vehicle).
 *   2. Define the goal state: `PackageOnVehicle` (and `RobotAtLoadingArea`).
 *   3. Push the goal onto an explicit `goalStack[]`.
 *   4. While `goalStack` is not empty:
 *        a. Pop the top item `top`.
 *        b. If `top` is a satisfied state predicate, skip it.
 *        c. If `top` is an unsatisfied goal predicate:
 *             - Find the STRIPS-style action whose effect achieves `top`.
 *             - Push the action name onto `goalStack`, then push all of its
 *               preconditions onto `goalStack`.
 *        d. If `top` is an action (all its preconditions are now satisfied):
 *             - Execute the action: update world state (delete/add lists)
 *               and append the action to the final `plan[]`.
 *   5. Print the resulting sequence of actions.
 *
 * Sample Output:
 *   Initial State: Robot at Dock, Package at StorageAreaA, Hands Empty
 *   Goal State   : Package on DeliveryVehicle
 *
 *   Generated Action Plan (Goal Stack Planning):
 *   1. Move(Dock -> StorageAreaA)
 *   2. PickUp(Package, StorageAreaA)
 *   3. Move(StorageAreaA -> LoadingArea)
 *   4. PlaceOnVehicle(Package, DeliveryVehicle)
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


    // Simple array-based stack for Goal Stack Planning.
    vector<string> stack(50);
    int top = -1;

    void push(string item) {
        stack[++top] = item;
    }

    string pop() {
        return stack[top--];
    }

    bool isEmpty() {
        return top == -1;
    }

    // World State Predicates
    string robotLocation = "Dock";
    bool holdingPackage = false;
    bool packageAtStorageA = true;
    bool packageAtLoadingArea = false;
    bool packageOnVehicle = false;

    // Checks whether a given predicate is currently true in the world state.
    bool isTrue(string predicate) {
        if (predicate == ("RobotAt(StorageAreaA)")) return robotLocation == ("StorageAreaA");
        if (predicate == ("RobotAt(LoadingArea)")) return robotLocation == ("LoadingArea");
        if (predicate == ("PackageAt(StorageAreaA)")) return packageAtStorageA;
        if (predicate == ("Holding(Package)")) return holdingPackage;
        if (predicate == ("PackageOn(DeliveryVehicle)")) return packageOnVehicle;
        return false;
    }

    // Executes an action, updating the world state (STRIPS Add & Delete lists).
    void executeAction(string action) {
        if (action == ("ACTION:Move(Dock->StorageAreaA)")) {
            robotLocation = "StorageAreaA";
        } else if (action == ("ACTION:PickUp(Package,StorageAreaA)")) {
            packageAtStorageA = false;
            holdingPackage = true;
        } else if (action == ("ACTION:Move(StorageAreaA->LoadingArea)")) {
            robotLocation = "LoadingArea";
            packageAtLoadingArea = true;
        } else if (action == ("ACTION:PlaceOnVehicle(Package,DeliveryVehicle)")) {
            holdingPackage = false;
            packageAtLoadingArea = false;
            packageOnVehicle = true;
        }
    }

    int main() {
        cout << "=== Warehouse Robot - Goal Stack Planning ===" << endl;
        cout << "Initial State: Robot at " << robotLocation << ", Package at StorageAreaA" << endl;
        cout << "Goal State   : PackageOn(DeliveryVehicle)\n" << endl;

        // Push main goal onto the Goal Stack.
        push("PackageOn(DeliveryVehicle)");

        vector<string> plan(20);
        int planLen = 0;

        while (!isEmpty()) {
            string current = pop();

            // Case 1: Current item is an action ready to execute.
            if ((current.rfind("ACTION:", 0) == 0)) {
                executeAction(current);
                plan[planLen++] = current.substr(7); // Remove "ACTION:" prefix
                continue;
            }

            // Case 2: Current item is a predicate; if already true, nothing to do.
            if (isTrue(current)) {
                continue;
            }

            // Case 3: Current item is an unsatisfied goal predicate -> push action & preconditions.
            if (current == ("PackageOn(DeliveryVehicle)")) {
                push("ACTION:PlaceOnVehicle(Package,DeliveryVehicle)");
                push("RobotAt(LoadingArea)");
                push("Holding(Package)");
            } else if (current == ("RobotAt(LoadingArea)")) {
                push("ACTION:Move(StorageAreaA->LoadingArea)");
                push("RobotAt(StorageAreaA)");
            } else if (current == ("Holding(Package)")) {
                push("ACTION:PickUp(Package,StorageAreaA)");
                push("PackageAt(StorageAreaA)");
                push("RobotAt(StorageAreaA)");
            } else if (current == ("RobotAt(StorageAreaA)")) {
                push("ACTION:Move(Dock->StorageAreaA)");
            }
        }

        // Display the generated sequence of actions.
        cout << "Generated Action Plan:" << endl;
        for (int i = 0; i < planLen; i++) {
            cout << (i << 1) << ". " << plan[i] << endl;
        }
        cout << "\nFinal Check - Package on DeliveryVehicle: " << packageOnVehicle << endl;
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G be the number of goals/subgoals and A be the number of actions in the plan.
 *
 * 1. Best-case Time Complexity: O(G + A)
 *    Explanation: Each goal and action is pushed and popped once in O(1) time.
 *
 * 2. Average-case Time Complexity: O(G + A)
 *    Explanation: For a linear chain of preconditions without goal conflicts,
 *    the stack loop processes each predicate and action in constant time.
 *
 * 3. Worst-case Time Complexity: O(G + A) (for fixed non-conflicting domain)
 *    Explanation: Every subgoal expands directly into its achieving action and
 *    preconditions, taking O(G + A) total steps.
 *
 * 4. Space Complexity: O(G + A)
 *    Explanation: The explicit `stack[]` and `plan[]` arrays store at most
 *    O(G + A) strings.
 * ============================================================================
 */
