package Assignment4;


import java.util.*;

class GAResult {
    boolean goalReached = false;
    double gen0Best = 0.0;
    double bestFitness = -1e9;
    int firstGoalGen = -1;
    List<int[]> plan = new ArrayList<>();
}

class BlocksWorldGA {

    private final int NB = 5;
    private final int LEN = 14;

    private final String[] names = {"A", "B", "C", "D", "E"};

    // A on table, B on A, C on B, D on C, E on D
    private final int[] init = {-1, 0, 1, 2, 3};

    // E on table, D on E, C on D, B on C, A on B
    private final int[] goal = {1, 2, 3, 4, -1};

    private boolean isClear(int[] on, int block) {
        for (int i = 0; i < NB; i++) {
            if (on[i] == block) {
                return false;
            }
        }
        return true;
    }

    private static class Evaluation {
        double fitness;
        List<int[]> applied;

        Evaluation(double fitness, List<int[]> applied) {
            this.fitness = fitness;
            this.applied = applied;
        }
    }

    private Evaluation eval(List<int[]> chromosome) {

        int[] on = init.clone();
        List<int[]> applied = new ArrayList<>();

        for (int[] gene : chromosome) {

            int b = gene[0];
            int d = gene[1];

            if (b == d || on[b] == d) {
                continue;
            }

            if (!isClear(on, b)) {
                continue;
            }

            if (d != -1 && !isClear(on, d)) {
                continue;
            }

            on[b] = d;
            applied.add(new int[]{b, d});

            if (Arrays.equals(on, goal)) {
                break;
            }
        }

        int[] order = {4, 3, 2, 1, 0};
        int correct = 0;

        for (int b : order) {
            if (on[b] == goal[b]) {
                correct++;
            } else {
                break;
            }
        }

        boolean reached = Arrays.equals(on, goal);

        double fitness =
            10.0 * correct
            - 0.5 * applied.size()
            + (reached ? 50.0 : 0.0);

        return new Evaluation(fitness, applied);
    }

    private List<int[]> copyChromosome(List<int[]> chromosome) {
        List<int[]> copy = new ArrayList<>();

        for (int[] gene : chromosome) {
            copy.add(gene.clone());
        }

        return copy;
    }

    public GAResult run(int popSize, int maxGen, long seed) {

        Random rng = new Random(seed);

        List<List<int[]>> population = new ArrayList<>();

        for (int i = 0; i < popSize; i++) {

            List<int[]> chromosome = new ArrayList<>();

            for (int j = 0; j < LEN; j++) {
                chromosome.add(new int[]{
                    rng.nextInt(NB),
                    rng.nextInt(NB + 1) - 1
                });
            }

            population.add(chromosome);
        }

        GAResult result = new GAResult();

        for (int gen = 0; gen < maxGen; gen++) {

            List<Integer> scored = new ArrayList<>();

            for (int i = 0; i < popSize; i++) {
                scored.add(i);
            }

            scored.sort((a, b) ->
                Double.compare(
                    eval(population.get(b)).fitness,
                    eval(population.get(a)).fitness
                )
            );

            double currentBest =
                eval(population.get(scored.get(0))).fitness;

            if (gen == 0) {
                result.gen0Best = currentBest;
            }

            if (currentBest > result.bestFitness) {

                result.bestFitness = currentBest;

                Evaluation e =
                    eval(population.get(scored.get(0)));

                result.plan = e.applied;

                if (e.fitness >= 90.0) {
                    result.goalReached = true;

                    if (result.firstGoalGen == -1) {
                        result.firstGoalGen = gen;
                    }
                }
            }

            if (result.firstGoalGen == -1 && currentBest >= 90.0) {
                result.goalReached = true;
                result.firstGoalGen = gen;
            }

            List<List<int[]>> nextPopulation = new ArrayList<>();

            // Elitism: preserve the best two chromosomes
            for (int e = 0; e < Math.min(2, popSize); e++) {
                nextPopulation.add(
                    copyChromosome(population.get(scored.get(e)))
                );
            }

            // Tournament selection
            while (nextPopulation.size() < popSize) {

                List<int[]> p1 = tournament(population, rng);
                List<int[]> p2 = tournament(population, rng);

                // Single-point crossover
                if (rng.nextDouble() < 0.9) {

                    int point = 1 + rng.nextInt(LEN - 1);

                    for (int k = point; k < LEN; k++) {
                        int[] temp = p1.get(k);
                        p1.set(k, p2.get(k));
                        p2.set(k, temp);
                    }
                }

                // Mutation
                mutate(p1, rng);
                mutate(p2, rng);

                if (nextPopulation.size() < popSize) {
                    nextPopulation.add(p1);
                }

                if (nextPopulation.size() < popSize) {
                    nextPopulation.add(p2);
                }
            }

            population = nextPopulation;
        }

        return result;
    }

