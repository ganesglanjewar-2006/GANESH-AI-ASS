package Assignment2.Problem_6_Tabu_Search_TSP;


import java.util.*;

public class TSPSolver {

    private final String[] cities = {
        "Pune", "Mumbai", "Nashik",
        "Shirdi", "Satara", "Kolhapur"
    };

    private final int[][] dist = {
        {  0, 377, 107,  62, 190, 175 },
        {377,   0, 164, 121, 102, 396 },
        {107, 164,   0, 329,  94, 352 },
        { 62, 121, 329,   0, 266,  66 },
        {190, 102,  94, 266,   0,  65 },
        {175, 396, 352,  66,  65,   0 }
    };

    private final int[] initTour = {0, 1, 2, 3, 4, 5};

    private int optCost = Integer.MAX_VALUE;
    private int[] optTour;

    static class Result {
        int[] tour;
        int cost;

        Result(int[] tour, int cost) {
            this.tour = tour.clone();
            this.cost = cost;
        }
    }

    // Constructor: calculate exact global optimum
    public TSPSolver() {
        int[] p = {0, 1, 2, 3, 4, 5};
        calculateOptimal(p, 1);
    }

    // Generate permutations while keeping Pune fixed
    private void calculateOptimal(int[] p, int index) {

        if (index == p.length) {

            int cost = tourCost(p);

            if (cost < optCost) {
                optCost = cost;
                optTour = p.clone();
            }

            return;
        }

        for (int i = index; i < p.length; i++) {

            swap(p, index, i);
            calculateOptimal(p, index + 1);
            swap(p, index, i);
        }
    }

    // Calculate complete tour distance
    public int tourCost(int[] tour) {

        int sum = 0;

        for (int i = 0; i < tour.length; i++) {
            int next = (i + 1) % tour.length;
            sum += dist[tour[i]][tour[next]];
        }

        return sum;
    }

    private void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    // Display tour
    public void printTour(int[] tour) {

        for (int city : tour) {
            System.out.print(cities[city] + " -> ");
        }

        System.out.println(cities[tour[0]]);
    }

    // Display problem and distance matrix
    public void showProblem() {

        System.out.println("\n=== 6-CITY TSP DISTANCE MATRIX (km) ===");

        System.out.printf("%-12s", "City");

        for (String city : cities) {
            System.out.printf("%-10s", city);
        }

        System.out.println();
        System.out.println("-".repeat(72));

        for (int i = 0; i < cities.length; i++) {

            System.out.printf("%-12s", cities[i]);

            for (int j = 0; j < cities.length; j++) {
                System.out.printf("%-10d", dist[i][j]);
            }

            System.out.println();
        }

        System.out.print("\nInitial Tour : ");
        printTour(initTour);
        System.out.println("Initial Cost : " + tourCost(initTour) + " km");

        System.out.print("\nGlobal Opt.  : ");
        printTour(optTour);
        System.out.println("Optimal Cost : " + optCost + " km");
    }

    // Steepest-Ascent Hill Climbing
    public Result runHillClimbing(boolean verbose) {

        long t0 = System.nanoTime();

        int[] current = initTour.clone();
        int currentCost = tourCost(current);
        int iterations = 0;

        if (verbose) {
            System.out.println("\n--- Steepest-Ascent Hill Climbing ---");
            System.out.println("Iter 0: " + currentCost + " km");
        }

        while (true) {

            int bestCost = currentCost;
            int bestI = -1;
            int bestJ = -1;

            // Generate all swap neighbours
            for (int i = 1; i < 6; i++) {

                for (int j = i + 1; j < 6; j++) {

                    int[] next = current.clone();
                    swap(next, i, j);

                    int nextCost = tourCost(next);

                    if (nextCost < bestCost) {
                        bestCost = nextCost;
                        bestI = i;
                        bestJ = j;
                    }
                }
            }

            // No better neighbour: local optimum reached
            if (bestI == -1) {
                break;
            }

            String city1 = cities[current[bestI]];
            String city2 = cities[current[bestJ]];

            swap(current, bestI, bestJ);
            currentCost = bestCost;
            iterations++;

            if (verbose) {
                System.out.println(
                    "Iter " + iterations +
                    " (swap " + city1 + "," + city2 + "): " +
                    currentCost + " km"
                );
            }
        }

        double us = (System.nanoTime() - t0) / 1000.0;

        if (verbose) {

            System.out.print("Final Tour  : ");
            printTour(current);

            System.out.println("Final Cost  : " + currentCost + " km");

            System.out.println(
                "Goal Status : " +
                (currentCost == optCost
                    ? "OPTIMAL REACHED!"
                    : "MISSED OPTIMAL (Stuck at Local Optimum!)")
            );

            System.out.printf("Time        : %.2f us%n", us);
        }

        return new Result(current, currentCost);
    }

