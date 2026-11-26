package com.RARE.Code.dto.response;

import java.util.List;

public class DashboardResponse {
    private long totalResources;
    private long availableResources;
    private long availableUnits;
    private long pendingRequests;
    private List<LendingResponse> pending;
    private List<LendingResponse> recentRequests;

    public long getTotalResources() {
        return totalResources;
    }

    public void setTotalResources(long totalResources) {
        this.totalResources = totalResources;
    }

    public long getAvailableResources() {
        return availableResources;
    }

    public void setAvailableResources(long availableResources) {
        this.availableResources = availableResources;
    }

    public long getAvailableUnits() {
        return availableUnits;
    }

    public void setAvailableUnits(long availableUnits) {
        this.availableUnits = availableUnits;
    }

    public long getPendingRequests() {
        return pendingRequests;
    }

    public void setPendingRequests(long pendingRequests) {
        this.pendingRequests = pendingRequests;
    }

    public List<LendingResponse> getPending() {
        return pending;
    }

    public void setPending(List<LendingResponse> pending) {
        this.pending = pending;
    }

    public List<LendingResponse> getRecentRequests() {
        return recentRequests;
    }

    public void setRecentRequests(List<LendingResponse> recentRequests) {
        this.recentRequests = recentRequests;
    }
}
