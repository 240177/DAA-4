package org.example.graph.scc;

import org.example.graph.Graph;
import org.example.metrics.Metrics;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CondensationGraphTest {
    
    @Test
    void testCondensationOfCycle() {
        Graph graph = new Graph(3, true);
        graph.addEdge(0, 1, 1);
        graph.addEdge(1, 2, 1);
        graph.addEdge(2, 0, 1);
        
        Metrics metrics = new Metrics();
        TarjanSCC tarjan = new TarjanSCC(graph, metrics);
        TarjanSCC.SCCResult sccResult = tarjan.findSCC();
        
        Graph condensation = CondensationGraph.buildCondensation(graph, sccResult);
        
        assertEquals(1, condensation.getN());
    }
    
    @Test
    void testCondensationOfMixedGraph() {
        Graph graph = new Graph(5, true);
        graph.addEdge(0, 1, 1);
        graph.addEdge(1, 2, 1);
        graph.addEdge(2, 1, 1);
        graph.addEdge(2, 3, 1);
        graph.addEdge(3, 4, 1);
        
        Metrics metrics = new Metrics();
        TarjanSCC tarjan = new TarjanSCC(graph, metrics);
        TarjanSCC.SCCResult sccResult = tarjan.findSCC();
        
        Graph condensation = CondensationGraph.buildCondensation(graph, sccResult);
        
        assertTrue(condensation.getN() < 5);
        assertTrue(condensation.getN() > 0);
    }
}

