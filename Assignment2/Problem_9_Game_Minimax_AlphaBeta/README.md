
# Problem 9: Minimax, Alpha-Beta Pruning and Quiescence Search

## Aim
To implement and compare Minimax, Alpha-Beta Pruning, and Quiescence Search using a binary game tree.

## Technologies Used
- Programming Language: Java
- Data Structures: Arrays
- IDE: VS Code

## Problem Description
The program uses a binary game tree of depth 4 containing 16 leaf nodes.

The MAX player tries to maximize the evaluation score, while the MIN player tries to minimize it.

One leaf contains a tactical situation that causes the Horizon Effect.

## Algorithms Implemented

### 1. Minimax
Minimax evaluates the game tree recursively. MAX selects the maximum value and MIN selects the minimum value.

### 2. Alpha-Beta Pruning
Alpha-Beta improves Minimax by removing branches that cannot affect the final decision.

- Alpha: Best value found so far for MAX.
- Beta: Best value found so far for MIN.
- Pruning: Stops exploring unnecessary branches when beta <= alpha.

### 3. Quiescence Search
Quiescence Search extends the evaluation of unstable positions beyond the normal search depth.

It helps prevent the Horizon Effect by evaluating important tactical events before deciding on a move.

## Features
- Display the depth-4 game tree leaf values.
- Run Minimax.
- Run Alpha-Beta Pruning.
- Run Alpha-Beta with Quiescence.
- Display pruning information.
- Count evaluated nodes.
- Count pruned branches.
- Count quiescence extensions.
- Compare all three methods.

## Horizon Effect
The Horizon Effect occurs when a search algorithm stops at a fixed depth and misses an important event just beyond that depth.

In this assignment, leaf 4 has a static evaluation of +5 but its extended evaluation is -9.

Quiescence Search detects this tactical change.

## How to Compile and Run

```bash
javac GameTreeSearch.java
java GameTreeSearch
```

## Expected Results

| Method | Root Move | Evaluation |
|---|---|---:|
| Minimax (Depth 4) | Left | 5 |
| Alpha-Beta (Depth 4) | Left | 5 |
| Alpha-Beta + Quiescence | Right | 4 |

## Complexity Analysis

Let b represent the branching factor and d represent the search depth.

| Algorithm | Time Complexity | Space Complexity |
|---|---|---|
| Minimax | O(b^d) | O(d) |
| Alpha-Beta | O(b^d) worst case | O(d) |
| Alpha-Beta | O(b^(d/2)) best case | O(d) |
| Quiescence Search | Depends on extensions | Depends on extension depth |

## Conclusion
This assignment demonstrates how game-tree search algorithms select moves. Minimax evaluates all possible branches. Alpha-Beta Pruning reduces unnecessary exploration while preserving the Minimax result. Quiescence Search extends unstable positions and helps avoid the Horizon Effect.