    // Check whether a city pair is tabu
    private boolean isTabu(
        Deque<int[]> tabu, int u, int v
    ) {

        if (u > v) {
            int temp = u;
            u = v;
            v = temp;
        }

        for (int[] pair : tabu) {

            if (pair[0] == u && pair[1] == v) {
                return true;
            }
        }

        return false;
    }

    // Tabu Search
    public Result runTabuSearch(
        int tenure, int maxIter, boolean verbose
    ) {

        long t0 = System.nanoTime();

        int[] current = initTour.clone();
        int[] best = initTour.clone();

        int currentCost = tourCost(current);
        int bestCost = currentCost;

        Deque<int[]> tabu = new ArrayDeque<>();

        if (verbose) {
            System.out.println(
                "\n--- Tabu Search (Tenure=" +
                tenure + ", MaxIter=" + maxIter + ") ---"
            );
        }

        for (int iteration = 1; iteration <= maxIter; iteration++) {

            int candidateCost = Integer.MAX_VALUE;
            int bestI = -1;
            int bestJ = -1;
            boolean aspiration = false;

            // Search all neighbouring tours
            for (int i = 1; i < 6; i++) {

                for (int j = i + 1; j < 6; j++) {

                    int[] next = current.clone();
                    swap(next, i, j);

                    int nextCost = tourCost(next);

                    int u = Math.min(current[i], current[j]);
                    int v = Math.max(current[i], current[j]);

                    boolean tab = isTabu(tabu, u, v);

                    // Aspiration: permit tabu move if it beats global best
                    if ((!tab || nextCost < bestCost)
                        && nextCost < candidateCost) {

                        candidateCost = nextCost;
                        bestI = i;
                        bestJ = j;
                        aspiration = tab;
                    }
                }
            }

            if (bestI == -1) {
                break;
            }

            int u = Math.min(current[bestI], current[bestJ]);
            int v = Math.max(current[bestI], current[bestJ]);

            swap(current, bestI, bestJ);
            currentCost = candidateCost;

            tabu.addLast(new int[]{u, v});

            if (tabu.size() > tenure) {
                tabu.removeFirst();
            }

            if (currentCost < bestCost) {
                bestCost = currentCost;
                best = current.clone();
            }

            if (verbose) {

                System.out.printf(
                    "Iter %-2d | Move: (%s,%s) %s| Cur=%d Best=%d | Tabu={",
                    iteration,
                    cities[u],
                    cities[v],
                    aspiration ? "[ASP] " : "      ",
                    currentCost,
                    bestCost
                );

                int count = 0;

                for (int[] pair : tabu) {

                    System.out.print(
                        "(" +
                        cities[pair[0]].substring(0, 3) +
                        "-" +
                        cities[pair[1]].substring(0, 3) +
                        ")"
                    );

                    if (++count < tabu.size()) {
                        System.out.print(",");
                    }
                }

                System.out.println("}");
            }
        }

        double us = (System.nanoTime() - t0) / 1000.0;

        if (verbose) {

            System.out.print("Best Tour   : ");
            printTour(best);

            System.out.println("Best Cost   : " + bestCost + " km");

            System.out.println(
                "Goal Status : " +
                (bestCost == optCost
                    ? "OPTIMAL REACHED!"
                    : "SUBOPTIMAL (Budget exhausted)")
            );

            System.out.printf("Time        : %.2f us%n", us);
        }

        return new Result(best, bestCost);
    }

