package com.model;

import java.util.ArrayList;
import java.util.List;

public class TestCase {

    private final String name;
    private final List<Process> processes;
    private final int quantum;
    private final int contextSwitchTime;
    private final int agingConstant;

    public TestCase(String name, List<Process> processes, int quantum,
                    int contextSwitchTime, int agingConstant) {
        this.name = name;
        this.processes = processes;
        this.quantum = quantum;
        this.contextSwitchTime = contextSwitchTime;
        this.agingConstant = agingConstant;
    }

    public List<Process> getProcessesCopy() {
        List<Process> copy = new ArrayList<>();
        for (Process p : processes) {
            copy.add(new Process(p));
        }
        return copy;
    }

    public String getName() {
        return name;
    }

    public int getQuantum() {
        return quantum;
    }

    public int getContextSwitchTime() {
        return contextSwitchTime;
    }

    public int getAgingConstant() {
        return agingConstant;
    }

    public TestCase withQuantumAndCS(int newQuantum, int newContextSwitchTime) {
        return new TestCase(name, processes, newQuantum, newContextSwitchTime, agingConstant);
    }
}
