package org.example.graph.topo;

import org.example.graph.Graph;
import org.example.metrics.Metrics;

import java.util.*;

public class TopologicalSort {
    private final Graph graph;
    private final Metrics metrics;
    
    public TopologicalSort(Graph graph, Metrics metrics) {
        this.graph = graph;
        this.metrics = metrics;
    }
    
    public List<Integer> kahnSort() {
        int n = graph.getN();
        int[] inDegree = new int[n];
        
        for (int u = 0; u < n; u++) {
            for (Graph.Edge edge : graph.getAdjacent(u)) {
                inDegree[edge.to]++;
            }
        }
        
        Queue<Integer> queue = new LinkedList<>();
        for (int i = 0; i < n; i++) {
            if (inDegree[i] == 0) {
                queue.offer(i);
            }
        }
        
        List<Integer> order = new ArrayList<>();
        
        metrics.startTiming();
        
        while (!queue.isEmpty()) {
            int u = queue.poll();
            order.add(u);
            metrics.incrementOperations();
            
            for (Graph.Edge edge : graph.getAdjacent(u)) {
                int v = edge.to;
                inDegree[v]--;
                metrics.incrementOperations();
                
                if (inDegree[v] == 0) {
                    queue.offer(v);
                }
            }
        }
        
        metrics.stopTiming();
        
        if (order.size() != n) {
            return null;
        }
        
        return order;
    }
    
    public List<Integer> dfsSort() {
        int n = graph.getN();
        boolean[] visited = new boolean[n];
        Stack<Integer> stack = new Stack<>();
        
        metrics.startTiming();
        
        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                dfsSortHelper(i, visited, stack);
            }
        }
        
        metrics.stopTiming();
        
        List<Integer> order = new ArrayList<>();
        while (!stack.isEmpty()) {
            order.add(stack.pop());
        }
        
        return order;
    }
    
    private void dfsSortHelper(int u, boolean[] visited, Stack<Integer> stack) {
        visited[u] = true;
        metrics.incrementOperations();
        
        for (Graph.Edge edge : graph.getAdjacent(u)) {
            int v = edge.to;
            if (!visited[v]) {
                dfsSortHelper(v, visited, stack);
            }
        }
        
        stack.push(u);
    }
}

