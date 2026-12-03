/*
 * ============================================================================
 * AI Practical 10: Smart Home Assistant using Goal Stack Planning
 * ============================================================================
 * Problem Statement:
 *   A smart home assistant must prepare a house for a resident's arrival.
 *   The required goal conditions are:
 *     - Lights must be switched ON.
 *     - Air conditioning must be switched ON.
 *     - Main door must be unlocked.
 *     - Curtains must be opened.
 *   Design and implement a planning system using Goal Stack Planning.
 *
 * Step-by-Step Algorithm (Goal Stack Planning):
 *   1. Read initial states (true/false) for Lights, AC, MainDoor, and Curtains
 *      (or whether power is ON).
 *   2. Push the compound goal conditions onto `goalStack[]`.
 *   3. Pop items one by one:
 *        - If a condition is already satisfied in the current state, skip it.
 *        - If unsatisfied, push the action that achieves it followed by its
 *          preconditions (e.g., `PowerAvailable` for Lights/AC).
 *        - When an action is popped, execute it to update the home state and
 *          record it in the action plan.
 *   4. Print the valid sequence of smart home actions.
 *
 * Sample Input:
 *   Is main power ON? (1=Yes, 0=No): 0
 *   Are lights already ON? (1=Yes, 0=No): 0
 *   Is AC already ON? (1=Yes, 0=No): 0
 *   Is main door already unlocked? (1=Yes, 0=No): 0
 *   Are curtains already open? (1=Yes, 0=No): 0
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


    vector<string> stack(50);
    int top = -1;

    void push(string s) { stack[++top] = s; }
    string pop() { return stack[top--]; }
    bool isEmpty() { return top == -1; }

    // Smart Home State
    bool powerOn = false;
    bool lightsOn = false;
    bool acOn = false;
    bool doorUnlocked = false;
    bool curtainsOpen = false;

    bool isSatisfied(string goal) {
        if (goal == ("PowerOn")) return powerOn;
        if (goal == ("LightsOn")) return lightsOn;
        if (goal == ("ACOn")) return acOn;
        if (goal == ("DoorUnlocked")) return doorUnlocked;
        if (goal == ("CurtainsOpen")) return curtainsOpen;
        return false;
    }

    void executeAction(string action) {
        if (action == ("ACTION:TurnOnMainPower()")) {
            powerOn = true;
        } else if (action == ("ACTION:SwitchOnLights()")) {
            lightsOn = true;
        } else if (action == ("ACTION:SwitchOnAC()")) {
            acOn = true;
        } else if (action == ("ACTION:UnlockMainDoor()")) {
            doorUnlocked = true;
        } else if (action == ("ACTION:OpenCurtains()")) {
            curtainsOpen = true;
        }
    }

    int main() {
        cout << "=== Smart Home Assistant - Goal Stack Planning ===" << endl;
        cout << "Is main power ON? (1=Yes, 0=No): " << endl;
        { int _t; cin >> _t; powerOn = (_t == 1); }
        cout << "Are lights already ON? (1=Yes, 0=No): " << endl;
        { int _t; cin >> _t; lightsOn = (_t == 1); }
        cout << "Is AC already ON? (1=Yes, 0=No): " << endl;
        { int _t; cin >> _t; acOn = (_t == 1); }
        cout << "Is main door already unlocked? (1=Yes, 0=No): " << endl;
        { int _t; cin >> _t; doorUnlocked = (_t == 1); }
        cout << "Are curtains already open? (1=Yes, 0=No): " << endl;
        { int _t; cin >> _t; curtainsOpen = (_t == 1); }

        // Push all 4 goal conditions onto the Goal Stack (pushed in reverse so LightsOn is processed first).
        push("CurtainsOpen");
        push("DoorUnlocked");
        push("ACOn");
        push("LightsOn");

        vector<string> plan(20);
        int planLen = 0;

        while (!isEmpty()) {
            string item = pop();

            if ((item.rfind("ACTION:", 0) == 0)) {
                executeAction(item);
                plan[planLen++] = item.substr(7);
                continue;
            }

            if (isSatisfied(item)) {
                continue;
            }

            // Expand unsatisfied goal into achieving action + preconditions.
            if (item == ("LightsOn")) {
                push("ACTION:SwitchOnLights()");
                push("PowerOn");
            } else if (item == ("ACOn")) {
                push("ACTION:SwitchOnAC()");
                push("PowerOn");
            } else if (item == ("PowerOn")) {
                push("ACTION:TurnOnMainPower()");
            } else if (item == ("DoorUnlocked")) {
                push("ACTION:UnlockMainDoor()");
            } else if (item == ("CurtainsOpen")) {
                push("ACTION:OpenCurtains()");
            }
        }

        cout << "\nGenerated Smart Home Preparation Plan:" << endl;
        if (planLen == 0) {
            cout << "All conditions are already satisfied! No actions needed." << endl;
        } else {
            for (int i = 0; i < planLen; i++) {
                cout << (i << 1) << ". " << plan[i] << endl;
            }
        }
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let G be the number of goal conditions (4) and A be the number of actions.
 *
 * 1. Best-case Time Complexity: O(G)
 *    Explanation: If all goal conditions are already true, each is popped and
 *    checked in O(1) time with 0 actions executed.
 *
 * 2. Average-case Time Complexity: O(G + A)
 *    Explanation: Each unsatisfied goal pushes its achieving action and
 *    precondition once onto the stack.
 *
 * 3. Worst-case Time Complexity: O(G + A) (constant O(1) for 4 fixed goals)
 *    Explanation: At most 5 actions are needed when all initial states are false.
 *
 * 4. Space Complexity: O(G + A)
 *    Explanation: The `stack[]` and `plan[]` arrays store at most O(G + A) items.
 * ============================================================================
 */
