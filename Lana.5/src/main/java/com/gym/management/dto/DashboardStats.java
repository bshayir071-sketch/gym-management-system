package com.gym.management.dto;

public class DashboardStats {

    private long totalMembers;
    private long activeMemberships;
    private long expiredMemberships;
    private long todaysAttendance;
    private long totalPayments;

    public DashboardStats() {
    }

    public DashboardStats(long totalMembers,
            long activeMemberships,
            long expiredMemberships,
            long todaysAttendance,
            long totalPayments) {
        this.totalMembers = totalMembers;
        this.activeMemberships = activeMemberships;
        this.expiredMemberships = expiredMemberships;
        this.todaysAttendance = todaysAttendance;
        this.totalPayments = totalPayments;
    }

    public long getTotalMembers() {
        return totalMembers;
    }

    public void setTotalMembers(long totalMembers) {
        this.totalMembers = totalMembers;
    }

    public long getActiveMemberships() {
        return activeMemberships;
    }

    public void setActiveMemberships(long activeMemberships) {
        this.activeMemberships = activeMemberships;
    }

    public long getExpiredMemberships() {
        return expiredMemberships;
    }

    public void setExpiredMemberships(long expiredMemberships) {
        this.expiredMemberships = expiredMemberships;
    }

    public long getTodaysAttendance() {
        return todaysAttendance;
    }

    public void setTodaysAttendance(long todaysAttendance) {
        this.todaysAttendance = todaysAttendance;
    }

    public long getTotalPayments() {
        return totalPayments;
    }

    public void setTotalPayments(long totalPayments) {
        this.totalPayments = totalPayments;
    }
}
