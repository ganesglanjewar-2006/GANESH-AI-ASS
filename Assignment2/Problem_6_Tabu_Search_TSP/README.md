
# Problem 6: Tabu Search for 6-City Travelling Salesman Problem

## Aim
To implement and compare Hill Climbing and Tabu Search algorithms for solving the Travelling Salesman Problem (TSP).

## Algorithms Implemented
1. Steepest-Ascent Hill Climbing
2. Tabu Search

## Technologies Used
- Programming Language: Java
- Data Structures: Arrays, Deque, ArrayDeque
- IDE: VS Code

## Problem Description
The Travelling Salesman Problem requires finding a minimum-distance tour that visits every city exactly once and returns to the starting city.

This assignment considers six cities:

1. Pune
2. Mumbai
3. Nashik
4. Shirdi
5. Satara
6. Kolhapur

The distance between each pair of cities is represented using a symmetric distance matrix in kilometres.

The tour starts and ends at Pune.

## Features
- Display the city distance matrix.
- Display the initial tour.
- Calculate the exact global optimum using permutations.
- Implement Steepest-Ascent Hill Climbing.
- Implement Tabu Search.
- Maintain a Tabu List to prevent cycling.
- Apply the Aspiration Criterion.
- Configure Tabu Tenure and maximum iterations.
- Compare Hill Climbing and Tabu Search.
- Display tour cost and execution time.

## Algorithms

### 1. Hill Climbing
Hill Climbing searches neighbouring solutions and selects the best improving solution.

It continues until no better neighbouring solution is available.

Limitation: It can get stuck at a local optimum.

### 2. Tabu Search
Tabu Search improves local search by maintaining a short-term memory called the Tabu List.

It can accept non-improving moves to escape local optima.

Important concepts:
- Tabu List: Stores recently used moves.
- Tabu Tenure: Determines how long a move remains forbidden.
- Aspiration Criterion: Allows a tabu move if it produces a solution better than the global best.

## Initial Configuration

- Initial tour: Pune → Mumbai → Nashik → Shirdi → Satara → Kolhapur → Pune
- Initial tour cost: 1376 km
- Default Tabu Tenure: 3
- Default Maximum Iterations: 12

## How to Compile and Run

Open the terminal in the project directory.

```bash
javac TSPSolver.java
java TSPSolver
```

## Expected Results

| Measurement | Expected Value |
|---|---:|
| Number of cities | 6 |
| Initial tour cost | 1376 km |
| Hill Climbing local optimum | 681 km |
| Global optimum | 566 km |
| Permutations checked | 120 |

Note: The global optimum is calculated independently by checking all possible tours while keeping Pune fixed. Tabu Search results depend on its tenure and iteration budget.

## Complexity Analysis

Let n represent the number of cities.

| Algorithm | Time Complexity | Space Complexity |
|---|---|---|
| Hill Climbing | O(n^3) per iteration | O(n) |
| Tabu Search | O(I × n^3) | O(T + n) |
| Exact permutation search | O((n-1)! × n) | O(n) auxiliary space |

Where:
- I = Maximum number of Tabu Search iterations.
- T = Tabu Tenure.
- n = Number of cities.

## Conclusion
The assignment demonstrates how local search algorithms solve optimization problems. Hill Climbing improves the current solution but can get trapped in a local optimum. Tabu Search uses memory and the Aspiration Criterion to explore additional solutions and potentially find a better tour. The exact optimum provides a benchmark for evaluating both algorithms.
