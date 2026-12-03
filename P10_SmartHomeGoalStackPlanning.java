import java.util.Scanner;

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

public class P10_SmartHomeGoalStackPlanning {

    static String[] stack = new String[50];
    static int top = -1;

    static void push(String s) { stack[++top] = s; }
    static String pop() { return stack[top--]; }
    static boolean isEmpty() { return top == -1; }

    // Smart Home State
    static boolean powerOn = false;
    static boolean lightsOn = false;
    static boolean acOn = false;
    static boolean doorUnlocked = false;
    static boolean curtainsOpen = false;

    public static boolean isSatisfied(String goal) {
        if (goal.equals("PowerOn")) return powerOn;
        if (goal.equals("LightsOn")) return lightsOn;
        if (goal.equals("ACOn")) return acOn;
        if (goal.equals("DoorUnlocked")) return doorUnlocked;
        if (goal.equals("CurtainsOpen")) return curtainsOpen;
        return false;
    }

    public static void executeAction(String action) {
        if (action.equals("ACTION:TurnOnMainPower()")) {
            powerOn = true;
        } else if (action.equals("ACTION:SwitchOnLights()")) {
            lightsOn = true;
        } else if (action.equals("ACTION:SwitchOnAC()")) {
            acOn = true;
        } else if (action.equals("ACTION:UnlockMainDoor()")) {
            doorUnlocked = true;
        } else if (action.equals("ACTION:OpenCurtains()")) {
            curtainsOpen = true;
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("=== Smart Home Assistant - Goal Stack Planning ===");
        System.out.println("Is main power ON? (1=Yes, 0=No): ");
        powerOn = (sc.nextInt() == 1);
        System.out.println("Are lights already ON? (1=Yes, 0=No): ");
        lightsOn = (sc.nextInt() == 1);
        System.out.println("Is AC already ON? (1=Yes, 0=No): ");
        acOn = (sc.nextInt() == 1);
        System.out.println("Is main door already unlocked? (1=Yes, 0=No): ");
        doorUnlocked = (sc.nextInt() == 1);
        System.out.println("Are curtains already open? (1=Yes, 0=No): ");
        curtainsOpen = (sc.nextInt() == 1);

        // Push all 4 goal conditions onto the Goal Stack (pushed in reverse so LightsOn is processed first).
        push("CurtainsOpen");
        push("DoorUnlocked");
        push("ACOn");
        push("LightsOn");

        String[] plan = new String[20];
        int planLen = 0;

        while (!isEmpty()) {
            String item = pop();

            if (item.startsWith("ACTION:")) {
                executeAction(item);
                plan[planLen++] = item.substring(7);
                continue;
            }

            if (isSatisfied(item)) {
                continue;
            }

            // Expand unsatisfied goal into achieving action + preconditions.
            if (item.equals("LightsOn")) {
                push("ACTION:SwitchOnLights()");
                push("PowerOn");
            } else if (item.equals("ACOn")) {
                push("ACTION:SwitchOnAC()");
                push("PowerOn");
            } else if (item.equals("PowerOn")) {
                push("ACTION:TurnOnMainPower()");
            } else if (item.equals("DoorUnlocked")) {
                push("ACTION:UnlockMainDoor()");
            } else if (item.equals("CurtainsOpen")) {
                push("ACTION:OpenCurtains()");
            }
        }

        System.out.println("\nGenerated Smart Home Preparation Plan:");
        if (planLen == 0) {
            System.out.println("All conditions are already satisfied! No actions needed.");
        } else {
            for (int i = 0; i < planLen; i++) {
                System.out.println((i + 1) + ". " + plan[i]);
            }
        }

        sc.close();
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
