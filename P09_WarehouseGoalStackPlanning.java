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

public class P09_WarehouseGoalStackPlanning {

    // Simple array-based stack for Goal Stack Planning.
    static String[] stack = new String[50];
    static int top = -1;

    static void push(String item) {
        stack[++top] = item;
    }

    static String pop() {
        return stack[top--];
    }

    static boolean isEmpty() {
        return top == -1;
    }

    // World State Predicates
    static String robotLocation = "Dock";
    static boolean holdingPackage = false;
    static boolean packageAtStorageA = true;
    static boolean packageAtLoadingArea = false;
    static boolean packageOnVehicle = false;

    // Checks whether a given predicate is currently true in the world state.
    public static boolean isTrue(String predicate) {
        if (predicate.equals("RobotAt(StorageAreaA)")) return robotLocation.equals("StorageAreaA");
        if (predicate.equals("RobotAt(LoadingArea)")) return robotLocation.equals("LoadingArea");
        if (predicate.equals("PackageAt(StorageAreaA)")) return packageAtStorageA;
        if (predicate.equals("Holding(Package)")) return holdingPackage;
        if (predicate.equals("PackageOn(DeliveryVehicle)")) return packageOnVehicle;
        return false;
    }

    // Executes an action, updating the world state (STRIPS Add & Delete lists).
    public static void executeAction(String action) {
        if (action.equals("ACTION:Move(Dock->StorageAreaA)")) {
            robotLocation = "StorageAreaA";
        } else if (action.equals("ACTION:PickUp(Package,StorageAreaA)")) {
            packageAtStorageA = false;
            holdingPackage = true;
        } else if (action.equals("ACTION:Move(StorageAreaA->LoadingArea)")) {
            robotLocation = "LoadingArea";
            packageAtLoadingArea = true;
        } else if (action.equals("ACTION:PlaceOnVehicle(Package,DeliveryVehicle)")) {
            holdingPackage = false;
            packageAtLoadingArea = false;
            packageOnVehicle = true;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Warehouse Robot - Goal Stack Planning ===");
        System.out.println("Initial State: Robot at " + robotLocation + ", Package at StorageAreaA");
        System.out.println("Goal State   : PackageOn(DeliveryVehicle)\n");

        // Push main goal onto the Goal Stack.
        push("PackageOn(DeliveryVehicle)");

        String[] plan = new String[20];
        int planLen = 0;

        while (!isEmpty()) {
            String current = pop();

            // Case 1: Current item is an action ready to execute.
            if (current.startsWith("ACTION:")) {
                executeAction(current);
                plan[planLen++] = current.substring(7); // Remove "ACTION:" prefix
                continue;
            }

            // Case 2: Current item is a predicate; if already true, nothing to do.
            if (isTrue(current)) {
                continue;
            }

            // Case 3: Current item is an unsatisfied goal predicate -> push action & preconditions.
            if (current.equals("PackageOn(DeliveryVehicle)")) {
                push("ACTION:PlaceOnVehicle(Package,DeliveryVehicle)");
                push("RobotAt(LoadingArea)");
                push("Holding(Package)");
            } else if (current.equals("RobotAt(LoadingArea)")) {
                push("ACTION:Move(StorageAreaA->LoadingArea)");
                push("RobotAt(StorageAreaA)");
            } else if (current.equals("Holding(Package)")) {
                push("ACTION:PickUp(Package,StorageAreaA)");
                push("PackageAt(StorageAreaA)");
                push("RobotAt(StorageAreaA)");
            } else if (current.equals("RobotAt(StorageAreaA)")) {
                push("ACTION:Move(Dock->StorageAreaA)");
            }
        }

        // Display the generated sequence of actions.
        System.out.println("Generated Action Plan:");
        for (int i = 0; i < planLen; i++) {
            System.out.println((i + 1) + ". " + plan[i]);
        }
        System.out.println("\nFinal Check - Package on DeliveryVehicle: " + packageOnVehicle);
    }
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
