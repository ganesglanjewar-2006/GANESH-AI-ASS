
import java.util.*;

class Edge {
    int to;
    int distance;
    boolean blocked;

    Edge(int to, int distance) {
        this.to = to;
        this.distance = distance;
        this.blocked = false;
    }
}

class SearchResult {
    String algorithm, type, note = "";
    boolean goalReached, isOptimalDistance, isOptimalHops;
    List<Integer> path = new ArrayList<>();
    int totalDistance, hops, nodesExpanded;
    int peakMemoryNodes;
    double timeMicroseconds;
}

class CampusGraph {

    private final String[] locations = {
        "Hostel", "Cafeteria", "Sports Complex",
        "Academic Block", "Auditorium", "Library",
        "Research Annex"
    };

    private final List<List<Edge>> adj = new ArrayList<>();

    private final int[] heuristicToLibrary = {
        330, 230, 350, 90, 200, 0, 999
    };

    CampusGraph() {
        for (int i = 0; i < locations.length; i++) {
            adj.add(new ArrayList<>());
        }

        addEdge(0, 2, 300);
        addEdge(0, 1, 120);
        addEdge(2, 4, 250);
        addEdge(2, 5, 400);
        addEdge(1, 3, 150);
        addEdge(1, 4, 180);
        addEdge(3, 5, 100);
        addEdge(4, 5, 220);
    }

    void addEdge(int u, int v, int distance) {
        adj.get(u).add(new Edge(v, distance));
        adj.get(v).add(new Edge(u, distance));
    }

    int size() {
        return locations.length;
    }

    String getName(int index) {
        return locations[index];
    }

    int getHeuristic(int node, int goal) {
        if (goal == 5) {
            return heuristicToLibrary[node];
        }

        if (node == goal) {
            return 0;
        }

        return (node == 6 || goal == 6) ? 999 : 50;
    }

    void toggleBlockEdge(int u, int v) {
        boolean found = false;

        for (Edge e : adj.get(u)) {
            if (e.to == v) {
                e.blocked = !e.blocked;
                found = true;
            }
        }

        for (Edge e : adj.get(v)) {
            if (e.to == u) {
                e.blocked = !e.blocked;
            }
        }

        if (found) {
            System.out.println(" -> Path between " +
                locations[u] + " and " + locations[v] + " toggled.");
        } else {
            System.out.println(" -> No direct path exists between those locations.");
        }
    }

    void resetAllBlocks() {
        for (List<Edge> edges : adj) {
            for (Edge e : edges) {
                e.blocked = false;
            }
        }

        System.out.println(" -> All campus walkways restored (unblocked).");
    }

    void displayMap(int start, int goal) {
        System.out.println("\n================ SMART CAMPUS MAP ================");
        System.out.println("Current Start: [" + start + "] " + locations[start]
                + " | Current Goal: [" + goal + "] " + locations[goal]);

        System.out.printf("%-23s %-16s %s%n",
                "Location (ID)", "h(n) to Goal", "Connected Paths");

        System.out.println("---------------------------------------------------------------");

        for (int i = 0; i < size(); i++) {
            System.out.printf("%-23s %-16d ",
                    "[" + i + "] " + locations[i],
                    getHeuristic(i, goal));

            boolean first = true;

            for (Edge e : adj.get(i)) {
                if (!first) System.out.print(", ");

                System.out.print(locations[e.to] + "(" +
                        e.distance + "m" +
                        (e.blocked ? ", BLOCKED" : "") + ")");

                first = false;
            }

            if (adj.get(i).isEmpty()) {
                System.out.print("(No walkways - Isolated)");
            }

            System.out.println();
        }

        System.out.println("==================================================");
    }

    // Dijkstra for optimal distance and BFS for optimal hops

    int[] getOptimalMetrics(int start, int goal) {
        int n = size();
        int INF = Integer.MAX_VALUE;

        int[] dist = new int[n];
        Arrays.fill(dist, INF);

        PriorityQueue<int[]> pq = new PriorityQueue<>(
                Comparator.comparingInt(a -> a[0]));

        dist[start] = 0;
        pq.add(new int[]{0, start});

        while (!pq.isEmpty()) {
            int[] current = pq.poll();

            int d = current[0];
            int u = current[1];

            if (d > dist[u]) continue;

            for (Edge e : adj.get(u)) {
                if (!e.blocked && d + e.distance < dist[e.to]) {
                    dist[e.to] = d + e.distance;
                    pq.add(new int[]{dist[e.to], e.to});
                }
            }
        }

        int[] hops = new int[n];
        Arrays.fill(hops, -1);

        Queue<Integer> q = new LinkedList<>();
        q.add(start);
        hops[start] = 0;

        while (!q.isEmpty()) {
            int u = q.poll();

            for (Edge e : adj.get(u)) {
                if (!e.blocked && hops[e.to] == -1) {
                    hops[e.to] = hops[u] + 1;
                    q.add(e.to);
                }
            }
        }

        return new int[]{dist[goal], hops[goal]};
    }