    private List<int[]> tournament(
        List<List<int[]>> population,
        Random rng
    ) {

        int best = rng.nextInt(population.size());

        for (int k = 1; k < 3; k++) {

            int candidate = rng.nextInt(population.size());

            if (eval(population.get(candidate)).fitness >
                eval(population.get(best)).fitness) {
                best = candidate;
            }
        }

        return copyChromosome(population.get(best));
    }

    private void mutate(List<int[]> chromosome, Random rng) {

        for (int[] gene : chromosome) {

            if (rng.nextDouble() < 0.08) {
                gene[0] = rng.nextInt(NB);
                gene[1] = rng.nextInt(NB + 1) - 1;
            }
        }
    }

    public void printResult(GAResult r) {

        System.out.println(
            "\n=== 1. GENETIC ALGORITHM - BLOCKS WORLD (5-Block Reverse) ==="
        );

        System.out.println("Initial: A:table, B:A, C:B, D:C, E:D");
        System.out.println("Goal   : E:table, D:E, C:D, B:C, A:B");

        System.out.printf(
            "Best Fitness  : %.1f (Gen 0: %.1f)%n",
            r.bestFitness, r.gen0Best
        );

        System.out.println(
            "First Goal Gen: " +
            (r.firstGoalGen >= 0 ? r.firstGoalGen : "None")
        );

        System.out.println(
            "Goal Status   : " +
            (r.goalReached
                ? "GOAL REACHED (Optimal Plan!)"
                : "GOAL MISSED (Generations insufficient)")
        );

        System.out.print("Plan (" + r.plan.size() + " moves): ");

        for (int i = 0; i < r.plan.size(); i++) {

            int[] move = r.plan.get(i);

            String destination =
                move[1] == -1 ? "table" : names[move[1]];

            System.out.print(
                "move(" + names[move[0]] + "," + destination + ")"
            );

            if (i + 1 < r.plan.size()) {
                System.out.print(" -> ");
            }
        }

        System.out.println();
    }
}

// ======================================================
// 2. ANT COLONY OPTIMIZATION - 20 CITY TSP
// ======================================================

class ACOResult {
    double randomLen = 0.0;
    double iter1Len = 0.0;
    double bestLen = 1e9;
    List<Integer> bestTour = new ArrayList<>();
}

class ACOTSP {

    private final int NC = 20;

    private final double[][] pts;
    private final double[][] dist;

    ACOTSP(long seed) {

        Random rng = new Random(seed);

        pts = new double[NC][2];
        dist = new double[NC][NC];

        for (int i = 0; i < NC; i++) {
            pts[i][0] = rng.nextDouble() * 100.0;
            pts[i][1] = rng.nextDouble() * 100.0;
        }

        for (int i = 0; i < NC; i++) {
            for (int j = 0; j < NC; j++) {

                if (i == j) {
                    dist[i][j] = 1e-9;
                } else {

                    double dx = pts[i][0] - pts[j][0];
                    double dy = pts[i][1] - pts[j][1];

                    dist[i][j] = Math.hypot(dx, dy);
                }
            }
        }
    }

    private double tourLen(List<Integer> tour) {

        double sum = 0.0;

        for (int i = 0; i < NC; i++) {

            int u = tour.get(i);
            int v = tour.get((i + 1) % NC);

            sum += dist[u][v];
        }

        return sum;
    }

