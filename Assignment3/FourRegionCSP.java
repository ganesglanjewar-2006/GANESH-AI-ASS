package Assignment3;


import java.util.*;

class CSPResult {
    String method;
    boolean solved;
    int assignments;
    int backtracks;
    double microseconds;
    int[] solution;

    CSPResult() {
        solved = false;
        assignments = 0;
        backtracks = 0;
    }
}

public class FourRegionCSP {

    private final String[] vars = {"A", "B", "C", "D"};
    private final String[] colors = {"Red", "Green", "Blue"};

    // Constraints: A!=B, A!=C, B!=C, B!=D, C!=D
    private final int[][] adj = {
        {1, 2},
        {0, 2, 3},
        {0, 1, 3},
        {1, 2}
    };

    private int numColors = 3;
    private boolean extraEdgeAD = false;

    private boolean isConsistent(int var, int color, int[] assign) {
        for (int nb : adj[var]) {
            if (assign[nb] == color) {
                return false;
            }
        }

        if (extraEdgeAD &&
            ((var == 0 && assign[3] == color) ||
             (var == 3 && assign[0] == color))) {
            return false;
        }

        return true;
    }

    private int pickVar(int[] assign, boolean[][] dom, boolean useMRV) {

        // Default variable ordering: A, B, C, D
        if (!useMRV) {
            for (int i = 0; i < 4; i++) {
                if (assign[i] == -1) {
                    return i;
                }
            }
            return -1;
        }

        // Minimum Remaining Values heuristic
        int best = -1;
        int bestCount = Integer.MAX_VALUE;

        for (int i = 0; i < 4; i++) {
            if (assign[i] != -1) {
                continue;
            }

            int count = 0;

            for (int c = 0; c < numColors; c++) {
                if (dom[i][c]) {
                    count++;
                }
            }

            if (count < bestCount) {
                bestCount = count;
                best = i;
            }
        }

        return best;
    }

    private boolean backtrack(
        int[] assign,
        boolean[][] dom,
        boolean useFC,
        boolean useMRV,
        CSPResult result,
        boolean trace
    ) {

        int var = pickVar(assign, dom, useMRV);

        // All variables are assigned
        if (var == -1) {
            return true;
        }

        for (int c = 0; c < numColors; c++) {

            if (useFC && !dom[var][c]) {
                continue;
            }

            if (!isConsistent(var, c, assign)) {
                continue;
            }

            assign[var] = c;
            result.assignments++;

            if (trace) {
                System.out.println(
                    "  Assign " + vars[var] + " = " + colors[c]
                );
            }

            // Save domains before forward checking
            boolean[][] saved = copyDomains(dom);

            boolean ok = true;

            if (useFC) {

                // Remove assigned color from neighboring domains
                for (int nb : adj[var]) {

                    if (assign[nb] == -1 && dom[nb][c]) {

                        dom[nb][c] = false;

                        if (countDomain(dom[nb]) == 0) {
                            ok = false;

                            if (trace) {
                                System.out.println(
                                    "    [FC Wipeout] " + vars[nb] +
                                    " has 0 colors left!"
                                );
                            }

                            break;
                        }
                    }
                }

                // Handle additional A != D constraint
                if (ok && extraEdgeAD && (var == 0 || var == 3)) {

                    int other = (var == 0) ? 3 : 0;

                    if (assign[other] == -1 && dom[other][c]) {

                        dom[other][c] = false;

                        if (countDomain(dom[other]) == 0) {
                            ok = false;

                            if (trace) {
                                System.out.println(
                                    "    [FC Wipeout] " + vars[other] +
                                    " has 0 colors left!"
                                );
                            }
                        }
                    }
                }
            }

            if (ok && backtrack(
                assign, dom, useFC, useMRV, result, trace
            )) {
                return true;
            }

            if (trace) {
                System.out.println(
                    "  [Backtrack] Undo " + vars[var] +
                    " = " + colors[c]
                );
            }

            // Restore domains and undo assignment
            dom = copyInto(dom, saved);
            assign[var] = -1;
            result.backtracks++;
        }

        return false;
    }

    private int countDomain(boolean[] domain) {
        int count = 0;

        for (int c = 0; c < numColors; c++) {
            if (domain[c]) {
                count++;
            }
        }

        return count;
    }

    private boolean[][] copyDomains(boolean[][] original) {
        boolean[][] copy = new boolean[4][3];

        for (int i = 0; i < 4; i++) {
            copy[i] = original[i].clone();
        }

        return copy;
    }

    private boolean[][] copyInto(
        boolean[][] original,
        boolean[][] saved
    ) {
        for (int i = 0; i < 4; i++) {
            System.arraycopy(saved[i], 0, original[i], 0, 3);
        }

        return original;
    }

    public void showFormulation() {

        System.out.println(
            "\n=== CSP FORMULATION (4-REGION MAP COLORING) ==="
        );

        System.out.println("Variables (X) : A, B, C, D");

        System.out.print("Domains (D)   : {");

        for (int i = 0; i < numColors; i++) {
            System.out.print(colors[i]);

            if (i + 1 < numColors) {
                System.out.print(", ");
            }
        }

        System.out.println("}");

        System.out.print(
            "Constraints   : A != B, A != C, B != C, B != D, C != D"
        );

        if (extraEdgeAD) {
            System.out.print(", A != D (K4 Clique!)");
        }

        System.out.println("\nAdjacency List:");

        for (int i = 0; i < 4; i++) {

            System.out.print("  " + vars[i] + " -> ");

            for (int j = 0; j < adj[i].length; j++) {
                System.out.print(vars[adj[i][j]]);

                if (j + 1 < adj[i].length) {
                    System.out.print(", ");
                }
            }

            if (extraEdgeAD && (i == 0 || i == 3)) {
                System.out.print(i == 0 ? ", D" : ", A");
            }

            System.out.println();
        }
    }

