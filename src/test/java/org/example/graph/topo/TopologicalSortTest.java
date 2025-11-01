package org.example.graph.topo;

import org.example.graph.Graph;
import org.example.metrics.Metrics;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

class TopologicalSortTest {
    
    @Test
    void testSimpleDAG() {
        Graph graph = new Graph(4, true);
        graph.addEdge(0, 1, 1);
        graph.addEdge(0, 2, 1);
        graph.addEdge(1, 3, 1);
        graph.addEdge(2, 3, 1);
        
        Metrics metrics = new Metrics();
        TopologicalSort topoSort = new TopologicalSort(graph, metrics);
        List<Integer> order = topoSort.kahnSort();
        
        assertNotNull(order);
        assertEquals(4, order.size());
        assertTrue(order.indexOf(0) < order.indexOf(1));
        assertTrue(order.indexOf(0) < order.indexOf(2));
        assertTrue(order.indexOf(1) < order.indexOf(3));
        assertTrue(order.indexOf(2) < order.indexOf(3));
    }
    
    @Test
    void testCyclicGraph() {
        Graph graph = new Graph(3, true);
        graph.addEdge(0, 1, 1);
        graph.addEdge(1, 2, 1);
        graph.addEdge(2, 0, 1);
        
        Metrics metrics = new Metrics();
        TopologicalSort topoSort = new TopologicalSort(graph, metrics);
        List<Integer> order = topoSort.kahnSort();
        
        assertNull(order);
    }
    
    @Test
    void testDFSSort() {
        Graph graph = new Graph(4, true);
        graph.addEdge(0, 1, 1);
        graph.addEdge(0, 2, 1);
        graph.addEdge(1, 3, 1);
        graph.addEdge(2, 3, 1);
        
        Metrics metrics = new Metrics();
        TopologicalSort topoSort = new TopologicalSort(graph, metrics);
        List<Integer> order = topoSort.dfsSort();
        
        assertNotNull(order);
        assertEquals(4, order.size());
        assertTrue(order.indexOf(0) < order.indexOf(1));
        assertTrue(order.indexOf(0) < order.indexOf(2));
        assertTrue(order.indexOf(1) < order.indexOf(3));
        assertTrue(order.indexOf(2) < order.indexOf(3));
    }
    
    @Test
    void testLinearChain() {
        Graph graph = new Graph(5, true);
        graph.addEdge(0, 1, 1);
        graph.addEdge(1, 2, 1);
        graph.addEdge(2, 3, 1);
        graph.addEdge(3, 4, 1);
        
        Metrics metrics = new Metrics();
        TopologicalSort topoSort = new TopologicalSort(graph, metrics);
        List<Integer> order = topoSort.kahnSort();
        
        assertNotNull(order);
        assertEquals(5, order.size());
        assertEquals(0, order.get(0));
        assertEquals(4, order.get(4));
    }
}