    public ACOResult run(int ants, int iterations, long seed) {

        Random rng = new Random(seed + 1);

        List<Integer> randomTour = new ArrayList<>();

        for (int i = 0; i < NC; i++) {
            randomTour.add(i);
        }

        Collections.shuffle(randomTour, rng);

        ACOResult result = new ACOResult();
        result.randomLen = tourLen(randomTour);

        final double alpha = 1.0;
        final double beta = 3.0;
        final double rho = 0.5;
        final double Q = 100.0;

        double[][] tau = new double[NC][NC];

        for (int i = 0; i < NC; i++) {
            Arrays.fill(tau[i], 1.0);
        }

        for (int iteration = 1; iteration <= iterations; iteration++) {

            List<List<Integer>> allTours = new ArrayList<>();
            double[] allLengths = new double[ants];

            double iterationBest = 1e9;

            for (int a = 0; a < ants; a++) {

                boolean[] visited = new boolean[NC];

                List<Integer> tour = new ArrayList<>();

                int current = rng.nextInt(NC);

                tour.add(current);
                visited[current] = true;

                for (int step = 1; step < NC; step++) {

                    double[] weights = new double[NC];
                    double sumWeights = 0.0;

                    for (int j = 0; j < NC; j++) {

                        if (!visited[j]) {

                            weights[j] =
                                Math.pow(tau[current][j], alpha)
                                * Math.pow(
                                    1.0 / Math.max(dist[current][j], 1e-6),
                                    beta
                                );

                            sumWeights += weights[j];
                        }
                    }

                    double pick = rng.nextDouble() * sumWeights;
                    double accumulated = 0.0;

                    int next = -1;

                    for (int j = 0; j < NC; j++) {

                        if (!visited[j]) {

                            accumulated += weights[j];

                            if (accumulated >= pick || next == -1) {
                                next = j;

                                if (accumulated >= pick) {
                                    break;
                                }
                            }
                        }
                    }

                    visited[next] = true;
                    tour.add(next);
                    current = next;
                }

                double length = tourLen(tour);

                allTours.add(tour);
                allLengths[a] = length;

                iterationBest = Math.min(iterationBest, length);

                if (length < result.bestLen) {
                    result.bestLen = length;
                    result.bestTour = new ArrayList<>(tour);
                }
            }

            if (iteration == 1) {
                result.iter1Len = iterationBest;
            }

            // Pheromone evaporation
            for (int i = 0; i < NC; i++) {
                for (int j = 0; j < NC; j++) {
                    tau[i][j] *= (1.0 - rho);
                }
            }

            // Pheromone deposit
            for (int a = 0; a < ants; a++) {

                double deposit = Q / allLengths[a];

                for (int i = 0; i < NC; i++) {

                    int u = allTours.get(a).get(i);
                    int v = allTours.get(a).get((i + 1) % NC);

                    tau[u][v] += deposit;
                    tau[v][u] += deposit;
                }
            }
        }

        return result;
    }

    public void printResult(ACOResult r, double targetLen) {

        System.out.println(
            "\n=== 2. ANT COLONY OPTIMIZATION - TSP (20 Cities) ==="
        );

        System.out.printf("Random Tour Length : %.2f%n", r.randomLen);
        System.out.printf("ACO Iter 1 Best    : %.2f%n", r.iter1Len);
        System.out.printf("ACO Final Best     : %.2f%n", r.bestLen);

        double improvement =
            100.0 * (r.randomLen - r.bestLen) / r.randomLen;

        System.out.printf(
            "Improvement        : %.2f%% shorter%n",
            improvement
        );

        System.out.printf(
            "Goal Status (<%.2f) : %s%n",
            targetLen,
            r.bestLen <= targetLen
                ? "GOAL REACHED (Short tour found)"
                : "GOAL MISSED (Target not met)"
        );

        System.out.print("Best Tour          : ");

        System.out.println(r.bestTour);
    }
}

// ======================================================
// 3. PARTICLE SWARM OPTIMIZATION - RASTRIGIN
// ======================================================

class PSOResult {
    double iter1Best = 1e9;
    double finalBest = 1e9;
    double[] bestPos;
}

class PSORastrigin {

    private final int DIM = 5;

    private double rastrigin(double[] x) {

        double sum = 10.0 * DIM;

        for (double xi : x) {

            sum += xi * xi
                - 10.0 * Math.cos(2.0 * Math.PI * xi);
        }

        return sum;
    }

