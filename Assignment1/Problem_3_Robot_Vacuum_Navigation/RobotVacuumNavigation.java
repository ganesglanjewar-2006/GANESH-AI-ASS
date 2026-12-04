package Assignment1.Problem_3_Robot_Vacuum_Navigation;


import java.util.*;

class Door {
    int to;
    boolean locked;

    Door(int to) {
        this.to = to;
        this.locked = false;
    }
}

class VacuumResult {
    String algorithm, type, note = "", timeComplexity;
    boolean goalReached, isOptimalLength, withinBattery;
    List<Integer> path = new ArrayList<>();
    int pathLength, nodesExplored, peakMemoryNodes;
    double timeMicroseconds;
}

class SearchState {
    int f, g, node, parent, depth;

    SearchState(int f, int g, int node, int parent, int depth) {
        this.f = f;
        this.g = g;
        this.node = node;
        this.parent = parent;
        this.depth = depth;
    }
}

public class RobotVacuumNavigation {

    private static final Scanner SC = new Scanner(System.in);

    static class SmartHomeGraph {

        private final String[] rooms = {
            "Charging Station",
            "Guest Room",
            "Study Room",
            "Hallway",
            "Kitchen",
            "Living Room",
            "Dining Room",
            "Master Bedroom",
            "Target Room",
            "Locked Attic"
        };

        private final List<List<Door>> adj = new ArrayList<>();

        private final int[] heuristic = {
            4, 4, 3, 3, 3, 2, 2, 1, 0, 999
        };

        SmartHomeGraph() {
            for (int i = 0; i < rooms.length; i++) {
                adj.add(new ArrayList<>());
            }

            addDoor(0, 1);
            addDoor(0, 3);
            addDoor(1, 2);
            addDoor(2, 6);
            addDoor(3, 4);
            addDoor(3, 5);
            addDoor(4, 6);
            addDoor(5, 6);
            addDoor(5, 7);
            addDoor(6, 7);
            addDoor(7, 8);
        }

        void addDoor(int u, int v) {
            adj.get(u).add(new Door(v));
            adj.get(v).add(new Door(u));
        }

        int size() {
            return rooms.length;
        }

        String getName(int id) {
            return rooms[id];
        }

        int getHeuristic(int node, int goal) {
            if (goal == 8) return heuristic[node];
            if (node == goal) return 0;
            return (node == 9 || goal == 9) ? 999 : 2;
        }

        void toggleDoorLock(int u, int v) {
            boolean found = false;

            for (Door d : adj.get(u)) {
                if (d.to == v) {
                    d.locked = !d.locked;
                    found = true;
                }
            }

            for (Door d : adj.get(v)) {
                if (d.to == u) {
                    d.locked = !d.locked;
                }
            }

            if (found) {
                System.out.println("  -> Door between " + getName(u)
                        + " and " + getName(v) + " toggled.");
            } else {
                System.out.println("  -> No door exists between those two rooms.");
            }
        }

        void unlockAllDoors() {
            for (List<Door> doors : adj) {
                for (Door d : doors) {
                    d.locked = false;
                }
            }
            System.out.println("  -> All smart home doors unlocked.");
        }

