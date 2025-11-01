package org.example.graph.dagsp;

import org.example.graph.Graph;
import org.example.metrics.Metrics;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

class DAGShortestPathTest {
    
    @Test
    void testShortestPath() {
        Graph graph = new Graph(4, true);
        graph.addEdge(0, 1, 2);
        graph.addEdge(0, 2, 5);
        graph.addEdge(1, 2, 1);
        graph.addEdge(2, 3, 3);
        
        Metrics metrics = new Metrics();
        DAGShortestPath dagSP = new DAGShortestPath(graph, metrics);
        DAGShortestPath.PathResult result = dagSP.shortestPath(0);
        
        assertNotNull(result);
        assertEquals(0, result.distances[0]);
        assertEquals(2, result.distances[1]);
        assertEquals(3, result.distances[2]);
        assertEquals(6, result.distances[3]);
    }
    
    @Test
    void testLongestPath() {
        Graph graph = new Graph(4, true);
        graph.addEdge(0, 1, 2);
        graph.addEdge(0, 2, 5);
        graph.addEdge(1, 2, 1);
        graph.addEdge(2, 3, 3);
        
        Metrics metrics = new Metrics();
        DAGShortestPath dagLP = new DAGShortestPath(graph, metrics);
        DAGShortestPath.PathResult result = dagLP.longestPath(0);
        
        assertNotNull(result);
        assertEquals(0, result.distances[0]);
        assertEquals(2, result.distances[1]);
        assertEquals(5, result.distances[2]);
        assertEquals(8, result.distances[3]);
    }
    
    @Test
    void testPathReconstruction() {
        Graph graph = new Graph(4, true);
        graph.addEdge(0, 1, 2);
        graph.addEdge(1, 2, 1);
        graph.addEdge(2, 3, 3);
        
        Metrics metrics = new Metrics();
        DAGShortestPath dagSP = new DAGShortestPath(graph, metrics);
        DAGShortestPath.PathResult result = dagSP.shortestPath(0);
        
        List<Integer> path = DAGShortestPath.reconstructPath(3, result.parents);
        assertNotNull(path);
        assertEquals(4, path.size());
        assertEquals(0, path.get(0));
        assertEquals(1, path.get(1));
        assertEquals(2, path.get(2));
        assertEquals(3, path.get(3));
    }
    
    @Test
    void testDisconnectedNodes() {
        Graph graph = new Graph(4, true);
        graph.addEdge(0, 1, 2);
        graph.addEdge(2, 3, 3);
        
        Metrics metrics = new Metrics();
        DAGShortestPath dagSP = new DAGShortestPath(graph, metrics);
        DAGShortestPath.PathResult result = dagSP.shortestPath(0);
        
        assertNotNull(result);
        assertEquals(0, result.distances[0]);
        assertEquals(2, result.distances[1]);
        assertEquals(Integer.MAX_VALUE, result.distances[2]);
        assertEquals(Integer.MAX_VALUE, result.distances[3]);
    }
}

