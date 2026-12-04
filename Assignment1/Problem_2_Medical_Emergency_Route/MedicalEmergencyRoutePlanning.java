
import java.util.*;

class Road {
    int to;
    int travelCost;
    boolean blocked;

    Road(int to, int travelCost) {
        this.to = to;
        this.travelCost = travelCost;
        this.blocked = false;
    }
}

class EmergencyResult {
    String algorithm, type, note = "";
    boolean goalReached, isOptimalCost, withinDeadline;
    List<Integer> path = new ArrayList<>();
    int totalCost, hops, nodesExpanded;
    int peakMemoryNodes;
    double timeMicroseconds;
}

class State {
    int f, g, node, parent;

    State(int f, int g, int node, int parent) {
        this.f = f;
        this.g = g;
        this.node = node;
        this.parent = parent;
    }
}

public class MedicalEmergencyRoutePlanning {

    static class CityRoadNetwork {
        private final String[] intersections = {
            "Ambulance Station",
            "Highway Exit",
            "Central Square",
            "Old Town",
            "Market Road",
            "River Bridge",
            "Metro Junction",
            "City Hospital",
            "Isolated Island"
        };

        private final List<List<Road>> adj = new ArrayList<>();

        private final int[] heuristic = {
            16, 10, 12, 14, 8, 9, 4, 0, 999
        };

        CityRoadNetwork() {
            for (int i = 0; i < intersections.length; i++) {
                adj.add(new ArrayList<>());
            }

            addRoad(0, 1, 15);
            addRoad(0, 2, 4);
            addRoad(0, 3, 6);
            addRoad(1, 7, 25);
            addRoad(2, 4, 5);
            addRoad(2, 5, 12);
            addRoad(3, 4, 7);
            addRoad(3, 5, 8);
            addRoad(4, 6, 4);
            addRoad(5, 7, 10);
            addRoad(6, 7, 5);
        }

        void addRoad(int u, int v, int cost) {
            adj.get(u).add(new Road(v, cost));
            adj.get(v).add(new Road(u, cost));
        }

        int size() {
            return intersections.length;
        }

        String getName(int id) {
            return intersections[id];
        }

        int getHeuristic(int node, int goal) {
            if (goal == 7) return heuristic[node];
            if (node == goal) return 0;
            return (node == 8 || goal == 8) ? 999 : 3;
        }

        void toggleRoadBlock(int u, int v) {
            boolean found = false;

            for (Road r : adj.get(u)) {
                if (r.to == v) {
                    r.blocked = !r.blocked;
                    found = true;
                }
            }

            for (Road r : adj.get(v)) {
                if (r.to == u) {
                    r.blocked = !r.blocked;
                }
            }

            if (found) {
                System.out.println("  -> Road between " + getName(u)
                        + " and " + getName(v) + " toggled.");
            } else {
                System.out.println("  -> No direct road between those intersections.");
            }
        }

        void resetAllRoads() {
            for (List<Road> roads : adj) {
                for (Road r : roads) {
                    r.blocked = false;
                }
            }
            System.out.println("  -> All city roads reopened.");
        }

        void displayNetwork(int start, int goal, int deadline) {
            System.out.println("\n=================== CITY ROAD NETWORK ====================");
            System.out.println("Start: [" + start + "] " + getName(start)
                    + " | Goal: [" + goal + "] " + getName(goal)
                    + " | Critical Window: " + deadline + " min\n");

            System.out.printf("%-27s %-13s %s%n",
                    "Intersection (ID)", "h(n) (min)", "Connected Roads (Cost in min)");
            System.out.println("-".repeat(85));

            for (int i = 0; i < size(); i++) {
                System.out.printf("%-27s %-13d ",
                        "[" + i + "] " + getName(i),
                        getHeuristic(i, goal));

                if (adj.get(i).isEmpty()) {
                    System.out.print("(Isolated - No Roads)");
                }

                for (int j = 0; j < adj.get(i).size(); j++) {
                    Road r = adj.get(i).get(j);
                    if (j > 0) System.out.print(", ");

                    System.out.print(getName(r.to) + "(" + r.travelCost
                            + "m" + (r.blocked ? ", CLOSED" : "") + ")");
                }
                System.out.println();
            }

            System.out.println("==========================================================");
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

        int computePathCost(List<Integer> path) {
            int total = 0;

            for (int i = 0; i + 1 < path.size(); i++) {
                int u = path.get(i);
                int v = path.get(i + 1);

                for (Road r : adj.get(u)) {
                    if (r.to == v && !r.blocked) {
                        total += r.travelCost;
                        break;
                    }
                }
            }

            return total;
        }

        int getOptimalCost(int start, int goal) {
            int n = size();
            int[] dist = new int[n];
            Arrays.fill(dist, Integer.MAX_VALUE);

            PriorityQueue<int[]> pq =
                    new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));