        void displayHouseLayout(int start, int goal, int batteryLimit) {
            System.out.println("\n================ SMART HOME STATE-SPACE GRAPH ================");
            System.out.println("Start: [" + start + "] " + getName(start)
                    + " | Goal: [" + goal + "] " + getName(goal)
                    + " | Battery Budget: " + batteryLimit + " moves\n");

            System.out.printf("%-25s %-15s %s%n",
                    "Room (ID)", "h(n) (Rooms)", "Connected Rooms (Doors)");
            System.out.println("-".repeat(85));

            for (int i = 0; i < size(); i++) {
                System.out.printf("%-25s %-15d ",
                        "[" + i + "] " + getName(i),
                        getHeuristic(i, goal));

                if (adj.get(i).isEmpty()) {
                    System.out.print("(Isolated - No Doors)");
                }

                for (int j = 0; j < adj.get(i).size(); j++) {
                    Door d = adj.get(i).get(j);

                    if (j > 0) System.out.print(", ");

                    System.out.print(getName(d.to)
                            + (d.locked ? " (LOCKED)" : ""));
                }

                System.out.println();
            }

            System.out.println("==============================================================");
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

        int getShortestPathLength(int start, int goal) {
            int[] dist = new int[size()];
            Arrays.fill(dist, -1);

            Queue<Integer> q = new LinkedList<>();
            dist[start] = 0;
            q.add(start);

            while (!q.isEmpty()) {
                int u = q.poll();

                if (u == goal) return dist[u];

                for (Door d : adj.get(u)) {
                    if (!d.locked && dist[d.to] == -1) {
                        dist[d.to] = dist[u] + 1;
                        q.add(d.to);
                    }
                }
            }

            return -1;
        }

        void finishResult(VacuumResult res, int start, int goal,
                          int batteryLimit, int[] parent) {

            if (res.goalReached) {
                res.path = reconstructPath(start, goal, parent);
                res.pathLength = res.path.size() - 1;

                int optimal = getShortestPathLength(start, goal);

                res.isOptimalLength = (res.pathLength == optimal);
                res.withinBattery = (res.pathLength <= batteryLimit);
            } else {
                res.note = "Target room unreachable (locked doors or isolated room).";
            }
        }

        VacuumResult runBFS(int start, int goal, int batteryLimit) {
            long t0 = System.nanoTime();

            VacuumResult res = new VacuumResult();
            res.algorithm = "Breadth-First Search (BFS)";
            res.type = "Uninformed (Blind)";
            res.timeComplexity = "O(V + E)";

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
                res.nodesExplored++;

                if (u == goal) {
                    res.goalReached = true;
                    break;
                }

                for (Door d : adj.get(u)) {
                    if (!d.locked && !visited[d.to]) {
                        visited[d.to] = true;
                        visitedCount++;
                        parent[d.to] = u;
                        q.add(d.to);
                    }
                }

                res.peakMemoryNodes = Math.max(
                        res.peakMemoryNodes, q.size() + visitedCount);
            }

            res.timeMicroseconds = (System.nanoTime() - t0) / 1000.0;

            finishResult(res, start, goal, batteryLimit, parent);

            if (res.goalReached) {
                res.note = "Finds a shortest path in an unweighted graph.";
            }

            return res;
        }

        VacuumResult runDFS(int start, int goal, int batteryLimit,
                            int depthLimit) {
            long t0 = System.nanoTime();

            VacuumResult res = new VacuumResult();

            res.algorithm = depthLimit < 0
                    ? "Depth-First Search (DFS)"
                    : "Depth-Limited DFS (Limit=" + depthLimit + ")";

            res.type = "Uninformed (Blind)";
            res.timeComplexity = "O(V + E)";

            int n = size();
            boolean[] visited = new boolean[n];
            int[] parent = new int[n];
            Arrays.fill(parent, -1);

            Stack<SearchState> stack = new Stack<>();

            stack.push(new SearchState(0, 0, start, -1, 0));

            int visitedCount = 0;
            res.peakMemoryNodes = stack.size();

            while (!stack.isEmpty()) {
                SearchState s = stack.pop();
                int u = s.node;

                if (visited[u]) continue;

                visited[u] = true;
                visitedCount++;
                parent[u] = s.parent;
                res.nodesExplored++;

                res.peakMemoryNodes = Math.max(
                        res.peakMemoryNodes, stack.size() + visitedCount);

                if (u == goal) {
                    res.goalReached = true;
                    break;
                }

                if (depthLimit >= 0 && s.depth >= depthLimit) {
                    continue;
                }

                // Reverse order preserves the original C++ DFS behavior.
                for (int i = adj.get(u).size() - 1; i >= 0; i--) {
                    Door d = adj.get(u).get(i);

                    if (!d.locked && !visited[d.to]) {
                        stack.push(new SearchState(
                                0, 0, d.to, u, s.depth + 1));
                    }
                }

                res.peakMemoryNodes = Math.max(
                        res.peakMemoryNodes, stack.size() + visitedCount);
            }

            res.timeMicroseconds = (System.nanoTime() - t0) / 1000.0;

            finishResult(res, start, goal, batteryLimit, parent);

            if (res.goalReached) {
                res.note = res.isOptimalLength
                        ? "Reached a shortest path."
                        : "Used a longer path (" + res.pathLength
                        + " vs optimal " + getShortestPathLength(start, goal)
                        + " moves), consuming extra battery.";
            } else {
                res.note = depthLimit >= 0
                        ? "MISSED GOAL due to depth limit (" + depthLimit + ")."
                        : "Target room unreachable.";
            }

            return res;
        }

