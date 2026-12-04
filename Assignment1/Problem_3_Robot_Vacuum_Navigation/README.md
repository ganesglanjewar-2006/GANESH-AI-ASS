
# Problem 3: Smart Home Robot Vacuum Cleaner Navigation

## Aim
To implement and compare uninformed and informed search algorithms for navigating a robot vacuum cleaner through a smart home environment while minimizing movement and battery consumption.

## Programming Language
Java

## Algorithms Implemented
1. Breadth-First Search (BFS)
2. Depth-First Search (DFS)
3. Greedy Best-First Search
4. A* Search

## Problem Description
The smart home is represented as an undirected graph.

- Rooms represent nodes.
- Doors represent edges.
- Locked doors cannot be crossed.
- Each door crossing consumes one unit of battery.
- The robot must reach the Target Room within its battery budget.

## Default Configuration
- Start: Charging Station (Node 0)
- Goal: Target Room (Node 8)
- Battery budget: 4 moves
- Optimal path length: 4 moves

## Features
- Display the smart home graph and heuristic values.
- Execute BFS, DFS, Greedy Best-First and A*.
- Compare explored nodes, memory usage and execution time.
- Display the route and number of moves.
- Check battery availability.
- Change start and goal rooms.
- Change the battery budget.
- Execute Depth-Limited DFS.
- Lock and unlock doors.
- Test unreachable rooms using Locked Attic.
- Reset the home layout to default.

## Compilation and Execution

Compile:
javac RobotVacuumNavigation.java

Run:
java RobotVacuumNavigation

## Expected Result
BFS finds a shortest path of 4 moves.

DFS explores the Guest Room branch first and finds a longer path of 5 moves, exceeding the default battery budget.

Greedy Best-First Search and A* find the 4-move route in the default layout.

## Algorithm Comparison

- BFS: Complete and optimal for an unweighted graph.
- DFS: May find a longer path and is not guaranteed to be optimal.
- Greedy Best-First: Uses heuristic information but is not guaranteed to find an optimal path.
- A*: Uses actual path cost and heuristic information to find an optimal path when the heuristic is admissible and the implementation assumptions are satisfied.

## Conclusion
This experiment demonstrates how search algorithms can be applied to robot navigation. A* is suitable for this smart home environment because it combines actual path cost and estimated remaining distance to guide the robot toward the target while minimizing battery consumption.
