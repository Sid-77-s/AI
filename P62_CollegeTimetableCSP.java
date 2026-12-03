/*
 * ============================================================================
 * AI Practical 62: College Timetable Generator using CSP
 * ============================================================================
 * Problem Statement:
 *   A department must schedule five courses:
 *     - AI   : Faculty A, Group 1
 *     - CN   : Faculty B, Group 1
 *     - DBMS : Faculty A, Group 2
 *     - OS   : Faculty C, Group 2
 *     - ML   : Faculty B, Group 3
 *   There are 4 available time slots and 3 classrooms.
 *   Constraints:
 *     - Same faculty member cannot teach two courses simultaneously.
 *     - Same student group cannot attend two courses simultaneously.
 *     - Same classroom cannot host two courses in the same time slot.
 *   Task: Implement a CSP algorithm to generate a valid timetable.
 *
 * CSP Formulation:
 *   - Variables: 5 courses `0..4`.
 *   - Domain   : 12 (Slot, Room) pairs (`4 slots x 3 rooms`).
 *   - Constraints: Binary inequality constraints on faculty, group, and room
 *     whenever two courses share the same time slot.
 *
 * Sample Output:
 *   Valid College Timetable (CSP):
 *   AI   | Faculty A | Group 1 | Slot 1 | Room 1
 *   ...
 * ============================================================================
 */

public class P62_CollegeTimetableCSP {

    static final int NUM_COURSES = 5;
    static final int NUM_SLOTS = 4;
    static final int NUM_ROOMS = 3;

    static String[] courses = { "AI", "CN", "DBMS", "OS", "ML" };
    static String[] faculty = { "Faculty A", "Faculty B", "Faculty A", "Faculty C", "Faculty B" };
    static String[] groups  = { "Group 1",   "Group 1",   "Group 2",   "Group 2",   "Group 3" };

    // Checks CSP consistency for assigning (slot, room) to `courseIdx`.
    public static boolean isConsistent(int courseIdx, int slot, int room,
                                       int[] assignedSlot, int[] assignedRoom) {
        for (int prev = 0; prev < courseIdx; prev++) {
            if (assignedSlot[prev] == slot) {
                if (faculty[prev].equals(faculty[courseIdx])) return false;
                if (groups[prev].equals(groups[courseIdx])) return false;
                if (assignedRoom[prev] == room) return false;
            }
        }
        return true;
    }

    // Backtracking CSP solver for college timetable generation.
    public static boolean solveTimetableCSP(int courseIdx, int[] assignedSlot, int[] assignedRoom) {
        if (courseIdx == NUM_COURSES) {
            return true;
        }

        for (int slot = 1; slot <= NUM_SLOTS; slot++) {
            for (int room = 1; room <= NUM_ROOMS; room++) {
                if (isConsistent(courseIdx, slot, room, assignedSlot, assignedRoom)) {
                    assignedSlot[courseIdx] = slot;
                    assignedRoom[courseIdx] = room;

                    if (solveTimetableCSP(courseIdx + 1, assignedSlot, assignedRoom)) {
                        return true;
                    }

                    assignedSlot[courseIdx] = -1;
                    assignedRoom[courseIdx] = -1;
                }
            }
        }
        return false;
    }

    public static void main(String[] args) {
        int[] assignedSlot = new int[NUM_COURSES];
        int[] assignedRoom = new int[NUM_COURSES];
        for (int i = 0; i < NUM_COURSES; i++) {
            assignedSlot[i] = -1;
            assignedRoom[i] = -1;
        }

        System.out.println("=== College Timetable Generator (CSP) ===");
        if (solveTimetableCSP(0, assignedSlot, assignedRoom)) {
            System.out.println("Course\t| Faculty\t| Student Group\t| Time Slot\t| Classroom");
            System.out.println("--------------------------------------------------------------------");
            for (int i = 0; i < NUM_COURSES; i++) {
                System.out.println(courses[i] + "\t| " + faculty[i] + "\t| " + groups[i]
                        + "\t| Slot " + assignedSlot[i] + "\t| Room " + assignedRoom[i]);
            }
        } else {
            System.out.println("No valid timetable satisfies all CSP constraints.");
        }
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let N = number of courses (5), S = slots (4), R = rooms (3), D = S * R = 12.
 *
 * 1. Best-case Time Complexity: O(N^2) (constant O(1) for fixed N=5, D=12)
 *    Explanation: First valid (slot, room) pair works at each step without
 *    backtracking.
 *
 * 2. Average-case Time Complexity: O(D^N) (heavily pruned by CSP constraints)
 *    Explanation: Faculty, group, and room conflicts prune invalid pairs early.
 *
 * 3. Worst-case Time Complexity: O(N * D^N)
 *    Explanation: Up to D^N assignments with O(N) consistency checks per node.
 *
 * 4. Space Complexity: O(N)
 *    Explanation: `assignedSlot[]`, `assignedRoom[]`, and recursion stack take O(N).
 * ============================================================================
 */