        VacuumResult runGreedy(int start, int goal, int batteryLimit) {
            long t0 = System.nanoTime();

            VacuumResult res = new VacuumResult();
            res.algorithm = "Greedy Best-First Search";
            res.type = "Informed (Heuristic)";
            res.timeComplexity = "O(E log V)";

            int n = size();
            boolean[] visited = new boolean[n];
            int[] parent = new int[n];
            Arrays.fill(parent, -1);

            PriorityQueue<SearchState> pq = new PriorityQueue<>(
                    Comparator.comparingInt((SearchState s) -> s.f)
                            .thenComparingInt(s -> s.node));

            pq.add(new SearchState(
                    getHeuristic(start, goal), 0, start, -1, 0));

            int visitedCount = 0;

            while (!pq.isEmpty()) {
                SearchState s = pq.poll();
                int u = s.node;

                if (visited[u]) continue;

                visited[u] = true;
                visitedCount++;
                parent[u] = s.parent;
                res.nodesExplored++;

                res.peakMemoryNodes = Math.max(
                        res.peakMemoryNodes, pq.size() + visitedCount);

                if (u == goal) {
                    res.goalReached = true;
                    break;
                }

                for (Door d : adj.get(u)) {
                    if (!d.locked && !visited[d.to]) {
                        pq.add(new SearchState(
                                getHeuristic(d.to, goal),
                                0, d.to, u, 0));
                    }
                }

                res.peakMemoryNodes = Math.max(
                        res.peakMemoryNodes, pq.size() + visitedCount);
            }

            res.timeMicroseconds = (System.nanoTime() - t0) / 1000.0;

            finishResult(res, start, goal, batteryLimit, parent);

            if (res.goalReached) {
                res.note = res.isOptimalLength
                        ? "Heuristic led to a shortest path in this layout."
                        : "Suboptimal path found due to greedy heuristic choice.";
            }

            return res;
        }

        VacuumResult runAStar(int start, int goal, int batteryLimit) {
            long t0 = System.nanoTime();

            VacuumResult res = new VacuumResult();
            res.algorithm = "A* Search";
            res.type = "Informed (Heuristic)";
            res.timeComplexity = "O(E log V)";

            int n = size();
            int[] bestG = new int[n];
            int[] parent = new int[n];
            boolean[] closed = new boolean[n];

            Arrays.fill(bestG, Integer.MAX_VALUE);
            Arrays.fill(parent, -1);

            PriorityQueue<SearchState> pq = new PriorityQueue<>(
                    Comparator.comparingInt((SearchState s) -> s.f)
                            .thenComparingInt(s -> s.g)
                            .thenComparingInt(s -> s.node));

            bestG[start] = 0;

            pq.add(new SearchState(
                    getHeuristic(start, goal), 0, start, -1, 0));

            int closedCount = 0;

            while (!pq.isEmpty()) {
                SearchState s = pq.poll();
                int u = s.node;

                if (closed[u]) continue;

                closed[u] = true;
                closedCount++;
                parent[u] = s.parent;
                res.nodesExplored++;

                res.peakMemoryNodes = Math.max(
                        res.peakMemoryNodes, pq.size() + closedCount);

                if (u == goal) {
                    res.goalReached = true;
                    break;
                }

                for (Door d : adj.get(u)) {
                    if (!d.locked && !closed[d.to]) {
                        int newG = s.g + 1;

                        if (newG < bestG[d.to]) {
                            bestG[d.to] = newG;

                            int newF = newG + getHeuristic(d.to, goal);

                            pq.add(new SearchState(
                                    newF, newG, d.to, u, 0));
                        }
                    }
                }

                res.peakMemoryNodes = Math.max(
                        res.peakMemoryNodes, pq.size() + closedCount);
            }

            res.timeMicroseconds = (System.nanoTime() - t0) / 1000.0;

            finishResult(res, start, goal, batteryLimit, parent);

            if (res.goalReached) {
                res.note = "Uses g(n) + h(n) to find a minimum-move route.";
            }

            return res;
        }

