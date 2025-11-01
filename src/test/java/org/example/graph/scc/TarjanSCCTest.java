package org.example.graph.scc;

import org.example.graph.Graph;
import org.example.metrics.Metrics;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TarjanSCCTest {
    
    @Test
    void testSimpleCycle() {
        Graph graph = new Graph(3, true);
        graph.addEdge(0, 1, 1);
        graph.addEdge(1, 2, 1);
        graph.addEdge(2, 0, 1);
        
        Metrics metrics = new Metrics();
        TarjanSCC tarjan = new TarjanSCC(graph, metrics);
        TarjanSCC.SCCResult result = tarjan.findSCC();
        
        assertEquals(1, result.components.size());
        assertEquals(3, result.components.get(0).size());
    }
    
    @Test
    void testMultipleSCCs() {
        Graph graph = new Graph(4, true);
        graph.addEdge(0, 1, 1);
        graph.addEdge(1, 0, 1);
        graph.addEdge(2, 3, 1);
        graph.addEdge(3, 2, 1);
        
        Metrics metrics = new Metrics();
        TarjanSCC tarjan = new TarjanSCC(graph, metrics);
        TarjanSCC.SCCResult result = tarjan.findSCC();
        
        assertEquals(2, result.components.size());
    }
    
    @Test
    void testDAG() {
        Graph graph = new Graph(4, true);
        graph.addEdge(0, 1, 1);
        graph.addEdge(1, 2, 1);
        graph.addEdge(2, 3, 1);
        
        Metrics metrics = new Metrics();
        TarjanSCC tarjan = new TarjanSCC(graph, metrics);
        TarjanSCC.SCCResult result = tarjan.findSCC();
        
        assertEquals(4, result.components.size());
    }
    
    @Test
    void testSingleNode() {
        Graph graph = new Graph(1, true);
        
        Metrics metrics = new Metrics();
        TarjanSCC tarjan = new TarjanSCC(graph, metrics);
        TarjanSCC.SCCResult result = tarjan.findSCC();
        
        assertEquals(1, result.components.size());
        assertEquals(1, result.components.get(0).size());
    }
}