    public CSPResult solve(
        boolean useFC,
        boolean useMRV,
        boolean trace
    ) {

        long startTime = System.nanoTime();

        CSPResult result = new CSPResult();

        if (!useFC && !useMRV) {
            result.method = "Plain Backtracking";
        } else if (useFC && !useMRV) {
            result.method = "Backtracking + FC";
        } else {
            result.method = "Backtracking + FC + MRV";
        }

        if (trace) {
            System.out.println(
                "\n--- Running " + result.method + " ---"
            );
        }

        int[] assign = {-1, -1, -1, -1};

        boolean[][] dom = new boolean[4][3];

        for (int i = 0; i < 4; i++) {
            Arrays.fill(dom[i], true);
        }

        result.solved = backtrack(
            assign, dom, useFC, useMRV, result, trace
        );

        result.solution = assign.clone();

        result.microseconds =
            (System.nanoTime() - startTime) / 1000.0;

        return result;
    }

    public void printResult(CSPResult result) {

        System.out.println(
            "\nGoal Status : " +
            (result.solved
                ? "GOAL REACHED (Valid CSP Solution)"
                : "GOAL MISSED (No valid solution exists!)")
        );

        if (result.solved) {

            System.out.println("Valid CSP Solution:");

            for (int i = 0; i < 4; i++) {
                System.out.println(
                    "  " + vars[i] + " : " +
                    colors[result.solution[i]]
                );
            }
        }

        System.out.printf(
            "Assignments : %d | Backtracks: %d | Time: %.2f us%n",
            result.assignments,
            result.backtracks,
            result.microseconds
        );
    }

    public void compareAll() {

        List<CSPResult> list = Arrays.asList(
            solve(false, false, false),
            solve(true, false, false),
            solve(true, true, false)
        );

        System.out.println(
            "\n================ CSP METHOD COMPARISON ================"
        );

        System.out.printf(
            "%-25s %-15s %-13s %-12s %s%n",
            "Method", "Goal Status", "Assignments",
            "Backtracks", "Time(us)"
        );

        System.out.println("-".repeat(73));

        for (CSPResult r : list) {

            System.out.printf(
                "%-25s %-15s %-13d %-12d %.2f%n",
                r.method,
                r.solved ? "REACHED" : "MISSED",
                r.assignments,
                r.backtracks,
                r.microseconds
            );
        }

        System.out.println("-".repeat(73));

        System.out.println(
            "VERDICT: Backtracking + Forward Checking + MRV " +
            "is generally more efficient!"
        );

        System.out.println(
            "FC detects domain wipeouts early, while MRV " +
            "selects the most constrained variable."
        );
    }

    public void toggleGoalMissedTest(Scanner sc) {

        System.out.println("\n--- TEST GOAL MISSED SCENARIOS ---");

        System.out.println(
            "1. Use 2 Colors {Red, Green} (Fails on A-B-C triangle)"
        );

        System.out.println(
            "2. Toggle extra constraint A != D " +
            "(Makes K4 with 3 colors -> Fails!)"
        );

        System.out.println(
            "3. Reset Default (3 Colors, Standard 5 Constraints)"
        );

        System.out.print("Choice: ");

        int choice = readInt(sc);

        switch (choice) {

            case 1:
                numColors = 2;
                System.out.println("  -> Set to 2 colors (UNSAT).");
                break;

            case 2:
                extraEdgeAD = !extraEdgeAD;

                System.out.println(
                    "  -> Constraint A!=D is now " +
                    (extraEdgeAD ? "ON (UNSAT)" : "OFF")
                );
                break;

            case 3:
                numColors = 3;
                extraEdgeAD = false;

                System.out.println(
                    "  -> Reset to default 3-color problem."
                );
                break;

            default:
                System.out.println("Invalid choice.");
        }
    }

    private static int readInt(Scanner sc) {

        while (!sc.hasNextInt()) {
            System.out.print("Enter a valid number: ");
            sc.next();
        }

        return sc.nextInt();
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        FourRegionCSP csp = new FourRegionCSP();

        while (true) {

            System.out.println(
                "\n=== ASSIGNMENT 3: CSP MAP COLORING IN JAVA ==="
            );

            System.out.println(
                "1. Display CSP Formulation (Variables, Domains, Constraints)"
            );

            System.out.println(
                "2. Run Plain Backtracking (with Step Trace)"
            );

            System.out.println(
                "3. Run Backtracking + Forward Checking (with Trace)"
            );

            System.out.println(
                "4. Run Backtracking + Forward Checking + MRV (with Trace)"
            );

            System.out.println(
                "5. Compare All 3 & Which Search is Better"
            );

            System.out.println(
                "6. Test Goal Missed Scenarios (2 Colors / Extra Constraint A!=D)"
            );

            System.out.println("0. Exit");
            System.out.print("Choice: ");

            int choice = readInt(sc);

            if (choice == 0) {
                System.out.println("Program terminated.");
                break;
            }

            switch (choice) {

                case 1:
                    csp.showFormulation();
                    break;

                case 2:
                    csp.printResult(
                        csp.solve(false, false, true)
                    );
                    break;

                case 3:
                    csp.printResult(
                        csp.solve(true, false, true)
                    );
                    break;

                case 4:
                    csp.printResult(
                        csp.solve(true, true, true)
                    );
                    break;

                case 5:
                    csp.compareAll();
                    break;

                case 6:
                    csp.toggleGoalMissedTest(sc);
                    break;

                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }

        sc.close();
    }
}
