package com.scheduler;

import com.model.Process;
import com.model.SimulationResult;
import com.model.TimeStepSnapshot;

import java.util.*;

public class ACSScheduler implements Scheduler {

    private final List<Process> notYetArrived;
    private final LinkedList<Process> tier1Queue = new LinkedList<>();
    private final List<Process> tier2Queue = new ArrayList<>();
    private final List<Process> finishedProcesses = new ArrayList<>();
    private final List<TimeStepSnapshot> timeline = new ArrayList<>();

    private final int quantum;
    private final int contextSwitchTime;
    private final int agingConstant;
    private final int totalProcessCount;

    private int currentTime = 0;

    private Process runningProcess = null;
    private int runningTier = 0;
    private int quantumUsed = 0;

    private Process lastRunProcess = null;
    private Process pendingProcess = null;
    private int pendingTier = 0;
    private int csTicksRemaining = 0;

    public ACSScheduler(List<Process> processes, int quantum, int contextSwitchTime, int agingConstant) {
        this.notYetArrived = new ArrayList<>(processes);
        this.notYetArrived.sort(Comparator.comparingInt(Process::getArrivalTime));
        this.quantum = quantum;
        this.contextSwitchTime = contextSwitchTime;
        this.agingConstant = agingConstant;
        this.totalProcessCount = processes.size();
    }

    @Override
    public boolean hasNext() {
        return finishedProcesses.size() < totalProcessCount;
    }

    @Override
    public TimeStepSnapshot step() {
        admitArrivals();
        applyAging();

        if (csTicksRemaining > 0) {
            csTicksRemaining--;
            String event = "Context switch" + (pendingProcess != null ? " (loading P" + pendingProcess.getpId() + ")" : "");
            if (csTicksRemaining == 0) {
                runningProcess = pendingProcess;
                runningTier = pendingTier;
                if (runningTier == 1) {
                    quantumUsed = 0;
                }
                pendingProcess = null;
            }
            TimeStepSnapshot snapshot = buildSnapshot(null, event);
            currentTime++;
            return snapshot;
        }

        if (runningProcess != null) {
            return runTick(runningProcess);
        }

        Process candidate;
        int candidateTier;

        if (!tier1Queue.isEmpty()) {
            candidate = tier1Queue.peek();
            candidateTier = 1;
        } else if (!tier2Queue.isEmpty()) {
            candidate = selectFromTier2();
            candidateTier = 2;
        } else {
            candidate = null;
            candidateTier = 0;
        }

        if (candidate == null) {
            lastRunProcess = null;
            TimeStepSnapshot snapshot = buildSnapshot(null, null);
            currentTime++;
            return snapshot;
        }

        if (lastRunProcess != null && candidate != lastRunProcess && contextSwitchTime > 0) {
            if (candidateTier == 1) {
                tier1Queue.remove(candidate);
            } else {
                tier2Queue.remove(candidate);
            }
            pendingProcess = candidate;
            pendingTier = candidateTier;
            csTicksRemaining = contextSwitchTime - 1;
            String event = "Context switch (loading P" + candidate.getpId() + ")";
            if (csTicksRemaining == 0) {
                runningProcess = pendingProcess;
                runningTier = pendingTier;
                if (runningTier == 1) {
                    quantumUsed = 0;
                }
                pendingProcess = null;
            }
            TimeStepSnapshot snapshot = buildSnapshot(null, event);
            currentTime++;
            return snapshot;
        }

        if (candidateTier == 1) {
            tier1Queue.remove(candidate);
        } else {
            tier2Queue.remove(candidate);
        }
        runningProcess = candidate;
        runningTier = candidateTier;
        quantumUsed = 0;
        return runTick(candidate);
    }

    private TimeStepSnapshot runTick(Process process) {
        if (!process.isHasStarted()) {
            process.setHasStarted(true);
            process.setFirstResponseTime(currentTime);
        }

        process.setRemainingTime(process.getRemainingTime() - 1);
        if (runningTier == 1) {
            quantumUsed++;
        }

        String event = null;

        if (process.getRemainingTime() == 0) {
            process.setFinishTime(currentTime + 1);
            finishedProcesses.add(process);
            event = "P" + process.getpId() + " finished";
            lastRunProcess = process;
            runningProcess = null;
            quantumUsed = 0;
        } else if (runningTier == 1 && quantumUsed == quantum) {
            process.setTier(2);
            process.setTierTwoEnterTime(currentTime + 1);
            process.setEffectivePriority(process.getInitialPriority());
            tier2Queue.add(process);
            event = "P" + process.getpId() + " quantum expired - demoted to Tier 2";
            lastRunProcess = process;
            runningProcess = null;
            quantumUsed = 0;
        } else {
            lastRunProcess = process;
        }

        TimeStepSnapshot snapshot = buildSnapshot(process, event);
        currentTime++;
        return snapshot;
    }

    private Process selectFromTier2() {
        Process best = null;
        for (Process p : tier2Queue) {
            if (best == null
                    || p.getEffectivePriority() < best.getEffectivePriority()
                    || (p.getEffectivePriority() == best.getEffectivePriority() && p.getTierTwoEnterTime() < best.getTierTwoEnterTime())
                    || (p.getEffectivePriority() == best.getEffectivePriority() && p.getTierTwoEnterTime() == best.getTierTwoEnterTime() && p.getpId() < best.getpId())) {
                best = p;
            }
        }
        return best;
    }

    private void applyAging() {
        if (agingConstant <= 0) {
            return;
        }
        for (Process p : tier2Queue) {
            int waitTime = currentTime - p.getTierTwoEnterTime();
            int newPriority = p.getInitialPriority() - (waitTime / agingConstant);
            p.setEffectivePriority(newPriority);
        }
    }

    private void admitArrivals() {
        List<Process> toAdd = new ArrayList<>();
        for (Process p : notYetArrived) {
            if (p.getArrivalTime() <= currentTime) {
                toAdd.add(p);
            }
        }
        notYetArrived.removeAll(toAdd);
        for (Process p : toAdd) {
            p.setTier(1);
            tier1Queue.add(p);
        }
    }

    private TimeStepSnapshot buildSnapshot(Process running, String event) {
        List<Process> tier1Display = new ArrayList<>(tier1Queue);
        List<Process> tier2Display = new ArrayList<>(tier2Queue);
        return new TimeStepSnapshot(currentTime, running, tier1Display, tier2Display, event);
    }

    @Override
    public SimulationResult run() {
        while (hasNext()) {
            timeline.add(step());
        }
        return new SimulationResult(finishedProcesses, timeline);
    }
}