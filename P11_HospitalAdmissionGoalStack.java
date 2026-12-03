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

public class P11_HospitalAdmissionGoalStack {

    static String[] stack = new String[50];
    static int top = -1;

    static void push(String s) { stack[++top] = s; }
    static String pop() { return stack[top--]; }
    static boolean isEmpty() { return top == -1; }

    // World State Flags
    static boolean registered = false;
    static boolean examined = false;
    static boolean bedAllocated = false;
    static boolean admissionConfirmed = false;

    public static boolean isTrue(String pred) {
        if (pred.equals("Registered")) return registered;
        if (pred.equals("Examined")) return examined;
        if (pred.equals("BedAllocated")) return bedAllocated;
        if (pred.equals("AdmissionConfirmed")) return admissionConfirmed;
        return false;
    }

    public static void executeAction(String action) {
        if (action.equals("ACTION:RegisterPatient()")) registered = true;
        else if (action.equals("ACTION:ConductMedicalExam()")) examined = true;
        else if (action.equals("ACTION:AllocateBed()")) bedAllocated = true;
        else if (action.equals("ACTION:ConfirmAdmission()")) admissionConfirmed = true;
    }

    public static void main(String[] args) {
        System.out.println("=== Hospital Patient Admission - Goal Stack Planning ===");
        System.out.println("Initial State: Patient Arrived (Not Registered)");
        System.out.println("Goal State   : AdmissionConfirmed\n");

        push("AdmissionConfirmed");

        String[] plan = new String[20];
        int planLen = 0;

        while (!isEmpty()) {
            String current = pop();

            if (current.startsWith("ACTION:")) {
                executeAction(current);
                plan[planLen++] = current.substring(7);
                continue;
            }

            if (isTrue(current)) {
                continue;
            }

            if (current.equals("AdmissionConfirmed")) {
                push("ACTION:ConfirmAdmission()");
                push("BedAllocated");
            } else if (current.equals("BedAllocated")) {
                push("ACTION:AllocateBed()");
                push("Examined");
            } else if (current.equals("Examined")) {
                push("ACTION:ConductMedicalExam()");
                push("Registered");
            } else if (current.equals("Registered")) {
                push("ACTION:RegisterPatient()");
            }
        }

        System.out.println("Generated Hospital Admission Plan:");
        for (int i = 0; i < planLen; i++) {
            System.out.println((i + 1) + ". " + plan[i]);
        }
        System.out.println("\nAdmission Confirmed: " + admissionConfirmed);
    }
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
