package com.engine;

import com.model.SimulationResult;
import com.model.TimeStepSnapshot;
import com.scheduler.Scheduler;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class Simulator {

    private final Scheduler scheduler;
    private SimulationResult result;

    public Simulator(Scheduler scheduler) {
        this.scheduler = scheduler;
    }

    public SimulationResult runSimulation() {
        this.result = scheduler.run();
        return this.result;
    }

    public SimulationResult getResult() {
        if (result == null) {
            throw new IllegalStateException("Simulation has not been run yet. Call runSimulation() first.");
        }
        return result;
    }

    public void printReport() {
        getResult().printReport();
    }

    public void printTimeline() {
        getResult().printTimeline();
    }

    public void exportTimelineToCsv(String filePath) throws IOException {
        List<TimeStepSnapshot> timeline = getResult().getTimeline();
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write("time,runningProcess,event\n");
            for (TimeStepSnapshot snapshot : timeline) {
                String running = snapshot.getRunningProcess() == null
                        ? "IDLE"
                        : "P" + snapshot.getRunningProcess().getpId();
                String event = snapshot.getEvent() == null ? "" : snapshot.getEvent().replace(",", ";");
                writer.write(snapshot.getTime() + "," + running + "," + event + "\n");
            }
        }
    }

    public void exportMetricsToCsv(String filePath, String testCaseLabel) throws IOException {
        SimulationResult r = getResult();
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write("testCase,pid,arrival,burst,finish,waiting,response,turnaround\n");
            r.getFinishedProcesses().forEach(p -> {
                try {
                    writer.write(String.join(",",
                            testCaseLabel,
                            "P" + p.getpId(),
                            String.valueOf(p.getArrivalTime()),
                            String.valueOf(p.getBurstTime()),
                            String.valueOf(p.getFinishTime()),
                            String.valueOf(p.getWaitingTime()),
                            String.valueOf(p.getResponseTime()),
                            String.valueOf(p.getTurnaroundTime())) + "\n");
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
            writer.write(String.format("%s,AVERAGE,,,,%.2f,%.2f,%.2f%n",
                    testCaseLabel, r.getAvgWaitingTime(), r.getAvgResponseTime(), r.getAvgTurnaroundTime()));
        }
    }
}