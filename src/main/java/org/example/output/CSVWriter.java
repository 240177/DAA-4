package org.example.output;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Locale;

public class CSVWriter {
    
    public static void writeSCCResults(String filepath, List<SCCRecord> records) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filepath))) {
            writer.println("Dataset,Nodes,Edges,NumSCCs,LargestSCC,TimeMs,Operations");
            
            for (SCCRecord record : records) {
                writer.printf(Locale.US, "%s,%d,%d,%d,%d,%.4f,%d%n",
                    record.dataset,
                    record.nodes,
                    record.edges,
                    record.numSCCs,
                    record.largestSCC,
                    record.timeMs,
                    record.operations);
            }
        }
    }
    
    public static void writeTopoResults(String filepath, List<TopoRecord> records) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filepath))) {
            writer.println("Dataset,Nodes,CondensationNodes,Success,TimeMs,Operations");
            
            for (TopoRecord record : records) {
                writer.printf(Locale.US, "%s,%d,%d,%b,%.4f,%d%n",
                    record.dataset,
                    record.nodes,
                    record.condensationNodes,
                    record.success,
                    record.timeMs,
                    record.operations);
            }
        }
    }
    
    public static void writeDAGSPResults(String filepath, List<DAGSPRecord> records) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filepath))) {
            writer.println("Dataset,Nodes,Source,Algorithm,MaxDistance,PathLength,TimeMs,Operations");
            
            for (DAGSPRecord record : records) {
                writer.printf(Locale.US, "%s,%d,%d,%s,%d,%d,%.4f,%d%n",
                    record.dataset,
                    record.nodes,
                    record.source,
                    record.algorithm,
                    record.maxDistance,
                    record.pathLength,
                    record.timeMs,
                    record.operations);
            }
        }
    }
    
    public static void writeSCCDetails(String filepath, String dataset, List<List<Integer>> components) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filepath))) {
            writer.println("Dataset,ComponentID,Size,Nodes");
            
            for (int i = 0; i < components.size(); i++) {
                List<Integer> component = components.get(i);
                writer.printf("%s,%d,%d,\"%s\"%n",
                    dataset,
                    i,
                    component.size(),
                    component.toString().replaceAll("[\\[\\]]", ""));
            }
        }
    }
    
    public static class SCCRecord {
        public String dataset;
        public int nodes;
        public int edges;
        public int numSCCs;
        public int largestSCC;
        public double timeMs;
        public long operations;
        
        public SCCRecord(String dataset, int nodes, int edges, int numSCCs, int largestSCC, double timeMs, long operations) {
            this.dataset = dataset;
            this.nodes = nodes;
            this.edges = edges;
            this.numSCCs = numSCCs;
            this.largestSCC = largestSCC;
            this.timeMs = timeMs;
            this.operations = operations;
        }
    }
    
    public static class TopoRecord {
        public String dataset;
        public int nodes;
        public int condensationNodes;
        public boolean success;
        public double timeMs;
        public long operations;
        
        public TopoRecord(String dataset, int nodes, int condensationNodes, boolean success, double timeMs, long operations) {
            this.dataset = dataset;
            this.nodes = nodes;
            this.condensationNodes = condensationNodes;
            this.success = success;
            this.timeMs = timeMs;
            this.operations = operations;
        }
    }
    
    public static class DAGSPRecord {
        public String dataset;
        public int nodes;
        public int source;
        public String algorithm;
        public int maxDistance;
        public int pathLength;
        public double timeMs;
        public long operations;
        
        public DAGSPRecord(String dataset, int nodes, int source, String algorithm, int maxDistance, int pathLength, double timeMs, long operations) {
            this.dataset = dataset;
            this.nodes = nodes;
            this.source = source;
            this.algorithm = algorithm;
            this.maxDistance = maxDistance;
            this.pathLength = pathLength;
            this.timeMs = timeMs;
            this.operations = operations;
        }
    }
}