    List<Integer> reconstructPath(int start, int goal, int[] parent) {
        List<Integer> path = new ArrayList<>();

        int current = goal;

        while (current != -1) {
            path.add(current);

            if (current == start) break;

            current = parent[current];
        }

        Collections.reverse(path);

        if (path.isEmpty() || path.get(0) != start) {
            return new ArrayList<>();
        }

        return path;
    }

    int computePathDistance(List<Integer> path) {
        int total = 0;

        for (int i = 0; i + 1 < path.size(); i++) {
            int u = path.get(i);
            int v = path.get(i + 1);

            for (Edge e : adj.get(u)) {
                if (e.to == v && !e.blocked) {
                    total += e.distance;
                    break;
                }
            }
        }

        return total;
    }

    void finalizeResult(SearchResult res, int start, int goal, int[] parent) {
        if (res.goalReached) {
            res.path = reconstructPath(start, goal, parent);
            res.hops = res.path.size() - 1;
            res.totalDistance = computePathDistance(res.path);

            int[] optimal = getOptimalMetrics(start, goal);

            res.isOptimalHops = res.hops == optimal[1];
            res.isOptimalDistance = res.totalDistance == optimal[0];
        } else {
            res.note = "Goal unreachable from start location.";
        }
    }

    // 1. Breadth-First Search

    SearchResult runBFS(int start, int goal) {
        long t0 = System.nanoTime();

        SearchResult res = new SearchResult();
        res.algorithm = "Breadth-First Search (BFS)";
        res.type = "Uninformed (Blind)";

        int n = size();
        boolean[] visited = new boolean[n];
        int[] parent = new int[n];
        Arrays.fill(parent, -1);

        Queue<Integer> q = new LinkedList<>();

        visited[start] = true;
        q.add(start);

        int visitedCount = 1;
        res.peakMemoryNodes = q.size() + visitedCount;

        while (!q.isEmpty()) {
            int u = q.poll();
            res.nodesExpanded++;

            if (u == goal) {
                res.goalReached = true;
                break;
            }

            for (Edge e : adj.get(u)) {
                if (!e.blocked && !visited[e.to]) {
                    visited[e.to] = true;
                    visitedCount++;
                    parent[e.to] = u;
                    q.add(e.to);
                }
            }

            res.peakMemoryNodes = Math.max(
                    res.peakMemoryNodes, q.size() + visitedCount);
        }

        res.timeMicroseconds = (System.nanoTime() - t0) / 1000.0;

        finalizeResult(res, start, goal, parent);

        if (res.goalReached) {
            res.note = res.isOptimalDistance
                    ? "Optimal in both hops and distance."
                    : "Optimal in hops ONLY, missed shortest distance.";
        }

        return res;
    }

    // 2. Depth-First Search and Depth-Limited DFS

