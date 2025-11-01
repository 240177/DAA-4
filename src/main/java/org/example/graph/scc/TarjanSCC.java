package org.example.graph.scc;

import org.example.graph.Graph;
import org.example.metrics.Metrics;

import java.util.*;

public class TarjanSCC {
    private final Graph graph;
    private final Metrics metrics;
    private int[] ids;
    private int[] low;
    private boolean[] onStack;
    private Stack<Integer> stack;
    private int id;
    private List<List<Integer>> sccs;
    
    public TarjanSCC(Graph graph, Metrics metrics) {
        this.graph = graph;
        this.metrics = metrics;
    }
    
    public SCCResult findSCC() {
        int n = graph.getN();
        ids = new int[n];
        low = new int[n];
        onStack = new boolean[n];
        stack = new Stack<>();
        sccs = new ArrayList<>();
        id = 0;
        
        Arrays.fill(ids, -1);
        
        metrics.startTiming();
        
        for (int i = 0; i < n; i++) {
            if (ids[i] == -1) {
                dfs(i);
            }
        }
        
        metrics.stopTiming();
        
        int[] nodeToComponent = new int[n];
        for (int i = 0; i < sccs.size(); i++) {
            for (int node : sccs.get(i)) {
                nodeToComponent[node] = i;
            }
        }
        
        return new SCCResult(sccs, nodeToComponent);
    }
    
    private void dfs(int u) {
        ids[u] = low[u] = id++;
        stack.push(u);
        onStack[u] = true;
        metrics.incrementOperations();
        
        for (Graph.Edge edge : graph.getAdjacent(u)) {
            int v = edge.to;
            metrics.incrementOperations();
            
            if (ids[v] == -1) {
                dfs(v);
                low[u] = Math.min(low[u], low[v]);
            } else if (onStack[v]) {
                low[u] = Math.min(low[u], ids[v]);
            }
        }
        
        if (ids[u] == low[u]) {
            List<Integer> scc = new ArrayList<>();
            while (true) {
                int v = stack.pop();
                onStack[v] = false;
                scc.add(v);
                if (v == u) break;
            }
            sccs.add(scc);
        }
    }
    
    public static class SCCResult {
        public final List<List<Integer>> components;
        public final int[] nodeToComponent;
        
        public SCCResult(List<List<Integer>> components, int[] nodeToComponent) {
            this.components = components;
            this.nodeToComponent = nodeToComponent;
        }
    }
}

