package com.model;

import java.util.Collections;
import java.util.List;

public class SimulationResult {

    private final List<Process> finishedProcesses;
    private final List<TimeStepSnapshot> timeline;

    private double avgWaitingTime;
    private double avgTurnaroundTime;
    private double avgResponseTime;

    public SimulationResult(List<Process> finishedProcesses, List<TimeStepSnapshot> timeline) {
        this.finishedProcesses = finishedProcesses;
        this.timeline = timeline;
        computeAverages();
    }

    public void computeAverages() {
        if (finishedProcesses == null || finishedProcesses.isEmpty()) {
            avgWaitingTime = 0.0;
            avgTurnaroundTime = 0.0;
            avgResponseTime = 0.0;
            return;
        }

        int totalWaiting = 0;
        int totalTurnaround = 0;
        int totalResponse = 0;

        for (Process p : finishedProcesses) {
            totalWaiting += p.getWaitingTime();
            totalTurnaround += p.getTurnaroundTime();
            totalResponse += p.getResponseTime();
        }

        int n = finishedProcesses.size();
        avgWaitingTime = (double) totalWaiting / n;
        avgTurnaroundTime = (double) totalTurnaround / n;
        avgResponseTime = (double) totalResponse / n;
    }

    public void printReport() {
        System.out.printf("%-6s %-10s %-8s %-10s %-10s %-10s %-12s%n",
                "PID", "Arrival", "Burst", "Finish", "Waiting", "Response", "Turnaround");

        for (Process p : finishedProcesses) {
            System.out.printf("%-6s %-10d %-8d %-10d %-10d %-10d %-12d%n",
                    "P" + p.getpId(),
                    p.getArrivalTime(),
                    p.getBurstTime(),
                    p.getFinishTime(),
                    p.getWaitingTime(),
                    p.getResponseTime(),
                    p.getTurnaroundTime());
        }

        System.out.println();
        System.out.printf("Average Waiting Time:    %.2f%n", avgWaitingTime);
        System.out.printf("Average Turnaround Time: %.2f%n", avgTurnaroundTime);
        System.out.printf("Average Response Time:   %.2f%n", avgResponseTime);
    }

    public void printTimeline() {
        for (TimeStepSnapshot snapshot : timeline) {
            System.out.println(snapshot);
        }
    }

    public List<Process> getFinishedProcesses() {
        return Collections.unmodifiableList(finishedProcesses);
    }

    public List<TimeStepSnapshot> getTimeline() {
        return Collections.unmodifiableList(timeline);
    }

    public double getAvgWaitingTime() {
        return avgWaitingTime;
    }

    public double getAvgTurnaroundTime() {
        return avgTurnaroundTime;
    }

    public double getAvgResponseTime() {
        return avgResponseTime;
    }
}
