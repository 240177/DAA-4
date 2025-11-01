package org.example.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class DatasetGenerator {
    
    public static void generateAllDatasets(String outputDir) throws IOException {
        generateSmallDatasets(outputDir);
        generateMediumDatasets(outputDir);
        generateLargeDatasets(outputDir);
    }
    
    private static void generateSmallDatasets(String dir) throws IOException {
        generateDataset(dir + "/small_cyclic.json", 7, 9, true, true, 0);
        generateDataset(dir + "/small_dag.json", 8, 10, true, false, 0);
        generateDataset(dir + "/small_mixed.json", 10, 14, true, true, 0);
    }
    
    private static void generateMediumDatasets(String dir) throws IOException {
        generateDataset(dir + "/medium_sparse.json", 15, 18, true, true, 0);
        generateDataset(dir + "/medium_dense.json", 12, 35, true, true, 0);
        generateDataset(dir + "/medium_multi_scc.json", 20, 28, true, true, 0);
    }
    
    private static void generateLargeDatasets(String dir) throws IOException {
        generateDataset(dir + "/large_sparse.json", 30, 40, true, true, 0);
        generateDataset(dir + "/large_dense.json", 25, 90, true, true, 0);
        generateDataset(dir + "/large_dag.json", 50, 80, true, false, 0);
    }
    
    private static void generateDataset(String filepath, int n, int numEdges, boolean directed, boolean allowCycles, int source) throws IOException {
        Random rand = new Random(filepath.hashCode());
        
        Map<String, Object> data = new HashMap<>();
        data.put("directed", directed);
        data.put("n", n);
        data.put("source", source);
        data.put("weight_model", "edge");
        
        Set<String> edgeSet = new HashSet<>();
        List<Map<String, Integer>> edges = new ArrayList<>();
        
        if (!allowCycles) {
            int edgeCount = 0;
            while (edgeCount < numEdges && edgeCount < n * (n - 1) / 2) {
                int u = rand.nextInt(n);
                int v = rand.nextInt(n);
                
                if (u < v) {
                    String key = u + "-" + v;
                    if (!edgeSet.contains(key)) {
                        edgeSet.add(key);
                        Map<String, Integer> edge = new HashMap<>();
                        edge.put("u", u);
                        edge.put("v", v);
                        edge.put("w", rand.nextInt(10) + 1);
                        edges.add(edge);
                        edgeCount++;
                    }
                }
            }
        } else {
            int edgeCount = 0;
            while (edgeCount < numEdges) {
                int u = rand.nextInt(n);
                int v = rand.nextInt(n);
                
                if (u != v) {
                    String key = u + "-" + v;
                    if (!edgeSet.contains(key)) {
                        edgeSet.add(key);
                        Map<String, Integer> edge = new HashMap<>();
                        edge.put("u", u);
                        edge.put("v", v);
                        edge.put("w", rand.nextInt(10) + 1);
                        edges.add(edge);
                        edgeCount++;
                    }
                }
            }
        }
        
        data.put("edges", edges);
        
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (FileWriter writer = new FileWriter(filepath)) {
            gson.toJson(data, writer);
        }
    }
}

