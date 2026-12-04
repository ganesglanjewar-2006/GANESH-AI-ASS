package Assignment2.Problem_4_AStar_Grid_Maze;


import java.util.*;

public class GridMaze {

    private static final int N = 10;
    private static final int INF = 1_000_000_000;

    private final String[] originalGrid = {
        "S..#......",
        ".#.#.####.",
        ".#...#..#.",
        ".###.#.##.",
        ".....#....",
        "####.###.#",
        "....#....#",
        ".##.#.##.#",
        ".#....#..#",
        "....#...G."
    };

    private final int startR = 0;
    private final int startC = 0;
    private final int goalR = 9;
    private final int goalC = 8;

    private boolean blockGoal = false;

    // Search result
    static class Res {
        String name;
        boolean reached = false;
        boolean optimal = false;
        int cost = 0;
        int expanded = 0;
        double us = 0;

        List<int[]> path = new ArrayList<>();
        List<Trace> trace = new ArrayList<>();
    }

    // Priority queue node
    static class Node {
        int r, c, g;
        double f;

        Node(int r, int c, int g, double f) {
            this.r = r;
            this.c = c;
            this.g = g;
            this.f = f;
        }
    }

    // Search trace information
    static class Trace {
        int r, c, g;
        double h, f;

        Trace(int r, int c, int g, double h, double f) {
            this.r = r;
            this.c = c;
            this.g = g;
            this.h = h;
            this.f = f;
        }
    }

    // Algorithm names
    private String algorithmName(int algo) {
        switch (algo) {
            case 0:
                return "BFS (Uninformed)";
            case 1:
                return "Greedy (Manhattan)";
            case 2:
                return "A* (Manhattan)";
            case 3:
                return "A* (Euclidean)";
            default:
                return "Unknown";
        }
    }

    // Calculate heuristic
    private double calcH(int r, int c, int mode) {
        double dr = Math.abs(r - goalR);
        double dc = Math.abs(c - goalC);

        if (mode == 1) {
            return dr + dc; // Manhattan
        }

        if (mode == 2) {
            return Math.sqrt(dr * dr + dc * dc); // Euclidean
        }

        return 0.0;
    }

