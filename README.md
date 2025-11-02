# DAA-4: Smart City Scheduling - Graph Algorithms

## Project Overview

Implementation of graph algorithms for smart city task scheduling:
- Strongly Connected Components (Tarjan's algorithm)
- Topological Sorting (Kahn's algorithm and DFS-based)
- Shortest and Longest Paths in DAGs

## Building and Running

### Prerequisites
- Java 24
- Maven

### Build
```bash
mvn clean compile
```

### Run Tests
```bash
mvn test
```

### Run Main Program
```bash
mvn exec:java -Dexec.mainClass="org.example.Main"
```

## Datasets

The program automatically generates 9 datasets in the data/ directory:

### Small (n=6-10)
- small_cyclic.json - Contains cycles
- small_dag.json - Pure DAG
- small_mixed.json - Mixed structure

### Medium (n=10-20)
- medium_sparse.json - Sparse graph
- medium_dense.json - Dense graph
- medium_multi_scc.json - Multiple SCCs

### Large (n=20-50)
- large_sparse.json - Sparse large graph
- large_dense.json - Dense large graph
- large_dag.json - Large DAG

## Weight Model

All datasets use **edge weights** as specified in the weight_model field.

## Algorithms

### 1. Strongly Connected Components (SCC)
- Implementation: Tarjan's algorithm
- Outputs: List of SCCs, component sizes, node-to-component mapping
- Builds condensation graph (DAG of components)

### 2. Topological Sort
- Implementations: Kahn's algorithm (BFS-based) and DFS-based
- Works on condensation DAG
- Returns valid topological order or null if cycles exist

### 3. Shortest/Longest Paths in DAG
- Single-source shortest paths using topological order
- Longest path (critical path) for project scheduling
- Path reconstruction for optimal routes

## Metrics

All algorithms are instrumented with:
- Execution time (nanoseconds and milliseconds)
- Operation counts (DFS visits, edge relaxations, etc.)

## Output

The program processes all datasets and outputs:
- Graph properties (nodes, edges, directed/undirected)
- SCCs with sizes and components
- Topological order of condensation
- Shortest/longest paths with distances and reconstructed paths
- Performance metrics for each algorithm

### CSV Results

All results are saved to the results/ directory:

**Summary Files:**
- scc_results.csv - SCC metrics for all datasets (nodes, edges, number of SCCs, largest SCC, time, operations)
- topo_results.csv - Topological sort metrics (nodes, condensation nodes, success, time, operations)
- dagsp_results.csv - DAG shortest/longest path metrics (nodes, source, algorithm type, max distance, path length, time, operations)

**Detail Files:**
- scc_details_*.csv - Detailed SCC breakdown for each dataset (component IDs, sizes, node lists)

## Analysis

### SCC (Strongly Connected Components)

**Bottlenecks:**
- Execution time grows with graph density and number of edges
- Large SCCs require more backtracking in Tarjan's algorithm
- Dense graphs (medium_dense: 35 edges, large_dense: 90 edges) show higher operation counts

**Effect of Structure:**
- **Sparse graphs** (small: 9 edges, medium: 18 edges, large: 40 edges) complete faster despite more nodes
- **Dense graphs** have fewer but larger SCCs (medium_dense: 2 SCCs with largest=11, large_dense: 3 SCCs with largest=23)
- **DAG structures** produce n SCCs (one per node), indicating no cycles
- **Graph density** directly impacts operations: sparse graphs ~1-2 ops/node vs dense graphs ~4-5 ops/node

**Performance Metrics:**
- Small graphs (6-10 nodes): 0.0047-0.0070 ms
- Medium graphs (10-20 nodes): 0.0074-0.0100 ms
- Large graphs (20-50 nodes): 0.0139-0.0228 ms
- Time complexity appears O(V+E) as expected

Execution Time (ms) vs Nodes count
![SCC Execution Time vs Nodes](./plots/scc-time.png)
Operations vs Nodes count
![SCC Operations vs Nodes](./plots/scc-operations.png)

### Topological Sort

**Bottlenecks:**
- Kahn's algorithm performance depends on condensation graph size
- Graphs with many SCCs create larger condensation graphs requiring more processing
- Operation count directly correlates with condensation graph edges

**Effect of Structure:**
- **Highly connected graphs** (dense) produce small condensation graphs (2-3 nodes), enabling fast topological sort
- **Sparse cyclic graphs** maintain more separate components, increasing condensation complexity
- **Pure DAGs** (condensation size = original size) show linear relationship between nodes and operations

**Performance Metrics:**
- Best case (dense, small condensation): 0.0020 ms, 3-5 operations
- Average case (medium condensation): 0.0075-0.0145 ms, 15-45 operations
- Worst case (large DAG, no compression): 0.0239 ms, 130 operations

Execution Time (ms) vs Nodes count
![Topological Sort Execution Time vs Nodes](./plots/topo-time.png)
Operations vs Nodes count
![Topological Sort Operations vs Nodes](./plots/topo-operations.png)

### DAG Shortest/Longest Paths

**Bottlenecks:**
- Path reconstruction overhead for large graphs
- Number of reachable nodes from source affects operation count
- Dense DAGs with many edges require more relaxation steps

**Effect of Structure:**
- **Sparse connectivity** from source reduces operations (medium_sparse: 1 operation, only 2 reachable nodes)
- **Dense connectivity** increases path options and relaxations (large_dag: 20 operations, 16 reachable nodes)
- **Longest path computation** typically faster than shortest path due to better branch pruning

**Performance Metrics:**
- Sparse reachability: 0.0013-0.0027 ms, 1 operation
- Medium reachability: 0.0022-0.0046 ms, 4 operations
- Dense reachability: 0.0050-0.0052 ms, 20 operations
- Time complexity O(V+E) observed in practice

Execution Time (ms) vs Nodes count
![DAG Shortest Path Execution Time vs Nodes](./plots/dag-time.png)
Operations vs Nodes count
![DAG Shortest Path Operations vs Nodes](./plots/dag-operations.png)

## Conclusions

### When to Use Each Method

**Tarjan's SCC Algorithm:**
- **Use for:** Dependency analysis, deadlock detection, circuit analysis
- **Best for:** Identifying cyclic dependencies in task scheduling
- **Advantage:** Single DFS pass finds all SCCs efficiently
- **Limitation:** Requires directed graphs; recursive implementation may cause stack overflow on very large graphs

**Topological Sort:**
- **Use for:** Task ordering, build systems, course prerequisites
- **Best for:** Scheduling independent tasks with dependencies
- **Kahn's algorithm advantage:** Iterative, easier to understand, natural for level-based processing
- **DFS variant advantage:** More memory efficient, simpler implementation
- **Limitation:** Only works on DAGs; requires SCC preprocessing for cyclic graphs

**DAG Shortest/Longest Paths:**
- **Shortest paths:** Resource optimization, minimum time scheduling
- **Longest paths (Critical Path):** Project scheduling, identifying bottlenecks, PERT/CPM analysis
- **Advantage:** Linear time O(V+E) using topological order, much faster than Dijkstra/Bellman-Ford
- **Limitation:** Only works on DAGs; negative weights allowed unlike Dijkstra

### Practical Recommendations

**Performance Optimization:**
- Graphs with >1000 nodes may benefit from iterative SCC algorithms to avoid stack overflow
- Cache topological order for repeated shortest path queries
- For real-time systems, pre-compute condensation graphs offline
- Use sparse graph representations (adjacency lists) for better cache locality

**Graph Structure Guidelines:**
- **Sparse graphs** (E ≈ V): Preferred for scalability, fast processing
- **Dense graphs** (E ≈ V^2): Require more resources but often have simpler SCC structure
- **Aim for acyclic design** when possible to enable efficient path algorithms
- **Break large SCCs** in design phase to improve schedulability and reduce critical paths

