package com.engine;

import com.model.TestCase;
import com.scheduler.ACSScheduler;
import com.scheduler.Scheduler;
import com.model.Process;
import com.scheduler.SJFScheduler;
import java.io.IOException;
import java.util.List;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Cloud-Cluster CPU Scheduling Simulator ===");
        System.out.println("1. Run the two built-in test cases from the assignment PDF");
        System.out.println("2. Enter my own test case");
        System.out.print("Choose an option (1 or 2): ");

        String choice = scanner.nextLine().trim();

        if (choice.equals("2")) {
            TestCase custom = readTestCaseFromConsole(scanner);
            runBoth(custom);
        } else {
            runBuiltInTestCases();
        }

        scanner.close();
    }

    private static void runBuiltInTestCases() {
        List<Process> tc1Processes = List.of(
                new Process(1, 0, 4, 2),
                new Process(2, 1, 7, 3),
                new Process(3, 3, 2, 1)
        );
        TestCase testCase1 = new TestCase("Test Case 1", tc1Processes, 3, 0, 4);

        List<Process> tc2Processes = List.of(
                new Process(1, 0, 5, 4),
                new Process(2, 1, 6, 2),
                new Process(3, 4, 4, 3)
        );
        TestCase testCase2 = new TestCase("Test Case 2", tc2Processes, 3, 1, 4);

        runBoth(testCase1);
        runBoth(testCase2);
    }

    /**
     * Reads a process count, each process's arrival/burst/priority, and the
     * Q / CS / aging-constant values from the console, and builds a
     * TestCase out of them.
     */
    private static TestCase readTestCaseFromConsole(Scanner scanner) {
        System.out.print("How many processes? ");
        int n = Integer.parseInt(scanner.nextLine().trim());

        List<Process> processes = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            System.out.println("--- Process P" + i + " ---");

            System.out.print("  Arrival time: ");
            int arrival = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("  Burst time: ");
            int burst = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("  Initial priority (lower = higher priority): ");
            int priority = Integer.parseInt(scanner.nextLine().trim());

            processes.add(new Process(i, arrival, burst, priority));
        }

        System.out.print("Quantum (Q) for Tier 1 Round Robin: ");
        int quantum = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Context switch cost (CS): ");
        int contextSwitch = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Aging constant (used as floor(waitTime / constant)): ");
        int agingConstant = Integer.parseInt(scanner.nextLine().trim());

        return new TestCase("Custom Test Case", processes, quantum, contextSwitch, agingConstant);
    }

    private static void runBoth(TestCase testCase) {
        System.out.println();
        System.out.println("=========================================");
        System.out.println(testCase.getName() + " - Preemptive SJF");
        System.out.println("=========================================");
        Scheduler sjf = new SJFScheduler(
                testCase.getProcessesCopy(),
                testCase.getContextSwitchTime());
        Simulator sjfSimulator = new Simulator(sjf);
        sjfSimulator.runSimulation();
        sjfSimulator.printTimeline();
        System.out.println();
        sjfSimulator.printReport();

        System.out.println();
        System.out.println("=========================================");
        System.out.println(testCase.getName() + " - Adaptive Container Scheduler (ACS)");
        System.out.println("=========================================");
        Scheduler acs = new ACSScheduler(
                testCase.getProcessesCopy(),
                testCase.getQuantum(),
                testCase.getContextSwitchTime(),
                testCase.getAgingConstant());
        Simulator acsSimulator = new Simulator(acs);
        acsSimulator.runSimulation();
        acsSimulator.printTimeline();
        System.out.println();
        acsSimulator.printReport();

        System.out.println();
    }
}