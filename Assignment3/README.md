
# Assignment 3: CSP Map Coloring Problem

## 1. Aim

To implement and compare Constraint Satisfaction Problem (CSP) solving techniques using the Map Coloring Problem.

The objective is to assign colors to four regions such that no two adjacent regions have the same color.

## 2. Problem Statement

Consider four regions: A, B, C, and D.

Each region must be assigned one color from the available domain:

- Red
- Green
- Blue

The coloring must satisfy all adjacency constraints.

## 3. Technologies Used

- Programming Language: Java
- Concepts: Constraint Satisfaction Problem (CSP)
- Algorithms:
  1. Plain Backtracking
  2. Backtracking with Forward Checking
  3. Backtracking with Forward Checking and MRV

## 4. Variables and Domains

### Variables

X = {A, B, C, D}

### Domains

D = {Red, Green, Blue}

### Constraints

The following conditions must be satisfied:

- A != B
- A != C
- B != C
- B != D
- C != D

Adjacent regions must have different colors.

## 5. Constraint Graph

```text
        A
       / \
      B---C
       \ /
        D
```

Edges represent the constraints between adjacent regions.

The graph contains five constraints:
A-B, A-C, B-C, B-D, and C-D.

## 6. Algorithms Implemented

### 1. Plain Backtracking

- Assigns a color to one variable at a time.
- Checks whether the assignment satisfies the constraints.
- If a conflict occurs, it goes back and tries another color.
- Does not maintain reduced domains for future variables.

### 2. Backtracking with Forward Checking

- Works like ordinary backtracking.
- After assigning a color, removes that color from the domains of neighboring unassigned variables.
- Detects domain wipeouts early.
- Avoids exploring branches that cannot produce a solution.

### 3. Backtracking with Forward Checking and MRV

- Uses Forward Checking to reduce available domains.
- Uses the Minimum Remaining Values (MRV) heuristic.
- Selects the unassigned variable with the fewest remaining valid colors.
- Helps detect difficult variables early and can reduce unnecessary search.

## 7. Program Features

1. Display CSP formulation.
2. Display variables, domains, and constraints.
3. Run Plain Backtracking with execution trace.
4. Run Backtracking with Forward Checking.
5. Run Backtracking with Forward Checking and MRV.
6. Compare all three algorithms.
7. Display assignments and backtracks.
8. Measure execution time.
9. Test unsatisfiable CSP scenarios.
10. Reset the problem to its default configuration.

## 8. Expected Output

### Default Problem

With three colors and five constraints, a valid solution exists.

One possible solution is:

| Region | Color |
|---|---|
| A | Red |
| B | Green |
| C | Blue |
| D | Red |

### Goal Missed Scenario 1: Two Colors

When the domain is changed to:

{Red, Green}

No valid solution exists because A, B, and C form a triangle. Three mutually adjacent regions require three different colors.

### Goal Missed Scenario 2: Additional Constraint

When the constraint A != D is added, the graph becomes a complete graph K4.

A complete graph of four vertices requires at least four different colors.

Therefore, a solution is impossible with only three colors.

## 9. Performance Comparison

The program compares the following performance metrics:

| Metric | Description |
|---|---|
| Assignments | Total color assignments attempted |
| Backtracks | Number of times the algorithm reverses an assignment |
| Execution Time | Time taken to find a solution or establish failure |
| Goal Status | Whether a valid solution was found |

Forward Checking and MRV can improve search efficiency by reducing unnecessary exploration.

Actual execution time and search counts depend on variable ordering and the implementation.

## 10. How to Execute

### Step 1: Open the project folder

Open the terminal in the folder containing `FourRegionCSP.java`.

### Step 2: Compile the program

```bash
javac FourRegionCSP.java
```

### Step 3: Run the program

```bash
java FourRegionCSP
```

## 11. Menu Options

| Option | Operation |
|---|---|
| 1 | Display CSP Formulation |
| 2 | Run Plain Backtracking |
| 3 | Run Backtracking + Forward Checking |
| 4 | Run Backtracking + Forward Checking + MRV |
| 5 | Compare All Three Algorithms |
| 6 | Test Goal Missed Scenarios |
| 0 | Exit |

## 12. Conclusion

The Four-Region Map Coloring Problem demonstrates how Constraint Satisfaction Problems can be solved using search algorithms.

Plain Backtracking solves the problem by trying different color assignments.

Forward Checking improves the search process by removing invalid colors from neighboring domains.

MRV improves variable selection by choosing the most constrained unassigned variable first.

Combining Backtracking, Forward Checking, and MRV provides a more informed CSP-solving strategy and can reduce unnecessary search.

The experiment also demonstrates how additional constraints or smaller domains can make a CSP unsatisfiable.
