# Cloud-Cluster CPU Scheduling Simulator

![CPU Scheduling Simulator Overview](docs/cloud_cluster_cpu_scheduling_illustration.png)

An **Operating Systems course project** written in Java that simulates CPU scheduling for containerized workloads. The project implements **Preemptive Shortest Job First (SJF)** and a custom **Adaptive Container Scheduler (ACS)** using Round Robin scheduling, priority-based demotion, and aging. It also accounts for context-switching overhead and evaluates scheduler performance using standard CPU scheduling metrics.

## Project Overview

The simulator models processes with different arrival times, CPU burst times, and initial priorities. It runs each test case using both scheduling algorithms and displays the execution timeline and performance report.

The **Preemptive SJF** scheduler always selects the available process with the shortest remaining CPU burst. If another process becomes the better candidate, the currently running process can be preempted. Context-switching time is included in the simulation timeline.

The **Adaptive Container Scheduler (ACS)** is a multi-level scheduling approach designed for mixed workloads:

1. **Tier 1 – Round Robin:** Every newly arrived process enters the Tier 1 ready queue and receives the configured time quantum.
2. **Tier 2 – Non-Preemptive Priority:** If a process uses its entire Tier 1 quantum without finishing, it is demoted to Tier 2. Tier 2 selects the process with the highest effective priority and runs it until completion. A lower numeric priority value represents a higher priority.
3. **Tier 3 – Aging:** Aging is applied to processes waiting in Tier 2. Their effective priority improves as their waiting time increases, helping prevent starvation.

## Operating Systems Concepts

- **CPU Scheduling:** Implements Preemptive SJF and a custom multi-tier scheduling algorithm.
- **Preemption:** Allows SJF to switch to a process with a shorter remaining burst time.
- **Round Robin:** Uses a fixed time quantum to give newly arrived processes an initial opportunity to execute.
- **Priority Scheduling:** Selects Tier 2 processes according to their effective priorities.
- **Process Demotion:** Moves processes from the Round Robin queue to the non-preemptive priority queue when their quantum expires.
- **Aging:** Improves the effective priority of waiting Tier 2 processes to reduce starvation.
- **Context Switching:** Adds configurable context-switching overhead to the simulation timeline.
- **Scheduling Metrics:** Calculates waiting time, turnaround time, response time, and their averages.
- **Simulation Snapshots:** Records the running process, queue contents, and scheduling events at each time step.

## Main Components

| Class | Responsibility |
|---|---|
| `Main` | Provides the console menu, loads the built-in test cases or reads a custom test case, and runs both schedulers. |
| `Simulator` | Coordinates a scheduler run, exposes its results, prints the timeline and report, and provides CSV export methods. |
| `Scheduler` | Defines the common interface implemented by the scheduling algorithms. |
| `SJFScheduler` | Implements Preemptive Shortest Job First scheduling and accounts for context-switching time. |
| `ACSScheduler` | Implements ACS, including the Tier 1 Round Robin queue, Tier 2 non-preemptive priority scheduling, and aging. |
| `Process` | Stores process information, remaining burst time, priority values, execution state, and calculated scheduling metrics. |
| `TestCase` | Stores the processes and scheduling parameters, including the time quantum, context-switching cost, and aging constant. |
| `SimulationResult` | Stores completed processes and the execution timeline, calculates average metrics, and prints the final report. |
| `TimeStepSnapshot` | Stores a snapshot of the running process, Tier 1 and Tier 2 queues, and the event recorded at a time step. |

## Scheduling Metrics

For each process, the simulator calculates:

| Metric | Equation |
|---|---|
| Turnaround Time | `Completion Time - Arrival Time` |
| Waiting Time | `Turnaround Time - Burst Time` |
| Response Time | `First Start Time - Arrival Time` |

The final report displays each process's arrival time, burst time, finish time, waiting time, response time, and turnaround time. It also displays the average waiting, response, and turnaround times.

**Context-switching note:** Context-switching intervals advance the simulation clock but are not counted as CPU burst time. Therefore, they can affect turnaround, waiting, and response times depending on when they occur.

## Test Cases and Input

The program includes the two test cases provided in the assignment specification:

- **Test Case 1:** Uses a time quantum of `3`, context-switching cost of `0`, and aging constant of `4`.
- **Test Case 2:** Uses a time quantum of `3`, context-switching cost of `1`, and aging constant of `4`.

You can also enter a custom test case. The program asks for:

- Number of processes.
- Arrival time, burst time, and initial priority for each process.
- Tier 1 Round Robin time quantum (`Q`).
- Context-switching cost (`CS`).
- Aging constant.

The aging constant is used in the calculation `floor(waiting time in Tier 2 / aging constant)`. A lower effective-priority number represents a higher priority.

## Requirements

- **Java Development Kit (JDK) 25 or later**, as specified in `pom.xml`.
- **Apache Maven** to build the project from the command line.
- No external Java libraries are required.

## How to Run

### Using Maven

Run these commands from the project root:

```bash
mvn clean compile
java -cp target/classes com.engine.Main
```

### Using IntelliJ IDEA

1. Open the project in IntelliJ IDEA as a Maven project.
2. Make sure the project SDK is set to JDK 25 or later.
3. Open `src/main/java/com/engine/Main.java`.
4. Run the `Main` class.

## Program Workflow

1. The program displays a menu to run the two built-in assignment test cases or enter a custom test case.
2. For each selected test case, it creates a fresh copy of the processes for each scheduler.
3. It runs Preemptive SJF and prints its time-step timeline and scheduling report.
4. It runs ACS and prints its time-step timeline, including the Tier 1 and Tier 2 queue states and scheduling events.
5. It reports the per-process metrics and the average waiting, response, and turnaround times for each algorithm.

## Project Structure

```text
Cloud-Cluster-CPU-Scheduling/
├── pom.xml
└── src/
    └── main/
        └── java/
            └── com/
                ├── engine/
                │   ├── Main.java
                │   └── Simulator.java
                ├── model/
                │   ├── Process.java
                │   ├── SimulationResult.java
                │   ├── TestCase.java
                │   └── TimeStepSnapshot.java
                └── scheduler/
                    ├── Scheduler.java
                    ├── SJFScheduler.java
                    └── ACSScheduler.java
```

## Project Context

This project was developed as part of a **CS241: Operating Systems** course assignment at the Faculty of Computers and Artificial Intelligence, Cairo University. Its purpose is to practice CPU scheduling algorithms, context-switching overhead, priority scheduling, aging, and the evaluation of scheduler performance through simulation.