    SearchResult runDFS(int start, int goal, int depthLimit) {
        long t0 = System.nanoTime();

        SearchResult res = new SearchResult();

        res.algorithm = depthLimit < 0
                ? "Depth-First Search (DFS)"
                : "Depth-Limited DFS (Limit=" + depthLimit + ")";

        res.type = "Uninformed (Blind)";

        boolean[] visited = new boolean[size()];
        int[] parent = new int[size()];
        Arrays.fill(parent, -1);

        // State: node, depth, parent
        Stack<int[]> stack = new Stack<>();
        stack.push(new int[]{start, 0, -1});

        int visitedCount = 0;

        while (!stack.isEmpty()) {
            int[] state = stack.pop();

            int u = state[0];
            int depth = state[1];
            int p = state[2];

            if (visited[u]) continue;

            visited[u] = true;
            parent[u] = p;

            visitedCount++;
            res.nodesExpanded++;

            res.peakMemoryNodes = Math.max(
                    res.peakMemoryNodes, stack.size() + visitedCount);

            if (u == goal) {
                res.goalReached = true;
                break;
            }

            if (depthLimit >= 0 && depth >= depthLimit) {
                continue;
            }

            List<Edge> edges = adj.get(u);

            for (int i = edges.size() - 1; i >= 0; i--) {
                Edge e = edges.get(i);

                if (!e.blocked && !visited[e.to]) {
                    stack.push(new int[]{e.to, depth + 1, u});
                }
            }

            res.peakMemoryNodes = Math.max(
                    res.peakMemoryNodes, stack.size() + visitedCount);
        }

        res.timeMicroseconds = (System.nanoTime() - t0) / 1000.0;

        finalizeResult(res, start, goal, parent);

        if (res.goalReached) {
            res.note = res.isOptimalDistance
                    ? "Reached shortest path by chance."
                    : "Suboptimal detour! A shorter route exists.";
        } else {
            res.note = depthLimit >= 0
                    ? "MISSED GOAL due to depth limit or blocked path."
                    : "Goal unreachable from start location.";
        }

        return res;
    }

    // 3. Greedy Best-First Search

    SearchResult runGreedy(int start, int goal) {
        long t0 = System.nanoTime();

        SearchResult res = new SearchResult();
        res.algorithm = "Greedy Best-First Search";
        res.type = "Informed (Heuristic)";

        boolean[] visited = new boolean[size()];
        int[] parent = new int[size()];
        Arrays.fill(parent, -1);

        // State: heuristic, node, parent
        PriorityQueue<int[]> pq = new PriorityQueue<>(
                Comparator.comparingInt((int[] a) -> a[0])
                        .thenComparingInt(a -> a[1])
                        .thenComparingInt(a -> a[2]));

        pq.add(new int[]{getHeuristic(start, goal), start, -1});

        int visitedCount = 0;

        while (!pq.isEmpty()) {
            int[] state = pq.poll();

            int u = state[1];
            int p = state[2];

            if (visited[u]) continue;

            visited[u] = true;
            parent[u] = p;

            visitedCount++;
            res.nodesExpanded++;

            res.peakMemoryNodes = Math.max(
                    res.peakMemoryNodes, pq.size() + visitedCount);

            if (u == goal) {
                res.goalReached = true;
                break;
            }

            for (Edge e : adj.get(u)) {
                if (!e.blocked && !visited[e.to]) {
                    pq.add(new int[]{
                            getHeuristic(e.to, goal), e.to, u
                    });
                }
            }

            res.peakMemoryNodes = Math.max(
                    res.peakMemoryNodes, pq.size() + visitedCount);
        }

        res.timeMicroseconds = (System.nanoTime() - t0) / 1000.0;

        finalizeResult(res, start, goal, parent);

        if (res.goalReached) {
            res.note = res.isOptimalDistance
                    ? "Heuristic guided directly to optimal route."
                    : "Greedy selected a suboptimal route.";
        }

        return res;
    }

    // 4. A* Search

    SearchResult runAStar(int start, int goal) {
        long t0 = System.nanoTime();

        SearchResult res = new SearchResult();
        res.algorithm = "A* Search";
        res.type = "Informed (Heuristic)";

        int n = size();
        int INF = Integer.MAX_VALUE;

        int[] gScore = new int[n];
        Arrays.fill(gScore, INF);

        boolean[] closed = new boolean[n];

        int[] parent = new int[n];
        Arrays.fill(parent, -1);

        // State: f(n), g(n), node
        PriorityQueue<int[]> pq = new PriorityQueue<>(
                Comparator.comparingInt((int[] a) -> a[0])
                        .thenComparingInt(a -> a[1])
                        .thenComparingInt(a -> a[2]));

        gScore[start] = 0;

        pq.add(new int[]{
                getHeuristic(start, goal), 0, start
        });

        int closedCount = 0;

        while (!pq.isEmpty()) {
            int[] state = pq.poll();

            int g = state[1];
            int u = state[2];

            if (closed[u]) continue;

            closed[u] = true;
            closedCount++;
            res.nodesExpanded++;

            res.peakMemoryNodes = Math.max(
                    res.peakMemoryNodes, pq.size() + closedCount);

            if (u == goal) {
                res.goalReached = true;
                break;
            }

            for (Edge e : adj.get(u)) {
                if (e.blocked || closed[e.to]) continue;

                int tentativeG = g + e.distance;

                if (tentativeG < gScore[e.to]) {
                    gScore[e.to] = tentativeG;
                    parent[e.to] = u;

                    int fNew = tentativeG + getHeuristic(e.to, goal);

                    pq.add(new int[]{fNew, tentativeG, e.to});
                }
            }

            res.peakMemoryNodes = Math.max(
                    res.peakMemoryNodes, pq.size() + closedCount);
        }

        res.timeMicroseconds = (System.nanoTime() - t0) / 1000.0;

        finalizeResult(res, start, goal, parent);

        if (res.goalReached) {
            res.note = "Optimal shortest distance guaranteed using f(n) = g(n) + h(n).";
        }

        return res;
    }