            dist[start] = 0;
            pq.add(new int[]{0, start});

            while (!pq.isEmpty()) {
                int[] current = pq.poll();
                int d = current[0];
                int u = current[1];

                if (d > dist[u]) continue;

                for (Road r : adj.get(u)) {
                    if (!r.blocked && d + r.travelCost < dist[r.to]) {
                        dist[r.to] = d + r.travelCost;
                        pq.add(new int[]{dist[r.to], r.to});
                    }
                }
            }

            return dist[goal];
        }

        EmergencyResult finishResult(
                EmergencyResult res, int start, int goal, int deadline,
                int[] parent) {

            if (res.goalReached) {
                res.path = reconstructPath(start, goal, parent);
                res.hops = res.path.size() - 1;
                res.totalCost = computePathCost(res.path);

                int optimal = getOptimalCost(start, goal);
                res.isOptimalCost = (res.totalCost == optimal);
                res.withinDeadline = (res.totalCost <= deadline);
            } else {
                res.note = "Hospital unreachable (all paths blocked or isolated).";
            }

            return res;
        }

        EmergencyResult runBFS(int start, int goal, int deadline) {
            long t0 = System.nanoTime();

            EmergencyResult res = new EmergencyResult();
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

                for (Road r : adj.get(u)) {
                    if (!r.blocked && !visited[r.to]) {
                        visited[r.to] = true;
                        visitedCount++;
                        parent[r.to] = u;
                        q.add(r.to);
                    }
                }

                res.peakMemoryNodes = Math.max(
                        res.peakMemoryNodes, q.size() + visitedCount);
            }

            res.timeMicroseconds = (System.nanoTime() - t0) / 1000.0;

            finishResult(res, start, goal, deadline, parent);

            if (res.goalReached) {
                res.note = res.isOptimalCost
                        ? "Found optimal cost route."
                        : "Ignores road weights! Selected a route costing "
                        + res.totalCost + " min instead of "
                        + getOptimalCost(start, goal) + " min.";
            }

