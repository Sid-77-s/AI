/*
 * ============================================================================
 * AI Practical 21: Student Project Group Allocation using CSP
 * ============================================================================
 * Problem Statement:
 *   A university needs to form student project groups based on students'
 *   skills and project requirements. Each project requires specific skills,
 *   and students can participate in only one project.
 *
 * CSP Formulation:
 *   - Variables: 3 Projects (P1: WebApp, P2: AIModel, P3: CloudInfra).
 *   - Domains  : Pairs of students (each project gets a 2-student group).
 *   - Constraints:
 *       1. Combined skills of the student pair must cover the project's
 *          required skills.
 *       2. No student can be assigned to more than one project.
 *
 * Sample Output:
 *   Valid Project Allocation:
 *   Project 1 (WebApp)     -> Student 1 & Student 2
 *   Project 2 (AIModel)    -> Student 3 & Student 4
 *   Project 3 (CloudInfra) -> Student 5 & Student 6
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


    const int NUM_PROJECTS = 3;
    const int NUM_STUDENTS = 6;

    // Skills bitmask / flags: 0=Web, 1=AI, 2=Cloud, 3=Database
    vector<string> projectNames = { "P1 (WebApp)", "P2 (AIModel)", "P3 (CloudInfra)" };
    vector<vector<bool>> projectReqSkills = {
        { true,  false, false, true  }, // P1 requires Web + Database
        { false, true,  false, true  }, // P2 requires AI + Database
        { false, false, true,  false }  // P3 requires Cloud
    };

    vector<string> studentNames = { "Alice", "Bob", "Charlie", "Diana", "Evan", "Fiona" };
    vector<vector<bool>> studentSkills = {
        { true,  false, false, false }, // Alice: Web
        { false, false, false, true  }, // Bob: Database
        { false, true,  false, false }, // Charlie: AI
        { false, false, false, true  }, // Diana: Database
        { false, false, true,  false }, // Evan: Cloud
        { true,  true,  false, false }  // Fiona: Web, AI
    };

    // Checks if students s1 and s2 together satisfy all skills required by `proj`.
    bool pairCoversSkills(int proj, int s1, int s2) {
        for (int sk = 0; sk < 4; sk++) {
            if (projectReqSkills[proj][sk]) {
                if (!studentSkills[s1][sk] && !studentSkills[s2][sk]) {
                    return false;
                }
            }
        }
        return true;
    }

    // Backtracking CSP solver for project-to-student-group allocation.
    bool solveAllocation(int proj, vector<bool>& studentUsed, vector<int>& groupS1, vector<int>& groupS2) {
        if (proj == NUM_PROJECTS) {
            return true;
        }

        // Try all pairs of unused students (s1, s2) as the domain for project `proj`.
        for (int s1 = 0; s1 < NUM_STUDENTS; s1++) {
            if (studentUsed[s1]) continue;

            for (int s2 = s1 + 1; s2 < NUM_STUDENTS; s2++) {
                if (studentUsed[s2]) continue;

                // Constraint 1: Combined skills must satisfy project requirements.
                if (pairCoversSkills(proj, s1, s2)) {
                    studentUsed[s1] = true;
                    studentUsed[s2] = true;
                    groupS1[proj] = s1;
                    groupS2[proj] = s2;

                    if (solveAllocation(proj + 1, studentUsed, groupS1, groupS2)) {
                        return true;
                    }

                    // Backtrack
                    studentUsed[s1] = false;
                    studentUsed[s2] = false;
                }
            }
        }
        return false;
    }

    int main() {
        vector<bool> studentUsed(NUM_STUDENTS);
        vector<int> groupS1(NUM_PROJECTS);
        vector<int> groupS2(NUM_PROJECTS);

        cout << "=== Student Project Group Allocation (CSP) ===" << endl;
        if (solveAllocation(0, studentUsed, groupS1, groupS2)) {
            cout << "Valid Project Allocation Found:" << endl;
            for (int p = 0; p < NUM_PROJECTS; p++) {
                cout << "  " << projectNames[p] << " -> "
                        << studentNames[groupS1[p]] << " & " << studentNames[groupS2[p]] << endl;
            }
        } else {
            cout << "No valid project allocation satisfies all skill constraints." << endl;
        }
    }


/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let P = number of projects (3) and S = number of students (6).
 * Each project chooses from at most D = S*(S-1)/2 pairs.
 *
 * 1. Best-case Time Complexity: O(P * S^2) (constant O(1) for fixed P=3, S=6)
 *    Explanation: If the first valid pair for each project leads to a solution,
 *    we scan at most S^2 pairs per project.
 *
 * 2. Average-case Time Complexity: O(D^P) (pruned by skill & uniqueness checks)
 *    Explanation: Pairs that fail `pairCoversSkills` or reuse students are
 *    pruned immediately.
 *
 * 3. Worst-case Time Complexity: O((S^2)^P)
 *    Explanation: In the worst case, all valid student pairs across P projects
 *    are explored.
 *
 * 4. Space Complexity: O(P + S)
 *    Explanation: `studentUsed[]`, `groupS1[]`, `groupS2[]`, and recursion
 *    stack depth take O(P + S) space.
 * ============================================================================
 */
