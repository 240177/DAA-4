package org.example.graph;

import java.util.*;

public class Graph {
    private final int n;
    private final List<List<Edge>> adj;
    private final boolean directed;

    public Graph(int n, boolean directed) {
        this.n = n;
        this.directed = directed;
        this.adj = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }
    }

    public void addEdge(int u, int v, int weight) {
        adj.get(u).add(new Edge(v, weight));
        if (!directed) {
            adj.get(v).add(new Edge(u, weight));
        }
    }

    public int getN() {
        return n;
    }

    public List<Edge> getAdjacent(int u) {
        return adj.get(u);
    }

    public boolean isDirected() {
        return directed;
    }

    public static class Edge {
        public final int to;
        public final int weight;

        public Edge(int to, int weight) {
            this.to = to;
            this.weight = weight;
        }
    }
}

