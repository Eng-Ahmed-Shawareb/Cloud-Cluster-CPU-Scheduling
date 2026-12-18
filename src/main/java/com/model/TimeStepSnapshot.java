package com.model;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TimeStepSnapshot {

    private final int time;
    private final Process runningProcess;
    private final List<Process> tier1Snapshot;
    private final List<Process> tier2Snapshot;
    private final String event;

    public TimeStepSnapshot(int time, Process runningProcess, List<Process> tier1Queue,
                            List<Process> tier2Queue, String event) {
        this.time = time;
        this.runningProcess = (runningProcess == null) ? null : new Process(runningProcess);
        this.tier1Snapshot = deepCopy(tier1Queue);
        this.tier2Snapshot = deepCopy(tier2Queue);
        this.event = event;
    }

    private static List<Process> deepCopy(List<Process> source) {
        List<Process> copy = new ArrayList<>();
        if (source != null) {
            for (Process p : source) {
                copy.add(new Process(p));
            }
        }
        return copy;
    }

    public int getTime() {
        return time;
    }

    public Process getRunningProcess() {
        return runningProcess == null ? null : new Process(runningProcess);
    }

    public List<Process> getTier1Snapshot() {
        return Collections.unmodifiableList(tier1Snapshot);
    }

    public List<Process> getTier2Snapshot() {
        return Collections.unmodifiableList(tier2Snapshot);
    }

    public String getEvent() {
        return event;
    }

    private String formatQueue(List<Process> queue) {
        if (queue == null || queue.isEmpty()) {
            return "[Empty]";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < queue.size(); i++) {
            sb.append(queue.get(i));
            if (i < queue.size() - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Time ").append(time).append(" | Running: ")
                .append(runningProcess == null ? "IDLE/CS" : runningProcess.toString());
        if (event != null && !event.isEmpty()) {
            sb.append(" | Event: ").append(event);
        }
        sb.append("\n  Tier 1: ").append(formatQueue(tier1Snapshot));
        sb.append("\n  Tier 2: ").append(formatQueue(tier2Snapshot));
        return sb.toString();
    }
}