    // Create a working copy of the grid
    private char[][] getGrid() {
        char[][] grid = new char[N][N];

        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                grid[r][c] = originalGrid[r].charAt(c);
            }
        }

        if (blockGoal) {
            grid[8][8] = '#';
            grid[9][7] = '#';
            grid[9][9] = '#';
        }

        return grid;
    }

    // Toggle goal trap
    public void toggleTrap() {
        blockGoal = !blockGoal;

        System.out.println(
            "  -> Goal entrance is now " +
            (blockGoal ? "BLOCKED (Goal Missed test)" : "OPEN") + "."
        );
    }

    // Display grid with explored cells and final path
    public void printGrid(List<int[]> path, boolean[][] visited) {
        char[][] grid = getGrid();

        if (visited != null) {
            for (int r = 0; r < N; r++) {
                for (int c = 0; c < N; c++) {
                    if (visited[r][c] && grid[r][c] == '.') {
                        grid[r][c] = '+';
                    }
                }
            }
        }

        if (path != null) {
            for (int[] p : path) {
                int r = p[0];
                int c = p[1];

                if (grid[r][c] != 'S' && grid[r][c] != 'G') {
                    grid[r][c] = '*';
                }
            }
        }

        System.out.println("\n   0 1 2 3 4 5 6 7 8 9");

        for (int r = 0; r < N; r++) {
            System.out.print(r + "  ");

            for (int c = 0; c < N; c++) {
                System.out.print(grid[r][c] + " ");
            }

            System.out.println();
        }

        System.out.println(
            "Legend: S=Start, G=Goal, #=Wall, +=Explored, *=Final Path"
        );
    }

    public void printGrid() {
        printGrid(null, null);
    }

    // Run search algorithm
    public Res runSearch(int algo) {

        long t0 = System.nanoTime();

        Res res = new Res();
        res.name = algorithmName(algo);

        char[][] grid = getGrid();

        int[][] dist = new int[N][N];
        boolean[][] closed = new boolean[N][N];

        int[][] parentR = new int[N][N];
        int[][] parentC = new int[N][N];

        for (int r = 0; r < N; r++) {
            Arrays.fill(dist[r], INF);
            Arrays.fill(parentR[r], -1);
            Arrays.fill(parentC[r], -1);
        }

        // 0 = no heuristic, 1 = Manhattan, 2 = Euclidean
        int hMode = (algo == 0) ? 0 : (algo == 3 ? 2 : 1);

        PriorityQueue<Node> pq = new PriorityQueue<>(
            Comparator.comparingDouble((Node n) -> n.f)
                      .thenComparingInt(n -> n.g)
                      .thenComparingInt(n -> n.r)
                      .thenComparingInt(n -> n.c)
        );

        dist[startR][startC] = 0;

        double h0 = calcH(startR, startC, hMode);
        pq.add(new Node(startR, startC, 0, h0));

        int[] dr = {-1, 1, 0, 0};
        int[] dc = {0, 0, -1, 1};

        while (!pq.isEmpty()) {

            Node current = pq.poll();

            int r = current.r;
            int c = current.c;
            int curG = current.g;

            if (closed[r][c]) {
                continue;
            }

            closed[r][c] = true;
            res.expanded++;

            double h = calcH(r, c, hMode);

            res.trace.add(
                new Trace(r, c, curG, h, current.f)
            );

            // Goal reached
            if (r == goalR && c == goalC) {
                res.reached = true;
                res.cost = curG;
                break;
            }

            // Explore four directions
            for (int k = 0; k < 4; k++) {

                int nr = r + dr[k];
                int nc = c + dc[k];

                // Boundary and wall checking
                if (nr < 0 || nr >= N ||
                    nc < 0 || nc >= N ||
                    grid[nr][nc] == '#' ||
                    closed[nr][nc]) {
                    continue;
                }

                int ng = curG + 1;

                if (ng < dist[nr][nc]) {

                    dist[nr][nc] = ng;

                    parentR[nr][nc] = r;
                    parentC[nr][nc] = c;

                    double nh = calcH(nr, nc, hMode);

                    double nf;

                    if (algo == 0) {
                        nf = ng; // BFS
                    } else if (algo == 1) {
                        nf = nh; // Greedy
                    } else {
                        nf = ng + nh; // A*
                    }

                    pq.add(new Node(nr, nc, ng, nf));
                }
            }
        }

        long t1 = System.nanoTime();
        res.us = (t1 - t0) / 1000.0;

        // Reconstruct path
        if (res.reached) {

            int r = goalR;
            int c = goalC;

            while (r != -1 && c != -1) {

                res.path.add(new int[]{r, c});

                if (r == startR && c == startC) {
                    break;
                }

                int pr = parentR[r][c];
                int pc = parentC[r][c];

                r = pr;
                c = pc;
            }

            Collections.reverse(res.path);
        }

        return res;
    }

    // Display one algorithm's result
    public void showResult(int algo, boolean showTable) {

        Res optimalResult = runSearch(0);
        Res result = runSearch(algo);

        result.optimal =
            result.reached &&
            optimalResult.reached &&
            result.cost == optimalResult.cost;

        boolean[][] visited = new boolean[N][N];

        for (Trace t : result.trace) {
            visited[t.r][t.c] = true;
        }

        printGrid(result.path, visited);

        System.out.println("\n--- " + result.name + " ---");

        String status;

        if (!result.reached) {
            status = "GOAL MISSED (Unreachable)";
        } else if (result.optimal) {
            status = "REACHED (OPTIMAL)";
        } else {
            status = "REACHED (SUBOPTIMAL)";
        }

        System.out.println("Goal Status    : " + status);

        if (result.reached) {
            System.out.println("Path Cost      : " + result.cost + " steps");

            System.out.println("Path           : " +
                formatPath(result.path));
        }

        System.out.printf(
            "Nodes Expanded : %d | Time: %.2f us%n",
            result.expanded,
            result.us
        );

        // Display search trace
        if (showTable && !result.trace.isEmpty()) {

            System.out.println("\nSample Explored Nodes (first 10):");

            System.out.printf(
                "%-10s %-8s %-10s %s%n",
                "(r,c)", "g(n)", "h(n)", "f(n)"
            );

            int limit = Math.min(10, result.trace.size());

            for (int i = 0; i < limit; i++) {

                Trace t = result.trace.get(i);

                System.out.printf(
                    "(%d,%d)     %-8d %-10.2f %.2f%n",
                    t.r, t.c, t.g, t.h, t.f
                );
            }
        }
    }

    // Format path for output
    private String formatPath(List<int[]> path) {

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < path.size(); i++) {

            int[] p = path.get(i);

            sb.append("(")
              .append(p[0])
              .append(",")
              .append(p[1])
              .append(")");

            if (i < path.size() - 1) {
                sb.append(" -> ");
            }
        }

        return sb.toString();
    }

    // Compare all four algorithms
    public void compareAll() {

        Res optimalResult = runSearch(0);

        System.out.println(
            "\n================ 10x10 MAZE COMPARISON ================"
        );

        System.out.printf(
            "%-22s %-16s %-10s %-10s %-10s %s%n",
            "Algorithm",
            "Goal Status",
            "Cost",
            "Expanded",
            "Optimal?",
            "Time(us)"
        );

        System.out.println("-".repeat(85));

        int[] algorithms = {0, 1, 2, 3};

        for (int algo : algorithms) {

            Res r = runSearch(algo);

            r.optimal =
                r.reached &&
                optimalResult.reached &&
                r.cost == optimalResult.cost;

            String status = r.reached ? "REACHED" : "MISSED";
            String cost = r.reached ? String.valueOf(r.cost) : "-";
            String optimal = r.optimal ? "YES" : "NO";

            System.out.printf(
                "%-22s %-16s %-10s %-10d %-10s %.2f%n",
                r.name,
                status,
                cost,
                r.expanded,
                optimal,
                r.us
            );
        }

        System.out.println("-".repeat(85));

        System.out.println("\nVERDICT:");

        if (!optimalResult.reached) {

            System.out.println(
                "The goal is unreachable with the current wall configuration."
            );

        } else {

            System.out.println(
                "BFS provides the shortest path on this unweighted grid."
            );

            System.out.println(
                "A* Manhattan and A* Euclidean guarantee an optimal path "
                + "because their heuristics are admissible."
            );

            System.out.println(
                "Greedy Best-First Search does not guarantee an optimal path."
            );

            System.out.println(
                "Compare expanded nodes and execution time above to see "
                + "which algorithm performs better in this run."
            );
        }
    }

    // Main menu
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        GridMaze maze = new GridMaze();

        while (true) {

            System.out.println(
                "\n=== PROBLEM 4: A* 10x10 GRID MAZE (MENU) ==="
            );

            System.out.println("1. View 10x10 Grid");
            System.out.println("2. Run BFS");
            System.out.println("3. Run Greedy (Manhattan)");
            System.out.println("4. Run A* (Manhattan)");
            System.out.println("5. Run A* (Euclidean)");
            System.out.println("6. Compare All & Which is Better");
            System.out.println("7. Toggle Wall Trap (Test Goal Missed)");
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
                    maze.printGrid();
                    break;

                case 2:
                    maze.showResult(0, true);
                    break;

                case 3:
                    maze.showResult(1, true);
                    break;

                case 4:
                    maze.showResult(2, true);
                    break;

                case 5:
                    maze.showResult(3, true);
                    break;

                case 6:
                    maze.compareAll();
                    break;

                case 7:
                    maze.toggleTrap();
                    break;

                default:
                    System.out.println("Invalid choice! Try again.");
            }
        }

        sc.close();
    }
}
