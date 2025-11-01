package org.example.graph.dagsp;

import org.example.graph.Graph;
import org.example.graph.topo.TopologicalSort;
import org.example.metrics.Metrics;

import java.util.*;

public class DAGShortestPath {
    private final Graph graph;
    private final Metrics metrics;
    
    public DAGShortestPath(Graph graph, Metrics metrics) {
        this.graph = graph;
        this.metrics = metrics;
    }
    
    public PathResult shortestPath(int source) {
        int n = graph.getN();
        int[] dist = new int[n];
        int[] parent = new int[n];
        
        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);
        dist[source] = 0;
        
        TopologicalSort topoSort = new TopologicalSort(graph, new Metrics());
        List<Integer> order = topoSort.dfsSort();
        
        if (order == null) {
            return null;
        }
        
        metrics.startTiming();
        
        for (int u : order) {
            if (dist[u] != Integer.MAX_VALUE) {
                for (Graph.Edge edge : graph.getAdjacent(u)) {
                    int v = edge.to;
                    metrics.incrementOperations();
                    
                    if (dist[u] + edge.weight < dist[v]) {
                        dist[v] = dist[u] + edge.weight;
                        parent[v] = u;
                    }
                }
            }
        }
        
        metrics.stopTiming();
        
        return new PathResult(dist, parent);
    }
    
    public PathResult longestPath(int source) {
        int n = graph.getN();
        int[] dist = new int[n];
        int[] parent = new int[n];
        
        Arrays.fill(dist, Integer.MIN_VALUE);
        Arrays.fill(parent, -1);
        dist[source] = 0;
        
        TopologicalSort topoSort = new TopologicalSort(graph, new Metrics());
        List<Integer> order = topoSort.dfsSort();
        
        if (order == null) {
            return null;
        }
        
        metrics.startTiming();
        
        for (int u : order) {
            if (dist[u] != Integer.MIN_VALUE) {
                for (Graph.Edge edge : graph.getAdjacent(u)) {
                    int v = edge.to;
                    metrics.incrementOperations();
                    
                    if (dist[u] + edge.weight > dist[v]) {
                        dist[v] = dist[u] + edge.weight;
                        parent[v] = u;
                    }
                }
            }
        }
        
        metrics.stopTiming();
        
        return new PathResult(dist, parent);
    }
    
    public static List<Integer> reconstructPath(int target, int[] parent) {
        if (parent[target] == -1 && target != 0) {
            return null;
        }
        
        List<Integer> path = new ArrayList<>();
        int current = target;
        
        while (current != -1) {
            path.add(current);
            current = parent[current];
        }
        
        Collections.reverse(path);
        return path;
    }
    
    public static class PathResult {
        public final int[] distances;
        public final int[] parents;
        
        public PathResult(int[] distances, int[] parents) {
            this.distances = distances;
            this.parents = parents;
        }
    }
}

