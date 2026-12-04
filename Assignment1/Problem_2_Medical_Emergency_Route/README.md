
# Problem 2: Medical Emergency Route Planning

## Aim
To implement and compare uninformed and informed search algorithms for finding the fastest ambulance route to a hospital in a weighted city road network.

## Language
Java

## Algorithms Implemented
1. Breadth-First Search (BFS)
2. Uniform Cost Search (UCS)
3. Greedy Best-First Search
4. A* Search

## Problem Description
The system represents a city as a weighted graph. Intersections are vertices and roads are edges. Each road has a travel cost measured in minutes.

An ambulance must travel from the Ambulance Station to City Hospital within a specified emergency deadline.

The system compares four search algorithms based on:
- Route found
- Total travel time
- Number of nodes expanded
- Peak memory nodes
- Execution time
- Optimality
- Deadline status

## Default Configuration
- Starting point: Ambulance Station (Node 0)
- Destination: City Hospital (Node 7)
- Emergency deadline: 25 minutes
- Optimal travel time: 18 minutes

## Features
- Display the city road network and heuristic values.
- Run each search algorithm independently.
- Compare all four algorithms.
- Display the selected route and total travel time.
- Check whether the ambulance meets the deadline.
- Change the starting point and destination.
- Change the emergency deadline.
- Block or reopen roads to simulate accidents.
- Test unreachable destinations using the Isolated Island node.
- Reset the network to default settings.

## Compilation and Execution

Compile:
javac MedicalEmergencyRoutePlanning.java

Run:
java MedicalEmergencyRoutePlanning

## Expected Result
BFS and Greedy Best-First Search select the Highway Exit route, which takes 40 minutes.

UCS and A* find the optimal route through Central Square, Market Road, and Metro Junction, taking 18 minutes.

Therefore, A* is recommended because it uses both actual travel cost and heuristic information to guide the search.

## Conclusion
The experiment demonstrates that BFS does not consider edge weights, Greedy Best-First Search may select a suboptimal route, and UCS and A* can find the minimum-cost route. A* uses heuristic information to guide its search while maintaining optimality when the heuristic is admissible and the implementation's search assumptions are satisfied.