    // Compare both algorithms
    public void compare() {

        Result hc = runHillClimbing(false);
        Result tabu = runTabuSearch(3, 12, false);

        System.out.println(
            "\n================ TSP COMPARISON (6 CITIES) ================"
        );

        System.out.printf(
            "%-22s %-12s %-14s %s%n",
            "Algorithm", "Best Cost", "Global Opt", "Goal Status"
        );

        System.out.println("-".repeat(68));

        System.out.printf(
            "%-22s %-12d %-14d %s%n",
            "Hill Climbing",
            hc.cost,
            optCost,
            hc.cost == optCost ? "REACHED OPTIMAL" : "MISSED (Local Opt)"
        );

        System.out.printf(
            "%-22s %-12d %-14d %s%n",
            "Tabu Search (T=3)",
            tabu.cost,
            optCost,
            tabu.cost == optCost ? "REACHED OPTIMAL" : "MISSED"
        );

        System.out.println("-".repeat(68));

        System.out.println("VERDICT:");

        if (tabu.cost < hc.cost) {
            System.out.println(
                "Tabu Search found a better solution than Hill Climbing."
            );
        } else if (tabu.cost == hc.cost) {
            System.out.println(
                "Both algorithms found the same best tour cost."
            );
        } else {
            System.out.println(
                "Hill Climbing found a better solution in this run."
            );
        }

        System.out.println(
            "Tabu Search uses short-term memory and aspiration " +
            "to explore solutions beyond local optima."
        );
    }

    // Main menu
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        TSPSolver tsp = new TSPSolver();

        while (true) {

            System.out.println(
                "\n=== PROBLEM 6: TABU SEARCH 6-CITY TSP (MENU) ==="
            );

            System.out.println(
                "1. Display Distance Matrix & Initial/Optimal Tour"
            );
            System.out.println("2. Run Hill Climbing (Baseline)");
            System.out.println(
                "3. Run Tabu Search (Tenure=3, MaxIter=12)"
            );
            System.out.println(
                "4. Compare Tabu vs Hill Climbing & Which is Better"
            );
            System.out.println(
                "5. Test Custom Tabu Tenure / Small Budget (Goal Missed Test)"
            );
            System.out.println("0. Exit");

            System.out.print("Choice: ");

            if (!sc.hasNextInt()) {
                System.out.println("Invalid input! Enter a number.");
                sc.nextLine();
                continue;
            }

            int choice = sc.nextInt();

            if (choice == 0) {
                System.out.println("Program exited.");
                break;
            }

            switch (choice) {

                case 1:
                    tsp.showProblem();
                    break;

                case 2:
                    tsp.runHillClimbing(true);
                    break;

                case 3:
                    tsp.runTabuSearch(3, 12, true);
                    break;

                case 4:
                    tsp.compare();
                    break;

                case 5:

                    System.out.print(
                        "Enter Tabu Tenure (e.g. 2) and " +
                        "Max Iterations (e.g. 2): "
                    );

                    if (sc.hasNextInt()) {

                        int tenure = sc.nextInt();

                        if (sc.hasNextInt()) {

                            int iterations = sc.nextInt();

                            if (tenure < 0 || iterations < 0) {
                                System.out.println(
                                    "Tenure and iterations cannot be negative."
                                );
                            } else {
                                tsp.runTabuSearch(
                                    tenure, iterations, true
                                );
                            }

                        } else {
                            System.out.println("Invalid iteration value.");
                            sc.nextLine();
                        }

                    } else {
                        System.out.println("Invalid tenure value.");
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
