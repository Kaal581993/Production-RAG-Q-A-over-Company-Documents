package com.llm.app.service;


import jakarta.inject.Singleton;
import java.util.UUID;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import com.llm.app.model.Citation;

@Singleton
public class TracingService {

    private final Map<String, Long> startTimes = new HashMap<>();
    private final Map<String, Map<String, Long>> stageLatencies = new HashMap<>();


    public String startTrace(String question, String userRole) {
        if (question == null) question = "";
        if (userRole == null) userRole = "";

        String traceId = "tr_" + UUID.randomUUID().toString().substring(0, 8);
        startTimes.put(traceId, System.currentTimeMillis());
        stageLatencies.put(traceId, new HashMap<>());
        return traceId;
    }

    public void recordStage(String traceId, String stageName, long startTime, long endTime) {
        if (stageLatencies.containsKey(traceId)) {
            long latency = endTime - startTime;
            stageLatencies.get(traceId).put(stageName, latency);
        }
    }

    public void finishTrace(String traceId, String answer, List<Citation> citations, long totalLatency) {
        if (traceId == null) return;

        // In a real implementation, this would persist the trace to a database
        // For now, we just clean up the in-memory state
        startTimes.remove(traceId);
        stageLatencies.remove(traceId);
    }

    public Map<String, Long> getStageLatencies(String traceId) {
        return stageLatencies.getOrDefault(traceId, new HashMap<>());
    }
}