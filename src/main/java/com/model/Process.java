package com.model;

public class Process {
    private int pId;
    private int arrivalTime;
    private int burstTime;
    private int remainingTime;
    private int initialPriority;
    private int effectivePriority;
    private int tier;
    private boolean hasStarted;
    private int firstResponseTime;
    private int finishTime;
    private int tierTwoEnterTime;

    public Process(int pId, int arrivalTime, int burstTime, int initialPriority) {
        this.pId = pId;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.initialPriority = initialPriority;
        this.remainingTime = burstTime;
        this.effectivePriority = initialPriority;
        tierTwoEnterTime = -1;
    }

    public Process(Process p){
        this.pId = p.pId;
        this.arrivalTime = p.arrivalTime;
        this.burstTime = p.burstTime;
        this.remainingTime = p.remainingTime;
        this.initialPriority = p.initialPriority;
        this.effectivePriority = p.effectivePriority;
        this.tier = p.tier;
        this.hasStarted = p.hasStarted;
        this.firstResponseTime = p.firstResponseTime;
        this.finishTime = p.finishTime;
        this.tierTwoEnterTime = p.tierTwoEnterTime;
    }

    public int getWaitingTime(){
        return getTurnaroundTime() - burstTime;
    }

    public int getTurnaroundTime(){
        return finishTime - arrivalTime;
    }

    public int getResponseTime(){
        return firstResponseTime - arrivalTime;
    }

    public int getpId() {
        return pId;
    }

    public void setpId(int pId) {
        this.pId = pId;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(int arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public int getBurstTime() {
        return burstTime;
    }

    public void setBurstTime(int burstTime) {
        this.burstTime = burstTime;
    }

    public int getRemainingTime() {
        return remainingTime;
    }

    public void setRemainingTime(int remainingTime) {
        this.remainingTime = remainingTime;
    }

    public int getInitialPriority() {
        return initialPriority;
    }

    public void setInitialPriority(int initialPriority) {
        this.initialPriority = initialPriority;
    }

    public int getEffectivePriority() {
        return effectivePriority;
    }

    public void setEffectivePriority(int effectivePriority) {
        this.effectivePriority = effectivePriority;
    }

    public int getTier() {
        return tier;
    }

    public void setTier(int tier) {
        this.tier = tier;
    }

    public boolean isHasStarted() {
        return hasStarted;
    }

    public void setHasStarted(boolean hasStarted) {
        this.hasStarted = hasStarted;
    }

    public int getFirstResponseTime() {
        return firstResponseTime;
    }

    public void setFirstResponseTime(int firstResponseTime) {
        this.firstResponseTime = firstResponseTime;
    }

    public int getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }

    public int getTierTwoEnterTime(){
        return this.tierTwoEnterTime;
    }

    public void setTierTwoEnterTime(int tierTwoEnterTime){
        this.tierTwoEnterTime = tierTwoEnterTime;
    }

    @Override
    public String toString() {
        return "P" + pId + " (remaining: " + remainingTime + ", Priority: " + effectivePriority + ")";
    }
}
