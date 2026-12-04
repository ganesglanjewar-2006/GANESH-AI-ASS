
# Assignment 4: Genetic Algorithm, Ant Colony Optimization and Particle Swarm Optimization

## 1. Aim

To implement and study three population-based optimization techniques:

1. Genetic Algorithm (GA)
2. Ant Colony Optimization (ACO)
3. Particle Swarm Optimization (PSO)

The objective is to understand how these algorithms solve different types of optimization problems.

## 2. Technologies Used

- Programming Language: Java
- IDE: VS Code / IntelliJ IDEA / Eclipse
- Concepts: Artificial Intelligence and Optimization
- Random Number Generation: Java Random Class

## 3. Problems Implemented

### Problem 1: Genetic Algorithm – Blocks World

**Objective:** Rearrange five blocks from the initial configuration into the reverse target configuration.

Initial Configuration:

```text
A : Table
B : A
C : B
D : C
E : D
```

Goal Configuration:

```text
E : Table
D : E
C : D
B : C
A : B
```

**Algorithm Parameters:**

| Parameter | Value |
|---|---:|
| Population Size | 150 |
| Maximum Generations | 300 |
| Chromosome Length | 14 |
| Crossover Probability | 0.90 |
| Mutation Probability | 0.08 |
| Elitism | 2 chromosomes |
| Tournament Size | 3 |
| Random Seed | 42 |

**Genetic Algorithm Operations:**

- Population initialization
- Fitness evaluation
- Tournament selection
- Single-point crossover
- Mutation
- Elitism
- Generation-wise evolution

**Fitness Function:**

The fitness function rewards correctly positioned blocks, penalizes the number of applied moves, and gives an additional reward when the goal configuration is reached.

### Problem 2: Ant Colony Optimization – 20-City TSP

**Objective:** Find a shorter travelling route that visits all 20 cities and returns to the starting city.

The program generates 20 random city coordinates within a 100 × 100 coordinate space.

**Algorithm Parameters:**

| Parameter | Value |
|---|---:|
| Number of Cities | 20 |
| Number of Ants | 20 |
| Iterations | 100 |
| Alpha (Pheromone Importance) | 1.0 |
| Beta (Distance Importance) | 3.0 |
| Evaporation Rate | 0.5 |
| Pheromone Constant (Q) | 100 |
| Random Seed | 42 |

**ACO Working:**

1. Initialize pheromone levels.
2. Each ant constructs a complete tour.
3. Select the next city using pheromone and distance information.
4. Calculate the tour length.
5. Evaporate existing pheromones.
6. Deposit new pheromones based on tour quality.
7. Repeat for the specified number of iterations.
8. Store the best tour found.

**Goal Condition:** The best tour length should be less than or equal to 450.

### Problem 3: Particle Swarm Optimization – 5D Rastrigin Function

**Objective:** Find the global minimum of the five-dimensional Rastrigin function.

The Rastrigin function is:

\[
f(x)=10D+\sum_{i=1}^{D}
[x_i^2-10\cos(2\pi x_i)]
\]

Where:

- D = 5 dimensions
- Each variable lies between -5.12 and 5.12.
- Global minimum = 0
- Global optimum position = (0, 0, 0, 0, 0)

**Algorithm Parameters:**

| Parameter | Value |
|---|---:|
| Dimensions | 5 |
| Number of Particles | 40 |
| Iterations | 200 |
| Inertia Weight (w) | 0.72 |
| Cognitive Coefficient (c1) | 1.49 |
| Social Coefficient (c2) | 1.49 |
| Position Range | -5.12 to 5.12 |
| Random Seed | 42 |

**PSO Working:**

1. Initialize particle positions and velocities.
2. Evaluate the fitness of each particle.
3. Store each particle's personal best position.
4. Identify the global best position.
5. Update particle velocities.
6. Update particle positions.
7. Evaluate new positions.
8. Repeat until the maximum iterations are completed.

**Goal Condition:** The final function value should be less than or equal to 0.05.

## 4. Program Features

- Run Genetic Algorithm for Blocks World.
- Run Ant Colony Optimization for TSP.
- Run Particle Swarm Optimization for Rastrigin Function.
- Compare all three optimization techniques.
- Display best fitness and solution information.
- Test scenarios where the target is not achieved.
- Use fixed random seeds for repeatable results within the Java implementation.

## 5. Comparison of Algorithms

| Feature | GA | ACO | PSO |
|---|---|---|---|
| Full Form | Genetic Algorithm | Ant Colony Optimization | Particle Swarm Optimization |
| Inspired By | Natural Evolution | Ant Behaviour | Bird Flocking / Fish Schooling |
| Main Technique | Selection, Crossover, Mutation | Pheromone Updating | Position and Velocity Updating |
| Problem Type | Discrete Search | Graph / Route Optimization | Continuous Optimization |
| Implemented Problem | Blocks World | 20-City TSP | 5D Rastrigin |

## 6. Which Algorithm Is Best?

There is no single best optimization algorithm for every problem.

- **GA:** Suitable for discrete problems and sequence-based solutions such as Blocks World.
- **ACO:** Suitable for routing and permutation problems such as TSP.
- **PSO:** Suitable for continuous numerical optimization problems such as Rastrigin.

Each algorithm performs best in the type of search space it is designed to handle.

## 7. Goal Missed Scenarios

The program includes a separate test option to demonstrate cases where the target is not achieved.

| Algorithm | Test Configuration | Goal |
|---|---|---|
| GA | Population 30, Generations 5 | May not find the target plan |
| ACO | 20 ants, 100 iterations, target 300 | Strict route-length target |
| PSO | 12 particles, 20 iterations, tolerance 0.05 | May not reach global optimum |

These tests demonstrate that stochastic optimization algorithms do not guarantee finding a global optimum within a limited computational budget.

## 8. How to Execute

### Step 1: Open the project folder

Open the terminal in the folder containing `Assignment4Optimization.java`.

### Step 2: Compile the Java program

```bash
javac Assignment4Optimization.java
```

### Step 3: Run the program

```bash
java Assignment4Optimization
```

## 9. Menu Options

| Option | Operation |
|---|---|
| 1 | Run Genetic Algorithm – Blocks World |
| 2 | Run Ant Colony Optimization – 20-City TSP |
| 3 | Run Particle Swarm Optimization – Rastrigin |
| 4 | Compare All Three Algorithms |
| 5 | Test Goal Missed Scenarios |
| 0 | Exit |

## 10. Expected Observations

### Genetic Algorithm

- Evolves a population of possible block-movement plans.
- Attempts to reach the reversed block configuration.
- Reports best fitness and the first generation in which the goal is reached.

### Ant Colony Optimization

- Constructs different tours using artificial ants.
- Updates pheromone values after each iteration.
- Reports random tour length, first iteration's best tour, and final best tour.

### Particle Swarm Optimization

- Moves particles through a five-dimensional search space.
- Uses personal best and global best positions.
- Attempts to minimize the Rastrigin function towards zero.

Exact numerical results may vary across programming languages and random number generator implementations.

## 11. Conclusion

This assignment demonstrates three important population-based optimization techniques.

Genetic Algorithm uses evolutionary operations to search for suitable solutions in discrete problems.

Ant Colony Optimization uses pheromone information to find efficient routes in graph-based problems.

Particle Swarm Optimization uses particle positions and velocities to solve continuous numerical optimization problems.

The experiment shows that the choice of optimization algorithm depends on the nature of the problem and its search space.
