/*
 * ============================================================================
 * AI Practical 61: College Timetable Generator using Search Algorithm (DFS)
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
 *     1. The same faculty member cannot teach two courses in the same time slot.
 *     2. The same student group cannot attend two courses in the same time slot.
 *     3. Two courses cannot occupy the same classroom in the same time slot.
 *   Task: Implement a search algorithm (Depth-First State-Space Search) to
 *   generate a valid timetable.
 *
 * Step-by-Step Algorithm (DFS State-Space Search):
 *   1. Represent each course `i` (0 to 4) with its name, faculty, and student group.
 *   2. Maintain arrays `assignedSlot[5]` and `assignedRoom[5]` (initially -1).
 *   3. Start DFS search at `courseIndex = 0`:
 *        a. Base case: If `courseIndex == 5`, all 5 courses are validly scheduled -> return true.
 *        b. Try every `(slot, room)` pair (`slot = 1..4`, `room = 1..3`):
 *             - Check `isValidAssignment(courseIndex, slot, room)` against all
 *               previously scheduled courses `0 to courseIndex - 1`:
 *                 * If `assignedSlot[j] == slot`:
 *                     - Reject if same faculty, OR same student group, OR same room.
 *             - If valid, assign `assignedSlot[courseIndex] = slot` and
 *               `assignedRoom[courseIndex] = room`.
 *             - Recursively search for `courseIndex + 1`.
 *             - If recursion returns true, a complete valid timetable is found!
 *             - Otherwise undo the assignment (-1) and try the next (slot, room).
 *   4. Print the generated valid timetable.
 *
 * Sample Output:
 *   Valid College Timetable Generated:
 *   Course | Faculty   | Student Group | Time Slot | Classroom
 *   ------------------------------------------------------------
 *   AI     | Faculty A | Group 1       | Slot 1    | Room 1
 *   CN     | Faculty B | Group 1       | Slot 2    | Room 1
 *   DBMS   | Faculty A | Group 2       | Slot 2    | Room 2
 *   OS     | Faculty C | Group 2       | Slot 1    | Room 2
 *   ML     | Faculty B | Group 3       | Slot 1    | Room 3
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


    // Total number of courses, time slots, and classrooms from the problem statement.
    const int NUM_COURSES = 5;
    const int NUM_SLOTS = 4;
    const int NUM_ROOMS = 3;

    // Course details given in the problem statement.
    vector<string> courses = { "AI", "CN", "DBMS", "OS", "ML" };
    vector<string> faculty = { "Faculty A", "Faculty B", "Faculty A", "Faculty C", "Faculty B" };
    vector<string> groups = { "Group 1",   "Group 1",   "Group 2",   "Group 2",   "Group 3" };

    // Checks whether assigning (slot, room) to `courseIdx` violates any constraint
    // with already scheduled courses (0 to courseIdx - 1).
    bool isValidAssignment(int courseIdx, int slot, int room,
                                            vector<int>& assignedSlot, vector<int>& assignedRoom) {
        for (int prev = 0; prev < courseIdx; prev++) {
            // Conflicts can only happen if another course is in the SAME time slot.
            if (assignedSlot[prev] == slot) {
                // Constraint 1: Same faculty cannot teach two courses simultaneously.
                if (faculty[prev] == (faculty[courseIdx])) {
                    return false;
                }
                // Constraint 2: Same student group cannot attend two courses simultaneously.
                if (groups[prev] == (groups[courseIdx])) {
                    return false;
                }
                // Constraint 3: Same classroom cannot host two courses in the same slot.
                if (assignedRoom[prev] == room) {
                    return false;
                }
            }
        }
        return true;
    }

    // Depth-First Search (DFS) over the state space of (slot, room) assignments.
    bool searchTimetable(int courseIdx, vector<int>& assignedSlot, vector<int>& assignedRoom) {
        // Base case: all 5 courses have been assigned valid slots and rooms.
        if (courseIdx == NUM_COURSES) {
            return true;
        }

        // Try each available time slot (1 to NUM_SLOTS).
        for (int slot = 1; slot <= NUM_SLOTS; slot++) {
            // Try each available classroom (1 to NUM_ROOMS).
            for (int room = 1; room <= NUM_ROOMS; room++) {
                // Proceed only if all scheduling constraints are satisfied.
                if (isValidAssignment(courseIdx, slot, room, assignedSlot, assignedRoom)) {
                    // Record tentative assignment.
                    assignedSlot[courseIdx] = slot;
                    assignedRoom[courseIdx] = room;

                    // Recurse to schedule the next course.
                    if (searchTimetable(courseIdx + 1, assignedSlot, assignedRoom)) {
                        return true;
                    }

                    // Undo assignment if this branch does not lead to a full timetable.
                    assignedSlot[courseIdx] = -1;
                    assignedRoom[courseIdx] = -1;
                }
            }
        }

        // No (slot, room) pair worked for this course; backtrack to previous course.
        return false;
    }

    int main() {
        // Arrays to store the assigned time slot and classroom for each course.
        vector<int> assignedSlot(NUM_COURSES);
        vector<int> assignedRoom(NUM_COURSES);

        for (int i = 0; i < NUM_COURSES; i++) {
            assignedSlot[i] = -1;
            assignedRoom[i] = -1;
        }

        // Run DFS search starting from course 0 (AI).
        if (searchTimetable(0, assignedSlot, assignedRoom)) {
            cout << "Valid College Timetable Generated:" << endl;
            cout << "Course\t| Faculty\t| Student Group\t| Time Slot\t| Classroom" << endl;
            cout << "--------------------------------------------------------------------" << endl;
            for (int i = 0; i < NUM_COURSES; i++) {
                cout << courses[i] << "\t| " << faculty[i] << "\t| " << groups[i]
                        << "\t| Slot " << assignedSlot[i] << "\t| Room " << assignedRoom[i] << endl;
            }
        } else {
            cout << "No valid timetable could be generated." << endl;
        }
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let N be the number of courses (5), S be the number of time slots (4),
 * and R be the number of classrooms (3). Let B = S * R = 12 choices per course.
 *
 * 1. Best-case Time Complexity: O(N^2) (constant O(1) for fixed N=5, S=4, R=3)
 *    Explanation: If the first valid (slot, room) choice at every course leads
 *    directly to a solution without backtracking, DFS visits N states and
 *    checks up to i previous courses at step i, taking O(N^2) time.
 *
 * 2. Average-case Time Complexity: O(B^N) (heavily pruned in practice)
 *    Explanation: Constraint checking (`isValidAssignment`) prunes conflicting
 *    assignments immediately before recursing, so far fewer than B^N states
 *    are explored on average.
 *
 * 3. Worst-case Time Complexity: O(N * (S * R)^N)
 *    Explanation: In the worst case, each of the N courses has up to (S * R)
 *    candidate (slot, room) pairs, and each constraint check takes O(N) time.
 *
 * 4. Space Complexity: O(N) (constant O(1) for fixed N = 5)
 *    Explanation: We store `assignedSlot[]` and `assignedRoom[]` of size N,
 *    and the DFS recursion call stack reaches a maximum depth of N.
 * ============================================================================
 */