        void printResult(VacuumResult res, int batteryLimit) {
            System.out.println("\n------------------------------------------------------------");
            System.out.println("Algorithm       : " + res.algorithm
                    + " [" + res.type + "]");

            if (!res.goalReached) {
                System.out.println("Goal Status     : [GOAL MISSED] Robot could not reach target room!");
            } else {
                System.out.print("Goal Status     : [REACHED ROOM] ");

                if (!res.withinBattery) {
                    System.out.println("BATTERY DEPLETED! (" + res.pathLength
                            + " > " + batteryLimit + " moves)!");
                } else if (!res.isOptimalLength) {
                    System.out.println("SUBOPTIMAL (Extra energy consumed!)");
                } else {
                    System.out.println("OPTIMAL ENERGY PATH!");
                }

                System.out.print("Path Taken      : ");

                for (int i = 0; i < res.path.size(); i++) {
                    System.out.print(getName(res.path.get(i)));

                    if (i + 1 < res.path.size()) {
                        System.out.print(" -> ");
                    }
                }

                System.out.println();
                System.out.println("Path Length     : "
                        + res.pathLength + " moves (doors)");
            }

            System.out.println("Nodes Explored  : " + res.nodesExplored);
            System.out.println("Memory Usage    : " + res.peakMemoryNodes
                    + " nodes (peak frontier + visited)");
            System.out.printf("Time Complexity : %s (%.2f us)%n",
                    res.timeComplexity, res.timeMicroseconds);
            System.out.println("Analysis Note   : " + res.note);
            System.out.println("------------------------------------------------------------");
        }

        void compareAll(int start, int goal, int batteryLimit) {
            List<VacuumResult> results = Arrays.asList(
                    runBFS(start, goal, batteryLimit),
                    runDFS(start, goal, batteryLimit, -1),
                    runGreedy(start, goal, batteryLimit),
                    runAStar(start, goal, batteryLimit)
            );

            System.out.println("\n================ ROBOT VACUUM SEARCH COMPARISON ================");
            System.out.println("Mission: " + getName(start) + " ---> "
                    + getName(goal) + " (Battery Budget: "
                    + batteryLimit + " moves)\n");

            System.out.printf("%-28s %-18s %-9s %-10s %-9s %-12s %s%n",
                    "Algorithm", "Goal / Battery", "Length",
                    "Explored", "Memory", "Complexity", "Time(us)");

            System.out.println("-".repeat(105));

            for (VacuumResult r : results) {
                String status;

                if (!r.goalReached) {
                    status = "MISSED (No Path)";
                } else if (!r.withinBattery) {
                    status = "MISSED (Battery)";
                } else {
                    status = "REACHED GOAL";
                }

                String length = r.goalReached
                        ? String.valueOf(r.pathLength) : "-";

                System.out.printf("%-28s %-18s %-9s %-10d %-9d %-12s %.2f%n",
                        r.algorithm, status, length, r.nodesExplored,
                        r.peakMemoryNodes, r.timeComplexity,
                        r.timeMicroseconds);
            }

            System.out.println("-".repeat(105));
            System.out.println("\nPaths:");

            for (VacuumResult r : results) {
                System.out.print(" * " + r.algorithm + ": ");

                if (!r.goalReached) {
                    System.out.println("[GOAL MISSED] " + r.note);
                } else {
                    for (int i = 0; i < r.path.size(); i++) {
                        System.out.print(getName(r.path.get(i)));

                        if (i + 1 < r.path.size()) {
                            System.out.print(" -> ");
                        }
                    }

                    System.out.println(" (" + r.pathLength + " moves"
                            + (r.withinBattery
                            ? ", Battery OK" : ", OUT OF BATTERY!") + ")");
                }
            }

            System.out.println("=================================================================");
        }

        void showBestAlgorithmAdvisor() {
            System.out.println("\n=========== WHICH ALGORITHM IS BETTER? ===========");
            System.out.println("WINNER: A* SEARCH\n");

            System.out.println("Comparison for Robot Vacuum Navigation:");

            System.out.println("\n1. A* SEARCH:");
            System.out.println("   - Finds a minimum-move route.");
            System.out.println("   - Uses estimated remaining distance to guide the search.");
            System.out.println("   - Can explore fewer rooms than blind BFS.");

            System.out.println("\n2. BFS:");
            System.out.println("   - Finds the shortest path in an unweighted graph.");
            System.out.println("   - Explores rooms level by level.");
            System.out.println("   - Can require more memory.");

            System.out.println("\n3. DFS:");
            System.out.println("   - Explores one branch deeply.");
            System.out.println("   - May choose a longer route and consume more battery.");

            System.out.println("\n4. GREEDY BEST-FIRST:");
            System.out.println("   - Uses heuristic values to select the next room.");
            System.out.println("   - Can be fast but is not guaranteed to find the shortest path.");

            System.out.println("\nA* is recommended for this layout because its heuristic");
            System.out.println("is admissible and consistent for the default target.");
            System.out.println("==================================================");
        }
    }

