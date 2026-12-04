package Assignment2.Problem_7_CSP_Map_Coloring;


import java.util.*;

public class MapColoringCSP {

    private final String[] regions = {
        "North", "South", "East", "Central",
        "Coastal", "Highland", "West"
    };

    private final int[][] adj = {
        {3, 6},
        {4, 6},
        {5},
        {0, 4, 5, 6},
        {1, 3, 5},
        {2, 3, 4},
        {0, 1, 3}
    };

    private final String[] colors = {
        "Red", "Green", "Blue", "Yellow"
    };

    private int numColors = 3;

    static class CSPStats {
        String method;
        boolean solved = false;
        int assignments = 0;
        int backtracks = 0;
        double us = 0;
        int[] sol;

        CSPStats(String method) {
            this.method = method;
        }
    }

    // Check whether assigning a color violates a constraint
    private boolean isConsistent(
        int var, int col, int[] assign
    ) {

        for (int nb : adj[var]) {
            if (assign[nb] == col) {
                return false;
            }
        }

        return true;
    }

    // Select next variable using normal order or MRV
    private int pickVar(
        int[] assign,
        boolean[][] dom,
        boolean useMRV
    ) {

        if (!useMRV) {

            for (int i = 0; i < regions.length; i++) {
                if (assign[i] == -1) {
                    return i;
                }
            }

            return -1;
        }

        int best = -1;
        int bestDom = Integer.MAX_VALUE;

        for (int i = 0; i < regions.length; i++) {

            if (assign[i] != -1) {
                continue;
            }

            int count = 0;

            for (int c = 0; c < numColors; c++) {
                if (dom[i][c]) {
                    count++;
                }
            }

            if (count < bestDom) {
                bestDom = count;
                best = i;
            }
        }

        return best;
    }

    // Backtracking algorithm with optional Forward Checking and MRV
    private boolean backtrack(
        int[] assign,
        boolean[][] dom,
        boolean useFC,
        boolean useMRV,
        CSPStats st
    ) {

        int var = pickVar(assign, dom, useMRV);

        // All variables assigned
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
            st.assignments++;

            boolean[][] savedDom = null;
            boolean ok = true;

            // Forward Checking
            if (useFC) {

                savedDom = new boolean[dom.length][];

                for (int i = 0; i < dom.length; i++) {
                    savedDom[i] = dom[i].clone();
                }

                for (int nb : adj[var]) {

                    if (assign[nb] == -1 && dom[nb][c]) {

                        dom[nb][c] = false;

                        int remaining = 0;

                        for (int color = 0; color < numColors; color++) {
                            if (dom[nb][color]) {
                                remaining++;
                            }
                        }

                        // Domain wipeout
                        if (remaining == 0) {
                            ok = false;
                            break;
                        }
                    }
                }
            }

            if (ok && backtrack(
                assign, dom, useFC, useMRV, st
            )) {
                return true;
            }

            // Restore domains
            if (useFC) {

                for (int i = 0; i < dom.length; i++) {
                    dom[i] = savedDom[i].clone();
                }
            }

            assign[var] = -1;
            st.backtracks++;
        }