    // Display individual algorithm result

    void printResult(SearchResult res) {
        System.out.println("\n------------------------------------------------------------");

        System.out.println("Algorithm      : " + res.algorithm +
                " [" + res.type + "]");

        if (res.goalReached) {
            System.out.println("Goal Status    : [REACHED] " +
                    (res.isOptimalDistance
                            ? "OPTIMAL ROUTE FOUND!"
                            : "SUBOPTIMAL ROUTE!"));

            System.out.print("Route Taken    : ");

            for (int i = 0; i < res.path.size(); i++) {
                System.out.print(locations[res.path.get(i)]);

                if (i + 1 < res.path.size()) {
                    System.out.print(" -> ");
                }
            }

            System.out.println();

            System.out.println("Total Distance : " +
                    res.totalDistance + " meters (" +
                    res.hops + " hops)");
        } else {
            System.out.println("Goal Status    : [MISSED / NOT REACHED]");
            System.out.println("Route Taken    : None");
        }

        System.out.println("Nodes Expanded : " + res.nodesExpanded);
        System.out.println("Peak Memory    : " + res.peakMemoryNodes + " nodes");

        System.out.printf("Execution Time : %.2f us%n",
                res.timeMicroseconds);

        System.out.println("Analysis Note  : " + res.note);

        System.out.println("------------------------------------------------------------");
    }

    // Compare all four algorithms

    void compareAll(int start, int goal) {
        List<SearchResult> results = Arrays.asList(
                runBFS(start, goal),
                runDFS(start, goal, -1),
                runGreedy(start, goal),
                runAStar(start, goal)
        );

        System.out.println("\n================ ALGORITHM COMPARISON ================");

        System.out.println("Route Query: " + locations[start] +
                " ---> " + locations[goal]);

        System.out.printf("%-28s %-12s %-10s %-7s %-10s %-9s %s%n",
                "Algorithm", "Goal Status", "Dist(m)",
                "Hops", "Expanded", "Optimal?", "Time(us)");

        System.out.println("--------------------------------------------------------------------------");

        for (SearchResult r : results) {
            String status = r.goalReached ? "REACHED" : "MISSED";
            String distance = r.goalReached
                    ? String.valueOf(r.totalDistance) : "-";
            String hops = r.goalReached
                    ? String.valueOf(r.hops) : "-";
            String optimal = r.goalReached && r.isOptimalDistance
                    ? "YES" : "No";

            System.out.printf("%-28s %-12s %-10s %-7s %-10d %-9s %.2f%n",
                    r.algorithm, status, distance, hops,
                    r.nodesExpanded, optimal, r.timeMicroseconds);
        }

        System.out.println("--------------------------------------------------------------------------");

        System.out.println("\nDetailed Routes:");

        for (SearchResult r : results) {
            System.out.print(" * " + r.algorithm + ": ");

            if (!r.goalReached) {
                System.out.println("[GOAL MISSED] " + r.note);
            } else {
                for (int i = 0; i < r.path.size(); i++) {
                    System.out.print(locations[r.path.get(i)]);

                    if (i + 1 < r.path.size()) {
                        System.out.print(" -> ");
                    }
                }

                System.out.println(" (" + r.totalDistance + "m)");
            }
        }

        System.out.println("========================================================");
    }

    // Algorithm advisor

