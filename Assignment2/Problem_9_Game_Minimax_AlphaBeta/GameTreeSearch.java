package Assignment2.Problem_9_Game_Minimax_AlphaBeta;


import java.util.*;

public class GameTreeSearch {

    private static final int DEPTH = 4;

    private final int[] leaves = {
        6, 7, 6, 8, 5, 8, -2, -1,
        4, 3, 4, 7, 3, 5, 3, 6
    };

    private final boolean[] isNoisy = {
        false, false, false, false,
        true, false, false, false,
        false, false, false, false,
        false, false, false, false
    };

    private final int[] quietScore = {
        6, 7, 6, 8, -9, 8, -2, -1,
        4, 3, 4, 7, 3, 5, 3, 6
    };

    // Result container
    static class Result {
        int score;
        int move;
        int nodes;
        int pruned;
        int qExt;
        double us;
    }

    // Evaluate leaf with optional quiescence extension
    private int evalLeaf(
        int idx,
        boolean useQ,
        Result result
    ) {

        if (useQ && isNoisy[idx]) {
            result.qExt++;
            return quietScore[idx];
        }

        return leaves[idx];
    }

    // Minimax algorithm
    private int minimaxRec(
        int depth,
        int leafIdx,
        boolean isMax,
        boolean useQ,
        Result result
    ) {

        result.nodes++;

        if (depth == DEPTH) {
            return evalLeaf(leafIdx, useQ, result);
        }

        int leftVal = minimaxRec(
            depth + 1,
            leafIdx * 2,
            !isMax,
            useQ,
            result
        );

        int rightVal = minimaxRec(
            depth + 1,
            leafIdx * 2 + 1,
            !isMax,
            useQ,
            result
        );

        if (depth == 0) {
            result.move = (leftVal >= rightVal) ? 0 : 1;
        }

        return isMax
            ? Math.max(leftVal, rightVal)
            : Math.min(leftVal, rightVal);
    }

    // Alpha-Beta pruning algorithm
    private int alphaBetaRec(
        int depth,
        int leafIdx,
        boolean isMax,
        int alpha,
        int beta,
        boolean useQ,
        Result result,
        boolean verbose
    ) {

        result.nodes++;

        if (depth == DEPTH) {
            return evalLeaf(leafIdx, useQ, result);
        }

        if (isMax) {

            int val = Integer.MIN_VALUE;

            for (int c = 0; c < 2; c++) {

                int childVal = alphaBetaRec(
                    depth + 1,
                    leafIdx * 2 + c,
                    false,
                    alpha,
                    beta,
                    useQ,
                    result,
                    verbose
                );

                if (childVal > val) {
                    val = childVal;

                    if (depth == 0) {
                        result.move = c;
                    }
                }

                alpha = Math.max(alpha, val);

                // Beta pruning
                if (beta <= alpha) {

                    if (c == 0) {
                        result.pruned++;

                        if (verbose) {
                            System.out.println(
                                "  [BETA PRUNE] at MAX node " +
                                "depth " + depth +
                                ": skipped right child"
                            );
                        }
                    }

                    break;
                }
            }

            return val;

        } else {

            int val = Integer.MAX_VALUE;

            for (int c = 0; c < 2; c++) {

                int childVal = alphaBetaRec(
                    depth + 1,
                    leafIdx * 2 + c,
                    true,
                    alpha,
                    beta,
                    useQ,
                    result,
                    verbose
                );

                val = Math.min(val, childVal);
                beta = Math.min(beta, val);

                // Alpha pruning
                if (beta <= alpha) {

                    if (c == 0) {
                        result.pruned++;

                        if (verbose) {
                            System.out.println(
                                "  [ALPHA PRUNE] at MIN node " +
                                "depth " + depth +
                                ": skipped right child"
                            );
                        }
                    }

                    break;
                }
            }

            return val;
        }
    }

    // Display game tree information
    public void showTree() {

        System.out.println(
            "\n=== DEPTH-4 BINARY GAME TREE (16 LEAVES) ==="
        );

        System.out.println(
            "Depth 0: MAX (Root) -> Move 0 (Left Subtree) " +
            "vs Move 1 (Right Subtree)"
        );

        System.out.print("Leaves (0..15) Static Eval : ");

        for (int x : leaves) {
            System.out.printf("%3d ", x);
        }

        System.out.print("\nQuiescence Noisy Flag      : ");

        for (boolean b : isNoisy) {
            System.out.printf("%3s ", b ? "Q!" : ".");
        }

        System.out.print("\nQuiescence True Eval       : ");

        for (int x : quietScore) {
            System.out.printf("%3d ", x);
        }

        System.out.println(
            "\nNote: Leaf 4 looks like +5 at depth 4, but a forced capture\n" +
            "      beyond depth 4 drops it to -9 (Horizon Effect trap!)."
        );
    }

