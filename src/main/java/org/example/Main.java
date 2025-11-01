package org.example;

import org.example.data.DatasetGenerator;
import org.example.graph.*;
import org.example.graph.dagsp.DAGShortestPath;
import org.example.graph.scc.CondensationGraph;
import org.example.graph.scc.TarjanSCC;
import org.example.graph.topo.TopologicalSort;
import org.example.metrics.Metrics;
import org.example.output.CSVWriter;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        try {
            String dataDir = "data";
            String resultsDir = "results";
            File dir = new File(dataDir);
            File resDir = new File(resultsDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            if (!resDir.exists()) {
                resDir.mkdirs();
            }
            
            System.out.println("Generating datasets...");
            DatasetGenerator.generateAllDatasets(dataDir);
            System.out.println("Datasets generated successfully.\n");
            
            List<CSVWriter.SCCRecord> sccRecords = new ArrayList<>();
            List<CSVWriter.TopoRecord> topoRecords = new ArrayList<>();
            List<CSVWriter.DAGSPRecord> dagspRecords = new ArrayList<>();
            
            String[] datasets = {
                "task_requirements/tasks (1).json",
                "data/small_cyclic.json",
                "data/small_dag.json",
                "data/small_mixed.json",
                "data/medium_sparse.json",
                "data/medium_dense.json",
                "data/medium_multi_scc.json",
                "data/large_sparse.json",
                "data/large_dense.json",
                "data/large_dag.json"
            };
            
            for (String dataset : datasets) {
                File f = new File(dataset);
                if (!f.exists()) {
                    System.out.println("Skipping non-existent file: " + dataset);
                    continue;
                }
                
                System.out.println("=".repeat(70));
                System.out.println("Processing: " + dataset);
                System.out.println("=".repeat(70));
                
                GraphLoader.GraphData data = GraphLoader.loadFromJson(dataset);
                Graph graph = data.graph;
                int source = data.source;
                
                int edgeCount = 0;
                for (int i = 0; i < graph.getN(); i++) {
                    edgeCount += graph.getAdjacent(i).size();
                }
                
                String datasetName = new File(dataset).getName();
                System.out.println("Graph: n=" + graph.getN() + ", directed=" + graph.isDirected());
                
                Metrics sccMetrics = new Metrics();
                TarjanSCC tarjan = new TarjanSCC(graph, sccMetrics);
                TarjanSCC.SCCResult sccResult = tarjan.findSCC();
                
                int largestSCC = 0;
                for (List<Integer> component : sccResult.components) {
                    largestSCC = Math.max(largestSCC, component.size());
                }
                
                sccRecords.add(new CSVWriter.SCCRecord(
                    datasetName,
                    graph.getN(),
                    edgeCount,
                    sccResult.components.size(),
                    largestSCC,
                    sccMetrics.getTimeMillis(),
                    sccMetrics.getOperations()
                ));
                
                String sccDetailFile = resultsDir + "/scc_details_" + datasetName.replace(".json", ".csv");
                CSVWriter.writeSCCDetails(sccDetailFile, datasetName, sccResult.components);
                
                System.out.println("\n--- Strongly Connected Components ---");
                System.out.println("Number of SCCs: " + sccResult.components.size());
                for (int i = 0; i < sccResult.components.size(); i++) {
                    List<Integer> component = sccResult.components.get(i);
                    System.out.println("SCC " + i + " (size " + component.size() + "): " + component);
                }
                System.out.println("SCC Time: " + sccMetrics.getTimeMillis() + " ms");
                System.out.println("SCC Operations: " + sccMetrics.getOperations());
                
                Graph condensation = CondensationGraph.buildCondensation(graph, sccResult);
                System.out.println("\n--- Condensation Graph ---");
                System.out.println("Condensation nodes: " + condensation.getN());
                
                Metrics topoMetrics = new Metrics();
                TopologicalSort topoSort = new TopologicalSort(condensation, topoMetrics);
                List<Integer> topoOrder = topoSort.kahnSort();
                
                topoRecords.add(new CSVWriter.TopoRecord(
                    datasetName,
                    graph.getN(),
                    condensation.getN(),
                    topoOrder != null,
                    topoMetrics.getTimeMillis(),
                    topoMetrics.getOperations()
                ));
                
                System.out.println("\n--- Topological Sort ---");
                if (topoOrder != null) {
                    System.out.println("Topological order (condensation): " + topoOrder);
                    System.out.println("Topo Time: " + topoMetrics.getTimeMillis() + " ms");
                    System.out.println("Topo Operations: " + topoMetrics.getOperations());
                } else {
                    System.out.println("Graph contains cycles (not a DAG)");
                }
                
                if (sccResult.components.size() == graph.getN()) {
                    System.out.println("\n--- Shortest/Longest Paths (DAG) ---");
                    
                    Metrics spMetrics = new Metrics();
                    DAGShortestPath dagSP = new DAGShortestPath(graph, spMetrics);
                    DAGShortestPath.PathResult shortestResult = dagSP.shortestPath(source);
                    
                    if (shortestResult != null) {
                        int maxShortestDist = 0;
                        int shortestPathLen = 0;
                        for (int i = 0; i < graph.getN(); i++) {
                            if (shortestResult.distances[i] != Integer.MAX_VALUE) {
                                maxShortestDist = Math.max(maxShortestDist, shortestResult.distances[i]);
                                List<Integer> path = DAGShortestPath.reconstructPath(i, shortestResult.parents);
                                if (path != null) {
                                    shortestPathLen = Math.max(shortestPathLen, path.size());
                                }
                            }
                        }
                        
                        dagspRecords.add(new CSVWriter.DAGSPRecord(
                            datasetName,
                            graph.getN(),
                            source,
                            "Shortest",
                            maxShortestDist,
                            shortestPathLen,
                            spMetrics.getTimeMillis(),
                            spMetrics.getOperations()
                        ));
                        
                        System.out.println("Shortest paths from source " + source + ":");
                        for (int i = 0; i < graph.getN(); i++) {
                            if (shortestResult.distances[i] != Integer.MAX_VALUE) {
                                List<Integer> path = DAGShortestPath.reconstructPath(i, shortestResult.parents);
                                System.out.println("  to " + i + ": distance=" + shortestResult.distances[i] + ", path=" + path);
                            }
                        }
                        System.out.println("SP Time: " + spMetrics.getTimeMillis() + " ms");
                        System.out.println("SP Operations: " + spMetrics.getOperations());
                    }
                    
                    Metrics lpMetrics = new Metrics();
                    DAGShortestPath dagLP = new DAGShortestPath(graph, lpMetrics);
                    DAGShortestPath.PathResult longestResult = dagLP.longestPath(source);
                    
                    if (longestResult != null) {
                        int maxDist = Integer.MIN_VALUE;
                        int maxNode = -1;
                        for (int i = 0; i < graph.getN(); i++) {
                            if (longestResult.distances[i] > maxDist && longestResult.distances[i] != Integer.MIN_VALUE) {
                                maxDist = longestResult.distances[i];
                                maxNode = i;
                            }
                        }
                        
                        if (maxNode != -1) {
                            List<Integer> criticalPath = DAGShortestPath.reconstructPath(maxNode, longestResult.parents);
                            
                            dagspRecords.add(new CSVWriter.DAGSPRecord(
                                datasetName,
                                graph.getN(),
                                source,
                                "Longest",
                                maxDist,
                                criticalPath != null ? criticalPath.size() : 0,
                                lpMetrics.getTimeMillis(),
                                lpMetrics.getOperations()
                            ));
                            
                            System.out.println("\nLongest path (critical path):");
                            System.out.println("  Length: " + maxDist);
                            System.out.println("  Path: " + criticalPath);
                            System.out.println("LP Time: " + lpMetrics.getTimeMillis() + " ms");
                            System.out.println("LP Operations: " + lpMetrics.getOperations());
                        }
                    }
                } else {
                    System.out.println("\n--- Graph contains cycles, skipping DAG shortest/longest paths ---");
                }
                
                System.out.println();
            }
            
            System.out.println("\n" + "=".repeat(70));
            System.out.println("Writing CSV results...");
            System.out.println("=".repeat(70));
            
            CSVWriter.writeSCCResults(resultsDir + "/scc_results.csv", sccRecords);
            System.out.println("Wrote: " + resultsDir + "/scc_results.csv");
            
            CSVWriter.writeTopoResults(resultsDir + "/topo_results.csv", topoRecords);
            System.out.println("Wrote: " + resultsDir + "/topo_results.csv");
            
            if (!dagspRecords.isEmpty()) {
                CSVWriter.writeDAGSPResults(resultsDir + "/dagsp_results.csv", dagspRecords);
                System.out.println("Wrote: " + resultsDir + "/dagsp_results.csv");
            }
            
            System.out.println("\nAll results saved to " + resultsDir + "/ directory");
            System.out.println("Total CSV files generated: " + (sccRecords.size() + 3));
            
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
