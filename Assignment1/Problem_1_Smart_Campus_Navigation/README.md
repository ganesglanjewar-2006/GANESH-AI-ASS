
# Smart Campus Navigation System

## 1. Aim

To implement and compare uninformed and informed search algorithms for finding routes between different locations on a campus using a weighted graph.

The project demonstrates how BFS, DFS, Depth-Limited DFS, Greedy Best-First Search, and A* Search work in a real-world campus navigation scenario.

## 2. Problem Statement

Design a Smart Campus Navigation System that finds routes between different campus locations.

The campus is represented as a weighted, undirected graph where:
- Vertices represent campus locations.
- Edges represent walking paths.
- Edge weights represent distances in meters.
- Blocked edges represent unavailable walking paths.
- Heuristic values estimate the remaining distance to the goal.

The system compares different search algorithms based on route distance, number of hops, nodes expanded, execution time, and optimality.

## 3. Campus Locations

| ID | Location |
|---|---|
| 0 | Hostel |
| 1 | Cafeteria |
| 2 | Sports Complex |
| 3 | Academic Block |
| 4 | Auditorium |
| 5 | Library |
| 6 | Research Annex |

Research Annex is intentionally disconnected to test unsuccessful search scenarios.

## 4. Algorithms Implemented

### 1. Breadth-First Search (BFS)
- Explores nodes level by level.
- Uses a Queue data structure.
- Guarantees the minimum number of edges (hops).
- Does not guarantee the shortest weighted distance.

### 2. Depth-First Search (DFS)
- Explores one branch deeply before backtracking.
- Uses a Stack data structure.
- Does not guarantee an optimal path.
- Uses less frontier memory than BFS in many cases.

### 3. Depth-Limited DFS
- DFS with a predefined maximum search depth.
- Prevents exploration beyond the specified depth.
- May fail to reach the goal if the depth limit is too small.

### 4. Greedy Best-First Search
- Uses heuristic values to select the next node.
- Expands the node with the lowest estimated distance to the goal.
- Uses a Priority Queue.
- Does not guarantee the shortest path because it ignores the actual path cost.

### 5. A* Search
- Combines actual path cost and estimated remaining cost.
- Uses the evaluation function:

  f(n) = g(n) + h(n)

Where:
- g(n) = Actual distance from the start node.
- h(n) = Estimated distance from the current node to the goal.
- f(n) = Estimated total path cost.

A* finds an optimal path when the heuristic satisfies the required admissibility and consistency conditions.

## 5. Data Structures Used

- ArrayList: Stores graph adjacency lists.
- Queue: Used in BFS.
- Stack: Used in DFS.
- PriorityQueue: Used in Greedy and A*.
- Arrays: Store visited states, parent nodes, and heuristic values.
- Scanner: Accepts user input.

## 6. Features

1. Display the complete campus graph.
2. Display heuristic values for each location.
3. Execute BFS.
4. Execute DFS.
5. Execute Depth-Limited DFS.
6. Execute Greedy Best-First Search.
7. Execute A* Search.
8. Compare all four main algorithms.
9. Calculate total route distance.
10. Calculate the number of hops.
11. Display expanded nodes.
12. Measure execution time.
13. Block and unblock campus walkways.
14. Change start and goal locations.
15. Test unreachable goal scenarios.
16. Display the best algorithm recommendation.

## 7. Default Test Case

Start Location: Hostel (0)

Goal Location: Library (5)

Expected optimal route:

Hostel -> Cafeteria -> Academic Block -> Library

Total Distance:

120 + 150 + 100 = 370 meters

Total Hops: 3

## 8. Sample Input

6
0

## 9. Sample Output

================ ALGORITHM COMPARISON ================

Route Query: Hostel ---> Library

Algorithm: Breadth-First Search (BFS)
Goal Status: REACHED
Route: Hostel -> Sports Complex -> Library
Distance: 700 meters
Hops: 2

Algorithm: Depth-First Search (DFS)
Goal Status: REACHED
Distance: Depends on traversal order

Algorithm: Greedy Best-First Search
Goal Status: REACHED
Route: Hostel -> Cafeteria -> Academic Block -> Library
Distance: 370 meters
Hops: 3

Algorithm: A* Search
Goal Status: REACHED
Route: Hostel -> Cafeteria -> Academic Block -> Library
Distance: 370 meters
Hops: 3

Note: Execution time and expanded-node counts depend on the system and implementation.

## 10. Complexity Analysis

Let:
- V = Number of vertices.
- E = Number of edges.

| Algorithm | Time Complexity | Space Complexity |
|---|---|---|
| BFS | O(V + E) | O(V) |
| DFS | O(V + E) | O(V) |
| Depth-Limited DFS | O(V + E) | O(V) |
| Greedy Best-First | O((V + E) log V) | O(V + E) |
| A* Search | O((V + E) log V) | O(V + E) |

Note: These are standard graph-search bounds under suitable implementation assumptions. Priority-queue implementations may hold duplicate entries.

## 11. How to Compile and Run

### Step 1: Install Java

Install JDK 17 or later.

### Step 2: Save the Java file

Save the source code as:

SmartCampusNavigation.java

### Step 3: Open Terminal

Navigate to the project directory.

### Step 4: Compile

javac SmartCampusNavigation.java

### Step 5: Execute

java SmartCampusNavigation

## 12. Conclusion

The Smart Campus Navigation System successfully demonstrates the implementation of uninformed and informed search algorithms using Java.

BFS finds routes with the minimum number of hops, while DFS explores paths using depth-first traversal.

Greedy Best-First Search uses heuristic information to guide the search, whereas A* combines actual path cost and estimated remaining distance.

For the default weighted campus navigation problem, A* is the preferred algorithm because it finds the shortest-distance route when the heuristic conditions are satisfied.

This project demonstrates the practical applications of graph search algorithms in real-world navigation systems.