    // Run Minimax
    public void runMinimax(boolean useQ) {

        Result result = new Result();

        long t0 = System.nanoTime();

        result.score = minimaxRec(
            0, 0, true, useQ, result
        );

        result.us = (System.nanoTime() - t0) / 1000.0;

        System.out.println(
            "\n--- Minimax" +
            (useQ ? " + Quiescence" : " (Depth-4 Only)") +
            " ---"
        );

        printResult(result);

        String status;

        if (result.move == 1 && useQ) {
            status = "SAFE OPTIMAL MOVE REACHED!";
        } else if (result.move == 0 && !useQ) {
            status = "HORIZON BLUNDER! (Missed forced -9 capture)";
        } else {
            status = "REACHED";
        }

        System.out.println("Goal Status    : " + status);
    }

    // Run Alpha-Beta
    public void runAlphaBeta(
        boolean useQ,
        boolean verbose
    ) {

        Result result = new Result();

        System.out.println(
            "\n--- Alpha-Beta Pruning" +
            (useQ ? " + Quiescence" : "") +
            " Trace ---"
        );

        long t0 = System.nanoTime();

        result.score = alphaBetaRec(
            0,
            0,
            true,
            Integer.MIN_VALUE,
            Integer.MAX_VALUE,
            useQ,
            result,
            verbose
        );

        result.us = (System.nanoTime() - t0) / 1000.0;

        printResult(result);

        System.out.println(
            "Goal Status    : " +
            (useQ
                ? "SAFE OPTIMAL MOVE REACHED (Horizon Trap Avoided!)"
                : "HORIZON BLUNDER! (Static depth-4 missed -9 capture)")
        );
    }

    // Print common result information
    private void printResult(Result result) {

        System.out.println(
            "Best Root Move : Move " + result.move +
            (result.move == 0 ? " (Left)" : " (Right)") +
            " | Value: " + result.score
        );

        System.out.println(
            "Nodes Evaluated: " + result.nodes +
            " | Branches Pruned: " + result.pruned +
            " | Quiescence Extensions: " + result.qExt
        );

        System.out.printf(
            "Time           : %.2f us%n",
            result.us
        );
    }

    // Compare all methods
    public void compareAll() {

        Result minimax = new Result();
        Result alphaBeta = new Result();
        Result quiescence = new Result();

        minimax.score = minimaxRec(
            0, 0, true, false, minimax
        );

        alphaBeta.score = alphaBetaRec(
            0, 0, true,
            Integer.MIN_VALUE,
            Integer.MAX_VALUE,
            false,
            alphaBeta,
            false
        );

        quiescence.score = alphaBetaRec(
            0, 0, true,
            Integer.MIN_VALUE,
            Integer.MAX_VALUE,
            true,
            quiescence,
            false
        );

        System.out.println(
            "\n================ GAME TREE SEARCH COMPARISON ================"
        );

        System.out.printf(
            "%-25s %-8s %-8s %-10s %-9s %s%n",
            "Method", "Move", "Score",
            "Nodes", "Pruned", "Goal / Tactical Check"
        );

        System.out.println("-".repeat(95));

        printComparison(
            "Minimax (Depth 4)",
            minimax,
            "MISSED (Horizon Trap!)"
        );

        printComparison(
            "Alpha-Beta (Depth 4)",
            alphaBeta,
            "MISSED (Horizon Trap!)"
        );

        printComparison(
            "Alpha-Beta + Quiescence",
            quiescence,
            "REACHED SAFE MOVE!"
        );

        System.out.println("-".repeat(95));

        System.out.println("VERDICT:");

        System.out.println(
            "Alpha-Beta reduces unnecessary node exploration."
        );

        System.out.println(
            "Quiescence extends unstable leaf positions to avoid " +
            "the Horizon Effect."
        );

        System.out.println(
            "Alpha-Beta + Quiescence finds the safer tactical move."
        );
    }

    private void printComparison(
        String name,
        Result r,
        String status
    ) {

        System.out.printf(
            "%-25s %-8d %-8d %-10d %-9d %s%n",
            name,
            r.move,
            r.score,
            r.nodes,
            r.pruned,
            status
        );
    }

    // Main menu
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        GameTreeSearch game = new GameTreeSearch();

        while (true) {

            System.out.println(
                "\n=== PROBLEM 9: MINIMAX, ALPHA-BETA & QUIESCENCE (MENU) ==="
            );

            System.out.println(
                "1. Display Depth-4 Game Tree & Horizon Trap Leaf"
            );

            System.out.println("2. Run Minimax (Depth 4)");

            System.out.println(
                "3. Run Alpha-Beta Pruning (Depth 4, with Prune Trace)"
            );

            System.out.println(
                "4. Run Alpha-Beta + Quiescence Search"
            );

            System.out.println(
                "5. Compare All & Which is Better"
            );

            System.out.println("0. Exit");

            System.out.print("Choice: ");

            if (!sc.hasNextInt()) {
                System.out.println("Invalid input! Enter a number.");
                sc.nextLine();
                continue;
            }

            int ch = sc.nextInt();

            if (ch == 0) {
                System.out.println("Program exited.");
                break;
            }

            switch (ch) {

                case 1:
                    game.showTree();
                    break;

                case 2:
                    game.runMinimax(false);
                    break;

                case 3:
                    game.runAlphaBeta(false, true);
                    break;

                case 4:
                    game.runAlphaBeta(true, true);
                    break;

                case 5:
                    game.compareAll();
                    break;

                default:
                    System.out.println("Invalid choice! Try again.");
            }
        }

        sc.close();
    }
}
