
# Problem 7: CSP Map Coloring

## Aim
To implement a Constraint Satisfaction Problem (CSP) for map coloring and compare Plain Backtracking, Forward Checking, and Minimum Remaining Values (MRV).

## Technologies Used
- Programming Language: Java
- Data Structures: Arrays, Lists
- IDE: VS Code

## Problem Description
The problem involves coloring seven regions so that no two adjacent regions have the same color.

### Regions
1. North
2. South
3. East
4. Central
5. Coastal
6. Highland
7. West

### Available Colors
- Red
- Green
- Blue
- Yellow

The default configuration uses three colors.

## CSP Formulation

- Variables: Seven regions.
- Domain: Available colors.
- Constraints: Adjacent regions must have different colors.

Mathematically:

Xi != Xj

for every pair of adjacent regions.

## Algorithms Implemented

### 1. Plain Backtracking
Assigns colors to regions one by one and checks constraints. If a conflict occurs, it goes back and tries another color.

### 2. Backtracking with Forward Checking
After assigning a color, it removes that color from the domains of unassigned neighboring regions. If a domain becomes empty, it immediately backtracks.

### 3. Backtracking with Forward Checking and MRV
Uses the Minimum Remaining Values heuristic to select the unassigned region with the smallest remaining domain.

## Features
- Display CSP formulation.
- Display constraint graph adjacency.
- Run Plain Backtracking.
- Run Backtracking with Forward Checking.
- Run Backtracking with Forward Checking and MRV.
- Display assignments and backtracks.
- Display execution time.
- Compare all three methods.
- Change the number of available colors.
- Test satisfiable and unsatisfiable configurations.

## How to Compile and Run

```bash
javac MapColoringCSP.java
java MapColoringCSP
```

## Expected Results

| Number of Colors | Expected Result |
|---|---|
| 3 | Satisfiable |
| 2 | Unsatisfiable |
| 4 | Satisfiable |

## Complexity Analysis

Let:
- n = Number of regions.
- k = Number of available colors.

| Algorithm | Worst-Case Time Complexity |
|---|---|
| Plain Backtracking | O(k^n) |
| Forward Checking | O(k^n) |
| Forward Checking + MRV | O(k^n) |

Forward Checking and MRV improve practical search performance, but they do not eliminate the exponential worst-case complexity.

## Conclusion
This assignment demonstrates how Constraint Satisfaction Problems can solve map-coloring problems. Plain Backtracking checks assignments one by one. Forward Checking reduces unnecessary exploration by removing invalid domain values. MRV improves variable selection by choosing the most constrained region first.
