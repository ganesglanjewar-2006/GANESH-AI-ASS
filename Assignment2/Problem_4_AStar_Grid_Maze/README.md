
# Problem 4: A* 10x10 Grid Maze

## Aim
To implement and compare uninformed and informed search algorithms for finding a path from the starting position to the goal in a 10x10 grid maze.

## Algorithms Implemented
1. Breadth-First Search (BFS)
2. Greedy Best-First Search using Manhattan Distance
3. A* Search using Manhattan Distance
4. A* Search using Euclidean Distance

## Technologies Used
- Programming Language: Java
- Data Structures: Priority Queue, Arrays, Lists
- IDE: VS Code

## Problem Description
The program uses a 10x10 grid maze containing:
- S: Starting position
- G: Goal position
- .: Open path
- #: Wall
- +: Explored cell
- *: Final path

The robot starts at position (0,0) and must reach the goal at (9,8).

Each movement to an adjacent cell costs one step. The robot can move in four directions: up, down, left, and right.

## Heuristic Functions

### 1. Manhattan Distance
h(n) = |current row - goal row| + |current column - goal column|

### 2. Euclidean Distance
h(n) = sqrt((current row - goal row)^2 + (current column - goal column)^2)

## Features
- Display the 10x10 maze.
- Run BFS.
- Run Greedy Best-First Search.
- Run A* with Manhattan Distance.
- Run A* with Euclidean Distance.
- Display the explored nodes.
- Display the final path.
- Show path cost and execution time.
- Compare all four algorithms.
- Toggle the wall trap to test an unreachable goal.

## How to Compile and Run

Open the terminal in the project directory.

```bash
javac GridMaze.java
java GridMaze
```

## Expected Results

| Algorithm | Path Cost | Optimality |
|---|---:|---|
| BFS | 17 steps | Optimal |
| Greedy Best-First | 17 steps | Optimal for this maze |
| A* Manhattan | 17 steps | Optimal |
| A* Euclidean | 17 steps | Optimal |

Note: Execution time and expanded nodes may vary depending on the system and implementation.

## Complexity Analysis

Let V represent the number of open cells and E represent the number of valid connections.

| Algorithm | Time Complexity | Space Complexity |
|---|---|---|
| BFS | O(V + E) | O(V) |
| Greedy Best-First | O((V + E) log V) | O(V) |
| A* | O((V + E) log V) | O(V) |

## Conclusion
The assignment demonstrates how uninformed and informed search algorithms solve a grid-based pathfinding problem. BFS guarantees the shortest path in an unweighted maze. A* uses heuristic information to guide the search while maintaining optimality with an admissible heuristic. Greedy Best-First Search focuses on reaching the goal quickly but does not guarantee an optimal path.