    static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);

            if (SC.hasNextInt()) {
                int value = SC.nextInt();

                if (value >= min && value <= max) {
                    return value;
                }
            } else {
                SC.next();
            }

            System.out.println("Invalid input. Enter a number between "
                    + min + " and " + max + ".");
        }
    }

    public static void main(String[] args) {
        SmartHomeGraph home = new SmartHomeGraph();

        int startRoom = 0;
        int goalRoom = 8;
        int batteryLimit = 4;

        while (true) {
            System.out.println("\n==========================================================");
            System.out.println("  PROBLEM 3: ROBOT VACUUM CLEANER NAVIGATION");
            System.out.println("==========================================================");

            System.out.println("Active Mission: [" + startRoom + "] "
                    + home.getName(startRoom) + " --> [" + goalRoom + "] "
                    + home.getName(goalRoom) + " (Battery Budget: "
                    + batteryLimit + " moves)");

            System.out.println("----------------------------------------------------------");
            System.out.println("1. Display Smart Home Graph & Heuristic Values");
            System.out.println("2. Run BFS (Uninformed Search)");
            System.out.println("3. Run DFS (Uninformed Search)");
            System.out.println("4. Run Greedy Best-First Search (Informed Search)");
            System.out.println("5. Run A* Search (Informed Search)");
            System.out.println("6. Compare All 4 Algorithms");
            System.out.println("7. Which Algorithm is Better? (Advisor)");
            System.out.println("8. Test Goal Missed / Battery / Door Lock / Custom Rooms");
            System.out.println("0. Exit");
            System.out.println("----------------------------------------------------------");

            int choice = readInt("Enter your choice (0-8): ", 0, 8);

            switch (choice) {
                case 0:
                    System.out.println("Robot returning to sleep mode. Goodbye!");
                    return;

                case 1:
                    home.displayHouseLayout(
                            startRoom, goalRoom, batteryLimit);
                    break;

                case 2:
                    home.printResult(
                            home.runBFS(startRoom, goalRoom, batteryLimit),
                            batteryLimit);
                    break;

                case 3:
                    home.printResult(
                            home.runDFS(startRoom, goalRoom, batteryLimit, -1),
                            batteryLimit);
                    break;

                case 4:
                    home.printResult(
                            home.runGreedy(startRoom, goalRoom, batteryLimit),
                            batteryLimit);
                    break;

                case 5:
                    home.printResult(
                            home.runAStar(startRoom, goalRoom, batteryLimit),
                            batteryLimit);
                    break;

                case 6:
                    home.compareAll(
                            startRoom, goalRoom, batteryLimit);
                    break;

                case 7:
                    home.showBestAlgorithmAdvisor();
                    break;

                case 8:
                    System.out.println("\n--- TEST SCENARIOS ---");
                    System.out.println("1. Change Start & Goal Room");
                    System.out.println("2. Adjust Battery Move Budget");
                    System.out.println("3. Run Depth-Limited DFS");
                    System.out.println("4. Lock / Unlock a Door");
                    System.out.println("5. Reset Defaults");

                    int sub = readInt("Select test option (1-5): ", 1, 5);

                    if (sub == 1) {
                        home.displayHouseLayout(
                                startRoom, goalRoom, batteryLimit);

                        startRoom = readInt(
                                "Enter Start Room ID (0-9): ", 0, 9);

                        goalRoom = readInt(
                                "Enter Goal Room ID (0-9): ", 0, 9);

                    } else if (sub == 2) {
                        batteryLimit = readInt(
                                "Enter battery budget (1-20): ", 1, 20);

                    } else if (sub == 3) {
                        int limit = readInt(
                                "Enter depth limit (0-10): ", 0, 10);

                        home.printResult(
                                home.runDFS(startRoom, goalRoom,
                                        batteryLimit, limit),
                                batteryLimit);

                    } else if (sub == 4) {
                        home.displayHouseLayout(
                                startRoom, goalRoom, batteryLimit);

                        int u = readInt("Enter first room ID (0-9): ", 0, 9);
                        int v = readInt("Enter second room ID (0-9): ", 0, 9);

                        home.toggleDoorLock(u, v);

                    } else {
                        startRoom = 0;
                        goalRoom = 8;
                        batteryLimit = 4;
                        home.unlockAllDoors();
                    }

                    break;
            }
        }
    }
}
