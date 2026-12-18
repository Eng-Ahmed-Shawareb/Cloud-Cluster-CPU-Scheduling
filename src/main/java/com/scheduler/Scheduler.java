package com.scheduler;

import com.model.SimulationResult;
import com.model.TimeStepSnapshot;

public interface Scheduler {
    public TimeStepSnapshot step();
    public boolean hasNext();
    public SimulationResult run();
}