        return false;
    }

    // Change number of available colors
    public void setNumColors(int k) {

        if (k < 1 || k > 4) {
            System.out.println("Invalid number of colors.");
            return;
        }

        numColors = k;

        System.out.println(
            "-> Domain size set to " + k + " color(s)" +
            (k <= 2
                ? " (Odd triangle present -> UNSATISFIABLE test!)"
                : " (Satisfiable)")
        );
    }

    // Display CSP formulation
    public void showFormulation() {

        System.out.println(
            "\n=== CSP FORMULATION: 7-REGION MAP COLORING ==="
        );

        System.out.print("Variables (X): ");

        for (int i = 0; i < regions.length; i++) {

            System.out.print(regions[i]);

            if (i < regions.length - 1) {
                System.out.print(", ");
            }
        }

        System.out.print("\nDomain (D)   : {");

        for (int i = 0; i < numColors; i++) {

            System.out.print(colors[i]);

            if (i < numColors - 1) {
                System.out.print(", ");
            }
        }

        System.out.println("}");

        System.out.println(
            "Constraints  : Adjacent regions must have different colors (Xi != Xj)"
        );

        System.out.println("\nConstraint Graph Adjacency:");

        for (int i = 0; i < regions.length; i++) {

            System.out.printf("  %-10s -> ", regions[i]);

            for (int j = 0; j < adj[i].length; j++) {

                System.out.print(regions[adj[i][j]]);

                if (j < adj[i].length - 1) {
                    System.out.print(", ");
                }
            }

            System.out.println();
        }
    }

    // Run selected CSP method
    public CSPStats run(boolean useFC, boolean useMRV) {

        long t0 = System.nanoTime();

        String method;

        if (!useFC && !useMRV) {
            method = "Plain Backtracking";
        } else if (useFC && !useMRV) {
            method = "Backtracking + FC";
        } else {
            method = "Backtracking + FC + MRV";
        }

        CSPStats st = new CSPStats(method);

        int n = regions.length;

        int[] assign = new int[n];
        Arrays.fill(assign, -1);

        boolean[][] dom = new boolean[n][4];

        for (int i = 0; i < n; i++) {
            Arrays.fill(dom[i], true);
        }

        st.solved = backtrack(
            assign, dom, useFC, useMRV, st
        );

        st.sol = assign.clone();

        long t1 = System.nanoTime();

        st.us = (t1 - t0) / 1000.0;

        return st;
    }

    // Display algorithm result
    public void printStats(CSPStats st) {

        System.out.println("\n--- " + st.method + " ---");

        System.out.println(
            "Goal Status : " +
            (st.solved
                ? "SOLUTION FOUND (All constraints satisfied)"
                : "GOAL MISSED (No valid coloring exists!)")
        );

        System.out.printf(
            "Assignments : %d | Backtracks: %d | Time: %.2f us%n",
            st.assignments,
            st.backtracks,
            st.us
        );

        if (st.solved) {

            System.out.print("Coloring    : ");

            for (int i = 0; i < regions.length; i++) {

                System.out.print(
                    regions[i] + "=" + colors[st.sol[i]]
                );

                if (i < regions.length - 1) {
                    System.out.print(", ");
                }
            }

            System.out.println();
        }
    }

    // Compare all three methods
    public void compareAll() {

        List<CSPStats> list = Arrays.asList(
            run(false, false),
            run(true, false),
            run(true, true)
        );

        System.out.println(
            "\n================ CSP SOLVER COMPARISON ================"
        );

        System.out.printf(
            "%-25s %-14s %-13s %-12s %s%n",
            "Method",
            "Goal Status",
            "Assignments",
            "Backtracks",
            "Time(us)"
        );

        System.out.println("-".repeat(80));

        for (CSPStats s : list) {

            System.out.printf(
                "%-25s %-14s %-13d %-12d %.2f%n",
                s.method,
                s.solved ? "SOLVED" : "MISSED",
                s.assignments,
                s.backtracks,
                s.us
            );
        }

        System.out.println("-".repeat(80));

        System.out.println("VERDICT:");

        System.out.println(
            "Forward Checking removes invalid values from neighbouring domains."
        );

        System.out.println(
            "MRV selects the unassigned variable with the smallest remaining domain."
        );

        System.out.println(
            "Compare assignments and backtracks to evaluate actual performance."
        );
    }

    // Main menu
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        MapColoringCSP csp = new MapColoringCSP();

        while (true) {

            System.out.println(
                "\n=== PROBLEM 7: CSP MAP COLORING (MENU) ==="
            );

            System.out.println(
                "1. Display CSP Formulation & Constraint Graph"
            );

            System.out.println("2. Run Plain Backtracking");

            System.out.println(
                "3. Run Backtracking + Forward Checking"
            );

            System.out.println(
                "4. Run Backtracking + Forward Checking + MRV"
            );

            System.out.println(
                "5. Compare All 3 & Which is Better"
            );

            System.out.println(
                "6. Toggle Colors (3 Colors SAT vs 2 Colors UNSAT)"
            );

            System.out.println("0. Exit");

            System.out.print("Choice: ");

            if (!sc.hasNextInt()) {
                System.out.println("Invalid input! Enter a number.");
                sc.nextLine();
                continue;
            }

            int ch = sc.nextInt();

            if (ch == 0) {
                System.out.println("Program exited.");
                break;
            }

            switch (ch) {

                case 1:
                    csp.showFormulation();
                    break;

                case 2:
                    csp.printStats(csp.run(false, false));
                    break;

                case 3:
                    csp.printStats(csp.run(true, false));
                    break;

                case 4:
                    csp.printStats(csp.run(true, true));
                    break;

                case 5:
                    csp.compareAll();
                    break;

                case 6:

                    System.out.print(
                        "Enter number of colors (2 for UNSAT, 3 for SAT): "
                    );

                    if (sc.hasNextInt()) {

                        int k = sc.nextInt();

                        if (k >= 2 && k <= 4) {
                            csp.setNumColors(k);
                        } else {
                            System.out.println(
                                "Enter a value between 2 and 4."
                            );
                        }

                    } else {
                        System.out.println("Invalid input.");
                        sc.nextLine();
                    }

                    break;

                default:
                    System.out.println("Invalid choice! Try again.");
            }
        }

        sc.close();
    }
}
