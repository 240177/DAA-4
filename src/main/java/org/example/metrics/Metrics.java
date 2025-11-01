package org.example.metrics;

public class Metrics {
    private long operations;
    private long startTime;
    private long endTime;
    
    public void startTiming() {
        startTime = System.nanoTime();
    }
    
    public void stopTiming() {
        endTime = System.nanoTime();
    }
    
    public void incrementOperations() {
        operations++;
    }
    
    public void addOperations(long count) {
        operations += count;
    }
    
    public long getOperations() {
        return operations;
    }
    
    public long getTimeNanos() {
        return endTime - startTime;
    }
    
    public double getTimeMillis() {
        return (endTime - startTime) / 1_000_000.0;
    }
    
    public void reset() {
        operations = 0;
        startTime = 0;
        endTime = 0;
    }
}

