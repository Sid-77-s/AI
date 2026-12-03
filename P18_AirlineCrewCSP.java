/*
 * ============================================================================
 * AI Practical 18: Airline Crew Assignment using CSP
 * ============================================================================
 * Problem Statement:
 *   An airline needs to assign pilots and cabin crew combinations to flights.
 *   Each crew member has specific qualifications, availability, and duty-hour
 *   restrictions.
 *   CSP Formulation:
 *     - Variables: Flights (F1, F2, F3, F4)
 *     - Domains  : Eligible crew combinations (Crew A, Crew B, Crew C)
 *     - Constraints:
 *         1. Crew must be qualified for the aircraft/flight type.
 *         2. Same crew cannot be assigned to overlapping flights.
 *         3. Total duty hours assigned to a crew must not exceed max duty limit.
 *
 * Sample Output:
 *   Valid Airline Crew Assignment:
 *   F1 (Domestic, 08:00-10:00, 2h) -> Crew A
 *   ...
 * ============================================================================
 */

public class P18_AirlineCrewCSP {

    static final int NUM_FLIGHTS = 4;
    static final int NUM_CREWS = 3;

    // Flight details: { startHour, endHour, durationHours, requiresInternationalQual (1/0) }
    static String[] flightNames = { "F1 (DEL-BOM)", "F2 (DEL-DXB)", "F3 (BOM-BLR)", "F4 (BLR-SIN)" };
    static int[] startHour = { 8,  9, 11, 14 };
    static int[] endHour   = { 10, 13, 13, 18 };
    static int[] duration  = { 2,  4,  2,  4 };
    static boolean[] intlRequired = { false, true, false, true };

    // Crew details
    static String[] crewNames = { "Crew A", "Crew B", "Crew C" };
    static boolean[] intlQualified = { false, true, true };
    static int[] maxDutyHours = { 6, 6, 8 };

    // Checks if two flights overlap in time.
    public static boolean flightsOverlap(int f1, int f2) {
        return startHour[f1] < endHour[f2] && startHour[f2] < endHour[f1];
    }

    // Checks qualification, non-overlap, and duty-hour constraints for assigning `crewIdx` to `flightIdx`.
    public static boolean isValid(int flightIdx, int crewIdx, int[] assignedCrew) {
        // Constraint 1: Qualification check.
        if (intlRequired[flightIdx] && !intlQualified[crewIdx]) {
            return false;
        }

        // Constraint 2 & 3: Check overlap and accumulate duty hours for this crew.
        int totalHours = duration[flightIdx];
        for (int prev = 0; prev < flightIdx; prev++) {
            if (assignedCrew[prev] == crewIdx) {
                if (flightsOverlap(prev, flightIdx)) {
                    return false; // Same crew cannot fly two overlapping flights
                }
                totalHours += duration[prev];
            }
        }

        if (totalHours > maxDutyHours[crewIdx]) {
            return false; // Exceeds duty-hour limit
        }

        return true;
    }

    // Backtracking CSP solver for airline crew assignment.
    public static boolean solveCrewCSP(int flightIdx, int[] assignedCrew) {
        if (flightIdx == NUM_FLIGHTS) {
            return true;
        }

        for (int c = 0; c < NUM_CREWS; c++) {
            if (isValid(flightIdx, c, assignedCrew)) {
                assignedCrew[flightIdx] = c;
                if (solveCrewCSP(flightIdx + 1, assignedCrew)) {
                    return true;
                }
                assignedCrew[flightIdx] = -1; // Backtrack
            }
        }
        return false;
    }

    public static void main(String[] args) {
        int[] assignedCrew = new int[NUM_FLIGHTS];
        for (int i = 0; i < NUM_FLIGHTS; i++) {
            assignedCrew[i] = -1;
        }

        System.out.println("=== Airline Crew Assignment (CSP) ===");
        if (solveCrewCSP(0, assignedCrew)) {
            System.out.println("Valid Crew Assignment Found:");
            for (int f = 0; f < NUM_FLIGHTS; f++) {
                System.out.println("  " + flightNames[f] + " [" + startHour[f] + ":00-" + endHour[f]
                        + ":00, " + duration[f] + "h] -> " + crewNames[assignedCrew[f]]);
            }
        } else {
            System.out.println("No valid crew assignment satisfies all constraints.");
        }
    }
}

/*
 * ============================================================================
 * Time and Space Complexity Analysis
 * ============================================================================
 * Let F = number of flights (4) and C = number of crew combinations (3).
 *
 * 1. Best-case Time Complexity: O(F^2) (constant O(1) for fixed F=4, C=3)
 *    Explanation: If each flight matches the first eligible crew without
 *    backtracking, F flights perform at most O(F) overlap/duty checks each.
 *
 * 2. Average-case Time Complexity: O(C^F) (pruned by qualification & overlap)
 *    Explanation: Ineligible or overlapping crews are pruned before recursing.
 *
 * 3. Worst-case Time Complexity: O(F * C^F)
 *    Explanation: Backtracking explores up to C^F assignments, each taking
 *    O(F) time to check overlaps and duty hours.
 *
 * 4. Space Complexity: O(F + C)
 *    Explanation: Flight/crew arrays take O(F + C) space, and `assignedCrew[]`
 *    plus recursion stack depth take O(F) space.
 * ============================================================================
 */
