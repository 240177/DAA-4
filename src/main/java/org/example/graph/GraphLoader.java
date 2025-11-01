package org.example.graph;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;

import java.io.FileReader;
import java.io.IOException;

public class GraphLoader {
    
    public static GraphData loadFromJson(String filePath) throws IOException {
        Gson gson = new Gson();
        JsonObject json = gson.fromJson(new FileReader(filePath), JsonObject.class);
        
        boolean directed = json.get("directed").getAsBoolean();
        int n = json.get("n").getAsInt();
        
        Graph graph = new Graph(n, directed);
        
        JsonArray edges = json.getAsJsonArray("edges");
        for (int i = 0; i < edges.size(); i++) {
            JsonObject edge = edges.get(i).getAsJsonObject();
            int u = edge.get("u").getAsInt();
            int v = edge.get("v").getAsInt();
            int w = edge.get("w").getAsInt();
            graph.addEdge(u, v, w);
        }
        
        int source = json.has("source") ? json.get("source").getAsInt() : 0;
        String weightModel = json.has("weight_model") ? json.get("weight_model").getAsString() : "edge";
        
        return new GraphData(graph, source, weightModel);
    }
    
    public static class GraphData {
        public final Graph graph;
        public final int source;
        public final String weightModel;
        
        public GraphData(Graph graph, int source, String weightModel) {
            this.graph = graph;
            this.source = source;
            this.weightModel = weightModel;
        }
    }
}

