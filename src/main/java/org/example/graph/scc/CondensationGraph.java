package org.example.graph.scc;

import org.example.graph.Graph;

import java.util.*;

public class CondensationGraph {
    
    public static Graph buildCondensation(Graph original, TarjanSCC.SCCResult sccResult) {
        int numComponents = sccResult.components.size();
        Graph condensation = new Graph(numComponents, true);
        
        Set<String> addedEdges = new HashSet<>();
        
        for (int u = 0; u < original.getN(); u++) {
            int compU = sccResult.nodeToComponent[u];
            
            for (Graph.Edge edge : original.getAdjacent(u)) {
                int v = edge.to;
                int compV = sccResult.nodeToComponent[v];
                
                if (compU != compV) {
                    String edgeKey = compU + "->" + compV;
                    if (!addedEdges.contains(edgeKey)) {
                        condensation.addEdge(compU, compV, edge.weight);
                        addedEdges.add(edgeKey);
                    }
                }
            }
        }
        
        return condensation;
    }
}

