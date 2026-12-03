/*
 * ============================================================================
 * AI Practical 11: Hospital Patient Admission using Goal Stack Planning
 * ============================================================================
 * Problem Statement:
 *   A hospital needs to plan the admission of a patient. The patient must
 *   undergo registration, medical examination, bed allocation, and admission
 *   confirmation.
 *   Design and implement a planning system using Goal Stack Planning to
 *   generate a valid sequence of activities.
 *
 * Step-by-Step Algorithm (Goal Stack Planning):
 *   1. Initial state: `Registered = false`, `Examined = false`,
 *      `BedAllocated = false`, `AdmissionConfirmed = false`.
 *   2. Goal state: `AdmissionConfirmed`.
 *   3. Push `AdmissionConfirmed` onto the Goal Stack.
 *   4. Pop from the stack:
 *        - `AdmissionConfirmed` requires `ConfirmAdmission()` + precondition `BedAllocated`.
 *        - `BedAllocated` requires `AllocateBed()` + precondition `Examined`.
 *        - `Examined` requires `ConductMedicalExam()` + precondition `Registered`.
 *        - `Registered` requires `RegisterPatient()` (no preconditions).
 *   5. Execute each action as its preconditions are satisfied and print the plan.
 *
 * Sample Output:
 *   Generated Hospital Admission Plan:
 *   1. RegisterPatient()
 *   2. ConductMedicalExam()
 *   3. AllocateBed()
 *   4. ConfirmAdmission()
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

    // World State Flags
    bool registered = false;
    bool examined = false;
    bool bedAllocated = false;
    bool admissionConfirmed = false;

    bool isTrue(string pred) {
        if (pred == ("Registered")) return registered;
        if (pred == ("Examined")) return examined;
        if (pred == ("BedAllocated")) return bedAllocated;
        if (pred == ("AdmissionConfirmed")) return admissionConfirmed;
        return false;
    }

    void executeAction(string action) {
        if (action == ("ACTION:RegisterPatient()")) registered = true;
        else if (action == ("ACTION:ConductMedicalExam()")) examined = true;
        else if (action == ("ACTION:AllocateBed()")) bedAllocated = true;
        else if (action == ("ACTION:ConfirmAdmission()")) admissionConfirmed = true;
    }

    int main() {
        cout << "=== Hospital Patient Admission - Goal Stack Planning ===" << endl;
        cout << "Initial State: Patient Arrived (Not Registered)" << endl;
        cout << "Goal State   : AdmissionConfirmed\n" << endl;

        push("AdmissionConfirmed");

        vector<string> plan(20);
        int planLen = 0;

        while (!isEmpty()) {
            string current = pop();

            if ((current.rfind("ACTION:", 0) == 0)) {
                executeAction(current);
                plan[planLen++] = current.substr(7);
                continue;
            }

            if (isTrue(current)) {
                continue;
            }

            if (current == ("AdmissionConfirmed")) {
                push("ACTION:ConfirmAdmission()");
                push("BedAllocated");
            } else if (current == ("BedAllocated")) {
                push("ACTION:AllocateBed()");
                push("Examined");
            } else if (current == ("Examined")) {
                push("ACTION:ConductMedicalExam()");
                push("Registered");
            } else if (current == ("Registered")) {
                push("ACTION:RegisterPatient()");
            }
        }

        cout << "Generated Hospital Admission Plan:" << endl;
        for (int i = 0; i < planLen; i++) {
            cout << (i << 1) << ". " << plan[i] << endl;
        }
        cout << "\nAdmission Confirmed: " << admissionConfirmed << endl;
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let n be the number of admission stages (here n = 4).
 *
 * 1. Best-case Time Complexity: O(n) (O(1) for fixed 4 stages)
 *    Explanation: Each goal and action is pushed and popped once in O(1) time.
 *
 * 2. Average-case Time Complexity: O(n)
 *    Explanation: The sequential dependency chain unwinds linearly in n steps.
 *
 * 3. Worst-case Time Complexity: O(n)
 *    Explanation: Even starting from scratch, exactly 4 goals and 4 actions
 *    are processed.
 *
 * 4. Space Complexity: O(n)
 *    Explanation: `stack[]` and `plan[]` hold at most 2n items.
 * ============================================================================
 */