    void showBestAlgorithmAdvisor() {
        System.out.println("\n=========== WHICH ALGORITHM IS BETTER? ===========");

        System.out.println("1. BEST OVERALL -> A* SEARCH");
        System.out.println("   Combines actual path cost g(n) and heuristic h(n).");
        System.out.println("   Finds the shortest route of 370m for the default query.");

        System.out.println("\n2. BEST FOR UNWEIGHTED GRAPHS -> BFS");
        System.out.println("   Guarantees the minimum number of hops.");
        System.out.println("   Default route: 2 hops, but 700m.");

        System.out.println("\n3. WHY NOT DFS?");
        System.out.println("   May take suboptimal detours and is not distance-optimal.");

        System.out.println("\n4. WHY NOT GREEDY BEST-FIRST?");
        System.out.println("   Ignores the actual path cost g(n).");
        System.out.println("   Not guaranteed to find the shortest route.");

        System.out.println("===================================================");
    }
}

public class SmartCampusNavigation {

    static Scanner sc = new Scanner(System.in);

    static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);

            try {
                int value = Integer.parseInt(sc.nextLine().trim());

                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // Invalid input
            }

            System.out.println("Invalid input. Enter a number between "
                    + min + " and " + max + ".");
        }
    }

    public static void main(String[] args) {

        CampusGraph campus = new CampusGraph();

        int startNode = 0;
        int goalNode = 5;

        while (true) {
            System.out.println("\n==================================================");
            System.out.println("  PROBLEM 1: SMART CAMPUS NAVIGATION SYSTEM");
            System.out.println("==================================================");

            System.out.println("Active Route: [" + startNode + "] " +
                    campus.getName(startNode) + " --> [" +
                    goalNode + "] " + campus.getName(goalNode));

            System.out.println("--------------------------------------------------");
            System.out.println("1. Display Campus Graph & Heuristic Values");
            System.out.println("2. Run BFS");
            System.out.println("3. Run DFS");
            System.out.println("4. Run Greedy Best-First Search");
            System.out.println("5. Run A* Search");
            System.out.println("6. Compare All 4 Algorithms");
            System.out.println("7. Which Algorithm is Better?");
            System.out.println("8. Test Scenarios / Custom Start-Goal / Block Path");
            System.out.println("0. Exit");
            System.out.println("--------------------------------------------------");

            int choice = readInt("Enter your choice (0-8): ", 0, 8);

            switch (choice) {

                case 0:
                    System.out.println("Exiting Smart Campus Navigation System. Goodbye!");
                    return;

                case 1:
                    campus.displayMap(startNode, goalNode);
                    break;

                case 2:
                    campus.printResult(campus.runBFS(startNode, goalNode));
                    break;

                case 3:
                    campus.printResult(campus.runDFS(startNode, goalNode, -1));
                    break;

                case 4:
                    campus.printResult(campus.runGreedy(startNode, goalNode));
                    break;

                case 5:
                    campus.printResult(campus.runAStar(startNode, goalNode));
                    break;

                case 6:
                    campus.compareAll(startNode, goalNode);
                    break;

                case 7:
                    campus.showBestAlgorithmAdvisor();
                    break;

                case 8:
                    System.out.println("\n--- TEST SCENARIOS ---");
                    System.out.println("1. Change Start & Goal Locations");
                    System.out.println("2. Run Depth-Limited DFS");
                    System.out.println("3. Block / Unblock a Campus Walkway");
                    System.out.println("4. Reset Default Route");

                    int sub = readInt("Select test option (1-4): ", 1, 4);

                    switch (sub) {

                        case 1:
                            campus.displayMap(startNode, goalNode);

                            startNode = readInt(
                                    "Enter Start Location ID: ",
                                    0, campus.size() - 1);

                            goalNode = readInt(
                                    "Enter Goal Location ID: ",
                                    0, campus.size() - 1);

                            System.out.println("Updated Route: " +
                                    campus.getName(startNode) + " -> " +
                                    campus.getName(goalNode));
                            break;

                        case 2:
                            int limit = readInt(
                                    "Enter depth limit (0-10): ", 0, 10);

                            campus.printResult(
                                    campus.runDFS(startNode, goalNode, limit));
                            break;

                        case 3:
                            campus.displayMap(startNode, goalNode);

                            int u = readInt(
                                    "Enter first location ID: ",
                                    0, campus.size() - 1);

                            int v = readInt(
                                    "Enter second location ID: ",
                                    0, campus.size() - 1);

                            campus.toggleBlockEdge(u, v);
                            break;

                        case 4:
                            startNode = 0;
                            goalNode = 5;
                            campus.resetAllBlocks();
                            break;
                    }
                    break;
            }
        }
    }
}