    public PSOResult run(int particles, int iterations, long seed) {

        Random rng = new Random(seed);

        final double w = 0.72;
        final double c1 = 1.49;
        final double c2 = 1.49;

        double[][] x = new double[particles][DIM];
        double[][] v = new double[particles][DIM];
        double[][] pbest = new double[particles][DIM];

        double[] pbestVal = new double[particles];

        PSOResult result = new PSOResult();

        // Initialize particles
        for (int i = 0; i < particles; i++) {

            for (int d = 0; d < DIM; d++) {

                x[i][d] = -5.12 + rng.nextDouble() * 10.24;
                v[i][d] = -1.0 + rng.nextDouble() * 2.0;
            }

            pbest[i] = x[i].clone();
            pbestVal[i] = rastrigin(x[i]);

            if (pbestVal[i] < result.finalBest) {

                result.finalBest = pbestVal[i];
                result.bestPos = pbest[i].clone();
            }
        }

        // PSO iterations
        for (int iteration = 1; iteration <= iterations; iteration++) {

            for (int i = 0; i < particles; i++) {

                for (int d = 0; d < DIM; d++) {

                    double r1 = rng.nextDouble();
                    double r2 = rng.nextDouble();

                    v[i][d] =
                        w * v[i][d]
                        + c1 * r1 * (pbest[i][d] - x[i][d])
                        + c2 * r2 * (result.bestPos[d] - x[i][d]);

                    x[i][d] = clamp(
                        x[i][d] + v[i][d],
                        -5.12,
                        5.12
                    );
                }

                double value = rastrigin(x[i]);

                if (value < pbestVal[i]) {

                    pbestVal[i] = value;
                    pbest[i] = x[i].clone();
                }

                if (value < result.finalBest) {

                    result.finalBest = value;
                    result.bestPos = x[i].clone();
                }
            }

            if (iteration == 1) {
                result.iter1Best = result.finalBest;
            }
        }

        return result;
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public void printResult(PSOResult r, double tolerance) {

        System.out.println(
            "\n=== 3. PARTICLE SWARM OPTIMIZATION - 5D RASTRIGIN (Opt = 0) ==="
        );

        System.out.printf("PSO Iter 1 Best : %.4f%n", r.iter1Best);
        System.out.printf("PSO Final Best  : %.4f%n", r.finalBest);

        System.out.print("Best Position   : [");

        for (int i = 0; i < r.bestPos.length; i++) {

            System.out.printf("%.3f", r.bestPos[i]);

            if (i + 1 < r.bestPos.length) {
                System.out.print(", ");
            }
        }

        System.out.println("]");

        System.out.printf(
            "Goal Status (<=%.2f): %s%n",
            tolerance,
            r.finalBest <= tolerance
                ? "GLOBAL OPTIMUM REACHED!"
                : "TRAPPED IN LOCAL MINIMA (Missed global 0.0!)"
        );
    }
}

// ======================================================
// MAIN CLASS
// ======================================================

public class Assignment4Optimization {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        BlocksWorldGA ga = new BlocksWorldGA();
        ACOTSP aco = new ACOTSP(42);
        PSORastrigin pso = new PSORastrigin();

        while (true) {

            System.out.println(
                "\n=== ASSIGNMENT 4: GA, ACO & PSO LOCAL SEARCH IN JAVA (seed=42) ==="
            );

            System.out.println(
                "1. Run GA - Blocks World (5-Block Reverse, pop=150, gen=300)"
            );

            System.out.println(
                "2. Run ACO - 20-City TSP (ants=20, iter=100)"
            );

            System.out.println(
                "3. Run PSO - 5D Rastrigin Function (particles=40, iter=200)"
            );

            System.out.println(
                "4. Compare All 3 & Which Technique Suits Which Problem"
            );

            System.out.println(
                "5. Test Goal Missed Scenarios (Small GA Budget / Strict Targets)"
            );

            System.out.println("0. Exit");
            System.out.print("Choice: ");

            if (!sc.hasNextInt()) {
                System.out.println("Please enter a valid number.");
                sc.next();
                continue;
            }

            int choice = sc.nextInt();

            if (choice == 0) {
                System.out.println("Program terminated.");
                break;
            }

            switch (choice) {

                case 1:
                    ga.printResult(ga.run(150, 300, 42));
                    break;

                case 2:
                    aco.printResult(aco.run(20, 100, 42), 450.0);
                    break;

                case 3:
                    pso.printResult(pso.run(40, 200, 42), 0.05);
                    break;

                case 4: {

                    GAResult g = ga.run(150, 300, 42);
                    ACOResult a = aco.run(20, 100, 42);
                    PSOResult p = pso.run(40, 200, 42);

                    ga.printResult(g);
                    aco.printResult(a, 450.0);
                    pso.printResult(p, 0.05);

                    System.out.println(
                        "\n================ WHICH TECHNIQUE IS BETTER? ================"
                    );

                    System.out.println(
                        "1. Discrete Action/Plan Encoding (Blocks World) -> GA"
                    );

                    System.out.println(
                        "2. Graph Routing / Permutation (TSP) -> ACO"
                    );

                    System.out.println(
                        "3. Continuous Real-Valued Optimization -> PSO"
                    );

                    System.out.println(
                        "Note: All three are stochastic and do not guarantee " +
                        "finding the global optimum."
                    );

                    break;
                }

                case 5:

                    System.out.println(
                        "\n--- GOAL MISSED / FAILURE TESTS ---"
                    );

                    ga.printResult(ga.run(30, 5, 42));

                    aco.printResult(
                        aco.run(20, 100, 42),
                        300.0
                    );

                    pso.printResult(
                        pso.run(12, 20, 42),
                        0.05
                    );

                    break;

                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }

        sc.close();
    }
}
