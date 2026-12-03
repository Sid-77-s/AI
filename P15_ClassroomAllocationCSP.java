import java.util.Scanner;

/*
 * ============================================================================
 * AI Practical 15: Classroom Allocation System using CSP
 * ============================================================================
 * Problem Statement:
 *   A university has classrooms with different seating capacities and courses
 *   with specified student strengths to be conducted during the same time period.
 *   Develop a CSP-based classroom allocation system:
 *     - Variables: Courses
 *     - Domains  : Available classrooms
 *     - Constraints:
 *         1. Classroom capacity >= Course student strength.
 *         2. No classroom is allocated to more than one course simultaneously.
 *
 * Note:
 *   By Pigeonhole Principle, if `numCourses > numClassrooms` in the exact same
 *   time period, no simultaneous 1-to-1 allocation exists (and the CSP solver
 *   correctly reports this). When `numCourses <= numClassrooms`, it finds a
 *   valid allocation satisfying all capacity and uniqueness constraints.
 *
 * Sample Input:
 *   Enter number of classrooms: 6
 *   Enter classroom capacities: 30 50 60 40 80 45
 *   Enter number of courses: 5
 *   Enter student strength for each course: 35 55 25 70 40
 * ============================================================================
 */

public class P15_ClassroomAllocationCSP {

    // Checks if assigning `roomIdx` to `courseIdx` satisfies capacity and uniqueness.
    public static boolean isSafe(int courseIdx, int roomIdx, int[] courseStrength,
                                 int[] roomCapacity, int[] assignedRoom) {
        // Constraint 1: Classroom must have enough seats for the course.
        if (roomCapacity[roomIdx] < courseStrength[courseIdx]) {
            return false;
        }

        // Constraint 2: Classroom cannot be assigned to another course simultaneously.
        for (int prev = 0; prev < courseIdx; prev++) {
            if (assignedRoom[prev] == roomIdx) {
                return false;
            }
        }
        return true;
    }

    // Backtracking CSP solver for classroom allocation.
    public static boolean allocateClassrooms(int courseIdx, int numCourses, int numRooms,
                                             int[] courseStrength, int[] roomCapacity, int[] assignedRoom) {
        if (courseIdx == numCourses) {
            return true;
        }

        for (int r = 0; r < numRooms; r++) {
            if (isSafe(courseIdx, r, courseStrength, roomCapacity, assignedRoom)) {
                assignedRoom[courseIdx] = r;
                if (allocateClassrooms(courseIdx + 1, numCourses, numRooms, courseStrength, roomCapacity, assignedRoom)) {
                    return true;
                }
                assignedRoom[courseIdx] = -1; // Backtrack
            }
        }
        return false;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("Enter number of classrooms: ");
        int numRooms = sc.nextInt();
        int[] roomCapacity = new int[numRooms];
        System.out.println("Enter seating capacity of each classroom:");
        for (int i = 0; i < numRooms; i++) {
            roomCapacity[i] = sc.nextInt();
        }

        System.out.println("Enter number of courses: ");
        int numCourses = sc.nextInt();
        int[] courseStrength = new int[numCourses];
        System.out.println("Enter student strength of each course:");
        for (int i = 0; i < numCourses; i++) {
            courseStrength[i] = sc.nextInt();
        }

        int[] assignedRoom = new int[numCourses];
        for (int i = 0; i < numCourses; i++) {
            assignedRoom[i] = -1;
        }

        System.out.println("\n--- Classroom Allocation (CSP) ---");
        if (allocateClassrooms(0, numCourses, numRooms, courseStrength, roomCapacity, assignedRoom)) {
            System.out.println("Valid Classroom Allocation Found:");
            for (int i = 0; i < numCourses; i++) {
                int r = assignedRoom[i];
                System.out.println("Course " + (i + 1) + " (Strength: " + courseStrength[i]
                        + ") -> Classroom " + (r + 1) + " (Capacity: " + roomCapacity[r] + ")");
            }
        } else {
            System.out.println("No valid simultaneous classroom allocation exists (insufficient classrooms or capacities).");
        }

        sc.close();
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let C be the number of courses (variables) and R be the number of classrooms (domain).
 *
 * 1. Best-case Time Complexity: O(C^2)
 *    Explanation: If each course immediately matches the first available room
 *    with sufficient capacity, C courses perform at most O(C) checks each.
 *
 * 2. Average-case Time Complexity: O(R^C) (pruned by capacity & uniqueness)
 *    Explanation: Rooms with insufficient capacity or already taken are skipped
 *    immediately before recursing.
 *
 * 3. Worst-case Time Complexity: O(C * R^C)
 *    Explanation: In the worst case (e.g., unsatisfiable instance), backtracking
 *    explores up to R^C assignments with O(C) checks per node.
 *
 * 4. Space Complexity: O(C + R)
 *    Explanation: Input arrays take O(C + R) space, and `assignedRoom[]` plus
 *    recursion stack take O(C) space.
 * ============================================================================
 */
