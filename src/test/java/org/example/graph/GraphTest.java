package org.example.graph;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

class GraphTest {
    
    @Test
    void testGraphCreation() {
        Graph graph = new Graph(5, true);
        assertEquals(5, graph.getN());
        assertTrue(graph.isDirected());
    }
    
    @Test
    void testAddEdge() {
        Graph graph = new Graph(3, true);
        graph.addEdge(0, 1, 5);
        graph.addEdge(1, 2, 3);
        
        List<Graph.Edge> edges = graph.getAdjacent(0);
        assertEquals(1, edges.size());
        assertEquals(1, edges.get(0).to);
        assertEquals(5, edges.get(0).weight);
    }
    
    @Test
    void testUndirectedGraph() {
        Graph graph = new Graph(3, false);
        graph.addEdge(0, 1, 5);
        
        assertEquals(1, graph.getAdjacent(0).size());
        assertEquals(1, graph.getAdjacent(1).size());
    }
}