            return res;
        }

        EmergencyResult runUCS(int start, int goal, int deadline) {
            long t0 = System.nanoTime();

            EmergencyResult res = new EmergencyResult();
            res.algorithm = "Uniform Cost Search (UCS)";
            res.type = "Uninformed (Weighted)";

            int n = size();
            int[] bestG = new int[n];
            int[] parent = new int[n];
            boolean[] closed = new boolean[n];

            Arrays.fill(bestG, Integer.MAX_VALUE);
            Arrays.fill(parent, -1);

            PriorityQueue<State> pq = new PriorityQueue<>(
                    Comparator.comparingInt((State s) -> s.g)
                            .thenComparingInt(s -> s.node));

            bestG[start] = 0;
            pq.add(new State(0, 0, start, -1));

            int closedCount = 0;

            while (!pq.isEmpty()) {
                State s = pq.poll();
                int u = s.node;

                if (closed[u]) continue;

                closed[u] = true;
                closedCount++;
                parent[u] = s.parent;
                res.nodesExpanded++;

                res.peakMemoryNodes = Math.max(
                        res.peakMemoryNodes, pq.size() + closedCount);

                if (u == goal) {
                    res.goalReached = true;
                    break;
                }

                for (Road r : adj.get(u)) {
                    if (!r.blocked && !closed[r.to]) {
                        int newCost = s.g + r.travelCost;

                        if (newCost < bestG[r.to]) {
                            bestG[r.to] = newCost;
                            pq.add(new State(newCost, newCost, r.to, u));
                        }
                    }
                }

                res.peakMemoryNodes = Math.max(
                        res.peakMemoryNodes, pq.size() + closedCount);
            }

            res.timeMicroseconds = (System.nanoTime() - t0) / 1000.0;
            finishResult(res, start, goal, deadline, parent);

            if (res.goalReached) {
                res.note = "Finds a minimum travel-time route without using a heuristic.";
            }

            return res;
        }

        EmergencyResult runGreedy(int start, int goal, int deadline) {
            long t0 = System.nanoTime();

            EmergencyResult res = new EmergencyResult();
            res.algorithm = "Greedy Best-First Search";
            res.type = "Informed (Heuristic)";

            int n = size();
            boolean[] visited = new boolean[n];
            int[] parent = new int[n];
            Arrays.fill(parent, -1);

            PriorityQueue<State> pq = new PriorityQueue<>(
                    Comparator.comparingInt((State s) -> s.f)
                            .thenComparingInt(s -> s.node));

            pq.add(new State(getHeuristic(start, goal), 0, start, -1));

            int visitedCount = 0;

            while (!pq.isEmpty()) {
                State s = pq.poll();
                int u = s.node;

                if (visited[u]) continue;

                visited[u] = true;
                visitedCount++;
                parent[u] = s.parent;
                res.nodesExpanded++;

                res.peakMemoryNodes = Math.max(
                        res.peakMemoryNodes, pq.size() + visitedCount);

                if (u == goal) {
                    res.goalReached = true;
                    break;
                }

                for (Road r : adj.get(u)) {
                    if (!r.blocked && !visited[r.to]) {
                        int h = getHeuristic(r.to, goal);
                        pq.add(new State(h, 0, r.to, u));
                    }
                }

                res.peakMemoryNodes = Math.max(
                        res.peakMemoryNodes, pq.size() + visitedCount);
            }

            res.timeMicroseconds = (System.nanoTime() - t0) / 1000.0;
            finishResult(res, start, goal, deadline, parent);

            if (res.goalReached) {
                res.note = res.isOptimalCost
                        ? "Reached an optimal route in this test."
                        : "Misled by the low heuristic at Highway Exit. "
                        + "Route cost: " + res.totalCost + " min; optimal: "
                        + getOptimalCost(start, goal) + " min.";
            }

            return res;
        }

        EmergencyResult runAStar(int start, int goal, int deadline) {
            long t0 = System.nanoTime();

            EmergencyResult res = new EmergencyResult();
            res.algorithm = "A* Search";
            res.type = "Informed (Heuristic)";

            int n = size();
            int[] bestG = new int[n];
            int[] parent = new int[n];
            boolean[] closed = new boolean[n];

            Arrays.fill(bestG, Integer.MAX_VALUE);
            Arrays.fill(parent, -1);

            PriorityQueue<State> pq = new PriorityQueue<>(
                    Comparator.comparingInt((State s) -> s.f)
                            .thenComparingInt(s -> s.g)
                            .thenComparingInt(s -> s.node));

            bestG[start] = 0;
            pq.add(new State(getHeuristic(start, goal), 0, start, -1));

            int closedCount = 0;

            while (!pq.isEmpty()) {
                State s = pq.poll();
                int u = s.node;

                if (closed[u]) continue;

                closed[u] = true;
                closedCount++;
                parent[u] = s.parent;
                res.nodesExpanded++;

                res.peakMemoryNodes = Math.max(
                        res.peakMemoryNodes, pq.size() + closedCount);

                if (u == goal) {
                    res.goalReached = true;
                    break;
                }

                for (Road r : adj.get(u)) {
                    if (!r.blocked && !closed[r.to]) {
                        int newG = s.g + r.travelCost;

                        if (newG < bestG[r.to]) {
                            bestG[r.to] = newG;
                            int newF = newG + getHeuristic(r.to, goal);
                            pq.add(new State(newF, newG, r.to, u));
                        }
                    }
                }

                res.peakMemoryNodes = Math.max(
                        res.peakMemoryNodes, pq.size() + closedCount);
            }

            res.timeMicroseconds = (System.nanoTime() - t0) / 1000.0;
            finishResult(res, start, goal, deadline, parent);

            if (res.goalReached) {
                res.note = "Uses g(n) + h(n) to find the fastest route.";
            }

            return res;
        }

        void printResult(EmergencyResult res, int deadline) {
            System.out.println("\n------------------------------------------------------------");
            System.out.println("Algorithm       : " + res.algorithm + " [" + res.type + "]");

            if (!res.goalReached) {
                System.out.println("Goal Status     : [GOAL MISSED] Hospital could not be reached!");
            } else {
                System.out.print("Goal Status     : [REACHED HOSPITAL] ");

                if (!res.withinDeadline) {
                    System.out.println("WARNING: MISSED EMERGENCY DEADLINE ("
                            + res.totalCost + " > " + deadline + " min)!");
                } else if (!res.isOptimalCost) {
                    System.out.println("SUBOPTIMAL (Missed fastest route!)");
                } else {
                    System.out.println("OPTIMAL & ON TIME!");
                }

                System.out.print("Route Taken     : ");
                for (int i = 0; i < res.path.size(); i++) {
                    System.out.print(getName(res.path.get(i)));
                    if (i + 1 < res.path.size()) System.out.print(" -> ");
                }

                System.out.println();
                System.out.println("Total Cost      : " + res.totalCost
                        + " minutes (" + res.hops + " roads)");
            }

            System.out.println("Nodes Expanded  : " + res.nodesExpanded);
            System.out.println("Peak Memory     : " + res.peakMemoryNodes + " nodes");
            System.out.printf("Execution Time  : %.2f us%n", res.timeMicroseconds);
            System.out.println("Analysis Note   : " + res.note);
            System.out.println("------------------------------------------------------------");
        }

        void compareAll(int start, int goal, int deadline) {
            List<EmergencyResult> results = Arrays.asList(
                    runBFS(start, goal, deadline),
                    runUCS(start, goal, deadline),
                    runGreedy(start, goal, deadline),
                    runAStar(start, goal, deadline)
            );

            System.out.println("\n================ EMERGENCY ROUTE COMPARISON ================");
            System.out.println("Dispatch: " + getName(start) + " ---> "
                    + getName(goal) + " (Deadline: " + deadline + " min)\n");

            System.out.printf("%-28s %-19s %-11s %-10s %-9s %s%n",
                    "Algorithm", "Goal / Deadline", "Cost(min)",
                    "Expanded", "Optimal?", "Time(us)");
            System.out.println("-".repeat(100));

            for (EmergencyResult r : results) {
                String status;

                if (!r.goalReached) {
                    status = "MISSED";
                } else if (!r.withinDeadline) {
                    status = "MISSED DEADLINE";
                } else {
                    status = "ON TIME";
                }

                String cost = r.goalReached
                        ? String.valueOf(r.totalCost) : "-";
                String optimal = r.goalReached
                        ? (r.isOptimalCost ? "YES" : "NO") : "NO";

                System.out.printf("%-28s %-19s %-11s %-10d %-9s %.2f%n",
                        r.algorithm, status, cost, r.nodesExpanded,
                        optimal, r.timeMicroseconds);
            }

            System.out.println("-".repeat(100));
            System.out.println("\nDetailed Paths:");

            for (EmergencyResult r : results) {
                System.out.print(" * " + r.algorithm + ": ");

                if (!r.goalReached) {
                    System.out.println("[MISSED GOAL] " + r.note);
                } else {
                    for (int i = 0; i < r.path.size(); i++) {
                        System.out.print(getName(r.path.get(i)));
                        if (i + 1 < r.path.size()) System.out.print(" -> ");
                    }
                    System.out.println(" (" + r.totalCost + " min)");
                }
            }

            System.out.println("============================================================");
        }

        void showBestAlgorithmAdvisor() {
            System.out.println("\n=========== WHICH ALGORITHM IS BETTER? ===========");
            System.out.println("RECOMMENDED: A* SEARCH\n");
            System.out.println("1. OPTIMALITY:");
            System.out.println("   - BFS ignores travel-time weights.");
            System.out.println("   - Greedy may be misled by a low heuristic value.");
            System.out.println("   - UCS and A* find the fastest route in the default network.");
            System.out.println("\n2. EFFICIENCY:");
            System.out.println("   - UCS searches using accumulated travel cost g(n).");
            System.out.println("   - A* uses both g(n) and estimated remaining cost h(n).");
            System.out.println("   - A* can guide the search toward the hospital efficiently.");
            System.out.println("\nA* is recommended when its heuristic is admissible.");
            System.out.println("==================================================");
        }
    }

    static int readInt(String prompt, int min, int max) {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print(prompt);

            if (sc.hasNextInt()) {
                int value = sc.nextInt();

                if (value >= min && value <= max) {
                    return value;
                }
            } else {
                sc.next();
            }

            System.out.println("Invalid input. Enter a number between "
                    + min + " and " + max + ".");
        }
    }

    public static void main(String[] args) {
        CityRoadNetwork city = new CityRoadNetwork();

        int startNode = 0;
        int goalNode = 7;
        int deadline = 25;

        while (true) {
            System.out.println("\n==========================================================");
            System.out.println("  PROBLEM 2: MEDICAL EMERGENCY ROUTE PLANNING");
            System.out.println("==========================================================");

            System.out.println("Active Dispatch: [" + startNode + "] "
                    + city.getName(startNode) + " --> [" + goalNode + "] "
                    + city.getName(goalNode) + " (Deadline: "
                    + deadline + " min)");

            System.out.println("----------------------------------------------------------");
            System.out.println("1. Display City Road Network & Heuristic Values");
            System.out.println("2. Run BFS");
            System.out.println("3. Run Uniform Cost Search (UCS)");
            System.out.println("4. Run Greedy Best-First Search");
            System.out.println("5. Run A* Search");
            System.out.println("6. Compare All 4 Algorithms");
            System.out.println("7. Which Algorithm is Better? (Advisor)");
            System.out.println("8. Test Custom Start/Goal, Deadline & Road Closures");
            System.out.println("0. Exit");
            System.out.println("----------------------------------------------------------");

            int choice = readInt("Enter your choice (0-8): ", 0, 8);

            switch (choice) {
                case 0:
                    System.out.println("Exiting Medical Emergency Route Planner. Stay safe!");
                    return;

                case 1:
                    city.displayNetwork(startNode, goalNode, deadline);
                    break;

                case 2:
                    city.printResult(
                            city.runBFS(startNode, goalNode, deadline), deadline);
                    break;

                case 3:
                    city.printResult(
                            city.runUCS(startNode, goalNode, deadline), deadline);
                    break;

                case 4:
                    city.printResult(
                            city.runGreedy(startNode, goalNode, deadline), deadline);
                    break;

                case 5:
                    city.printResult(
                            city.runAStar(startNode, goalNode, deadline), deadline);
                    break;

                case 6:
                    city.compareAll(startNode, goalNode, deadline);
                    break;

                case 7:
                    city.showBestAlgorithmAdvisor();
                    break;

                case 8:
                    System.out.println("\n--- TEST SCENARIOS ---");
                    System.out.println("1. Change Start & Goal");
                    System.out.println("2. Change Emergency Deadline");
                    System.out.println("3. Block / Reopen a City Road");
                    System.out.println("4. Reset Defaults");

                    int sub = readInt("Select test option (1-4): ", 1, 4);

                    if (sub == 1) {
                        city.displayNetwork(startNode, goalNode, deadline);
                        startNode = readInt("Enter Start ID (0-8): ", 0, 8);
                        goalNode = readInt("Enter Goal ID (0-8): ", 0, 8);
                    } else if (sub == 2) {
                        deadline = readInt(
                                "Enter deadline in minutes (5-120): ", 5, 120);
                    } else if (sub == 3) {
                        city.displayNetwork(startNode, goalNode, deadline);
                        int u = readInt("Enter first intersection ID (0-8): ", 0, 8);
                        int v = readInt("Enter second intersection ID (0-8): ", 0, 8);
                        city.toggleRoadBlock(u, v);
                    } else {
                        startNode = 0;
                        goalNode = 7;
                        deadline = 25;
                        city.resetAllRoads();
                    }
                    break;
            }
        }
    }
}
