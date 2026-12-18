package com.scheduler;

import com.model.SimulationResult;
import com.model.TimeStepSnapshot;
import com.model.Process;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Comparator;

public class SJFScheduler implements Scheduler {

    private final List<Process> notYetArrived;
    private final List<Process> activeProcesses;
    private final List<Process> finishedProcesses = new ArrayList<>();
    private final List<TimeStepSnapshot> timeline = new ArrayList<>();

    private final int contextSwitchTime;
    private final int totalProcessCount;

    private int currentTime = 0;

    private Process lastRunProcess = null;
    private Process pendingProcess = null;
    private int csTicksRemaining = 0;

    public SJFScheduler(List<Process> processes, int contextSwitchTime) {
        this.notYetArrived = new ArrayList<>(processes);
        this.notYetArrived.sort(Comparator.comparingInt(Process::getArrivalTime));
        this.activeProcesses = new ArrayList<>();
        this.contextSwitchTime = contextSwitchTime;
        this.totalProcessCount = processes.size();
    }

    @Override
    public boolean hasNext() {
        return finishedProcesses.size() < totalProcessCount;
    }

    @Override
    public TimeStepSnapshot step() {
        admitArrivals();

        if (csTicksRemaining > 0) {
            csTicksRemaining--;
            String event = "Context switch" + (pendingProcess != null ? " (loading P" + pendingProcess.getpId() + ")" : "");
            if (csTicksRemaining == 0) {
                lastRunProcess = pendingProcess;
                pendingProcess = null;
            }
            TimeStepSnapshot snapshot = buildSnapshot(null, event);
            currentTime++;
            return snapshot;
        }

        Process candidate = selectShortestRemaining();

        if (candidate == null) {
            lastRunProcess = null;
            TimeStepSnapshot snapshot = buildSnapshot(null, null);
            currentTime++;
            return snapshot;
        }

        if (lastRunProcess != null && candidate != lastRunProcess && contextSwitchTime > 0) {
            pendingProcess = candidate;
            csTicksRemaining = contextSwitchTime - 1;
            String event = "Context switch (preempting to P" + candidate.getpId() + ")";
            if (csTicksRemaining == 0) {
                lastRunProcess = pendingProcess;
                pendingProcess = null;
            }
            TimeStepSnapshot snapshot = buildSnapshot(null, event);
            currentTime++;
            return snapshot;
        }

        if (!candidate.isHasStarted()) {
            candidate.setHasStarted(true);
            candidate.setFirstResponseTime(currentTime);
        }

        candidate.setRemainingTime(candidate.getRemainingTime() - 1);

        String event = null;
        if (candidate.getRemainingTime() == 0) {
            candidate.setFinishTime(currentTime + 1);
            activeProcesses.remove(candidate);
            finishedProcesses.add(candidate);
            event = "P" + candidate.getpId() + " finished";
        }

        lastRunProcess = candidate;
        TimeStepSnapshot snapshot = buildSnapshot(candidate, event);
        currentTime++;
        return snapshot;
    }

    private Process selectShortestRemaining() {
        Process best = null;
        for (Process p : activeProcesses) {
            if (best == null
                    || p.getRemainingTime() < best.getRemainingTime()
                    || (p.getRemainingTime() == best.getRemainingTime() && p.getArrivalTime() < best.getArrivalTime())
                    || (p.getRemainingTime() == best.getRemainingTime() && p.getArrivalTime() == best.getArrivalTime() && p.getpId() < best.getpId())) {
                best = p;
            }
        }
        return best;
    }

    private void admitArrivals() {
        List<Process> toAdd = new ArrayList<>();
        for (Process p : notYetArrived) {
            if (p.getArrivalTime() <= currentTime) {
                toAdd.add(p);
            }
        }
        notYetArrived.removeAll(toAdd);
        activeProcesses.addAll(toAdd);
    }

    private TimeStepSnapshot buildSnapshot(Process running, String event) {
        List<Process> waiting = new ArrayList<>(activeProcesses);
        waiting.remove(running);
        return new TimeStepSnapshot(currentTime, running, waiting, Collections.emptyList(), event);
    }

    @Override
    public SimulationResult run() {
        while (hasNext()) {
            timeline.add(step());
        }
        return new SimulationResult(finishedProcesses, timeline);
    }
}